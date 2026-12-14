package com.vidayko.tax.logic;

import com.vidayko.tax.model.Operation;
import com.vidayko.tax.model.TaxRecord;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Calculator {

  private final CompoundBigDecimal taxRate;
  private final CompoundBigDecimal taxFreeThreshold;

  public Calculator(double taxRate, long taxFreeThreshold) {
    this(BigDecimal.valueOf(taxRate), taxFreeThreshold);
  }

  /**
   * Creates a stateless calculator configured with the given tax rate and tax-free sell threshold.
   */
  public Calculator(BigDecimal taxRate, long taxFreeThreshold) {
    Objects.requireNonNull(taxRate, "taxRate");
    if (taxRate.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("taxRate must not be negative");
    }
    if (taxFreeThreshold < 0) {
      throw new IllegalArgumentException("taxFreeThreshold must not be negative");
    }
    this.taxRate = CompoundBigDecimal.withCalculationScale(taxRate);
    this.taxFreeThreshold = new CompoundBigDecimal(taxFreeThreshold);
  }

  public List<TaxRecord> calculate(List<Operation> operations) {
    Objects.requireNonNull(operations, "operations");
    SimulationState state = new SimulationState();
    List<TaxRecord> results = new ArrayList<>(operations.size());
    for (Operation operation : operations) {
      validateOperation(operation);
      if (operation.isBuy()) {
        results.add(new TaxRecord(handleBuy(state, operation).getValue()));
      } else if (operation.isSell()) {
        results.add(new TaxRecord(handleSell(state, operation).getValue()));
      } else {
        throw new IllegalArgumentException("Unsupported operation type: " + operation.getType());
      }
    }
    return results;
  }

  private static void validateOperation(Operation op) {
    if (op == null) {
      throw new IllegalArgumentException("operation must not be null");
    }
    if (op.getType() == null) {
      throw new IllegalArgumentException("operation type must not be null");
    }
    if (op.getCost() == null || op.getCost().compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("unit-cost must be non-null and non-negative");
    }
    if (op.getQuantity() <= 0) {
      throw new IllegalArgumentException("quantity must be positive");
    }
  }

  private CompoundBigDecimal handleBuy(SimulationState state, Operation op) {
    final CompoundBigDecimal price = new CompoundBigDecimal(op.getCost());
    updateWeightedAveragePrice(state, op.getQuantity(), price);
    state.quantityHeld = Math.addExact(state.quantityHeld, op.getQuantity());
    return CompoundBigDecimal.ZERO;
  }

  private CompoundBigDecimal handleSell(SimulationState state, Operation op) {
    if (op.getQuantity() > state.quantityHeld) {
      throw new IllegalArgumentException(
          "Cannot sell " + op.getQuantity() + " shares when only " + state.quantityHeld + " held");
    }

    final CompoundBigDecimal quantity = new CompoundBigDecimal(op.getQuantity());
    final CompoundBigDecimal price = new CompoundBigDecimal(op.getCost());

    final CompoundBigDecimal totalAmount = price.multiply(quantity);
    final CompoundBigDecimal profitOrLoss =
        price.subtract(state.weightedAveragePrice).multiply(quantity);

    final CompoundBigDecimal taxForOperation =
        calculateTaxForSell(state, totalAmount, profitOrLoss);

    state.quantityHeld = Math.subtractExact(state.quantityHeld, op.getQuantity());
    if (state.quantityHeld == 0L) {
      state.weightedAveragePrice = CompoundBigDecimal.ZERO;
    }

    return taxForOperation.round();
  }

  private void updateWeightedAveragePrice(
      SimulationState state,
      long newQuantity,
      CompoundBigDecimal newPrice
  ) {
    if (state.quantityHeld == 0L) {
      state.weightedAveragePrice = newPrice;
      return;
    }

    final CompoundBigDecimal heldQty = new CompoundBigDecimal(state.quantityHeld);
    final CompoundBigDecimal addedQty = new CompoundBigDecimal(newQuantity);
    final CompoundBigDecimal combinedQty = heldQty.add(addedQty);

    final CompoundBigDecimal currentTotalCost = state.weightedAveragePrice.multiply(heldQty);
    final CompoundBigDecimal newTotalCost = newPrice.multiply(addedQty);

    state.weightedAveragePrice = currentTotalCost.add(newTotalCost).divide(combinedQty).round();
  }

  private CompoundBigDecimal calculateTaxForSell(
      SimulationState state,
      CompoundBigDecimal totalAmount,
      CompoundBigDecimal profitOrLoss
  ) {
    if (profitOrLoss.compareTo(CompoundBigDecimal.ZERO) < 0) {
      state.accumulatedLoss = state.accumulatedLoss.add(profitOrLoss.abs());
      return CompoundBigDecimal.ZERO;
    }

    if (profitOrLoss.compareTo(CompoundBigDecimal.ZERO) == 0) {
      return CompoundBigDecimal.ZERO;
    }

    if (totalAmount.compareTo(taxFreeThreshold) <= 0) {
      return CompoundBigDecimal.ZERO;
    }

    if (state.accumulatedLoss.compareTo(CompoundBigDecimal.ZERO) <= 0) {
      return profitOrLoss.multiply(taxRate);
    } else if (state.accumulatedLoss.compareTo(profitOrLoss) >= 0) {
      state.accumulatedLoss = state.accumulatedLoss.subtract(profitOrLoss);
      return CompoundBigDecimal.ZERO;
    } else {
      CompoundBigDecimal taxableProfit = profitOrLoss.subtract(state.accumulatedLoss);
      state.accumulatedLoss = CompoundBigDecimal.ZERO;
      return taxableProfit.multiply(taxRate);
    }
  }

  private static final class SimulationState {
    private long quantityHeld = 0L;
    private CompoundBigDecimal weightedAveragePrice = CompoundBigDecimal.ZERO;
    private CompoundBigDecimal accumulatedLoss = CompoundBigDecimal.ZERO;
  }
}
