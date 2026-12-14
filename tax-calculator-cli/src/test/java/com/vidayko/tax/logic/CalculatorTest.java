package com.vidayko.tax.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.vidayko.TestUtils;
import com.vidayko.tax.model.Operation;
import com.vidayko.tax.model.OperationType;
import com.vidayko.tax.model.TaxRecord;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import lombok.Data;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class CalculatorTest {

  @Test
  void calculate_test() throws IOException {
    final CalculateTestCase[] testcases = TestUtils.readJson(CalculateTestCase[].class,
        "testcases/com/vidayko/tax/logic/CalculatorTest/CalculateTestCases.json");

    for (CalculateTestCase testCase : testcases) {
      final Calculator calculator = new Calculator(testCase.taxRate, testCase.taxFreeThreshold);
      List<List<TaxRecord>> actual = new ArrayList<>();
      for (List<Operation> batch : testCase.input) {
        actual.add(calculator.calculate(batch));
      }
      Assertions.assertThat(actual)
          .usingRecursiveComparison()
          .isEqualTo(testCase.expected);
    }
  }

  @Test
  void calculate_shouldPreserveTwoDecimalPlacesInTax() {
    Calculator calculator = new Calculator(0.20, 20000);
    List<Operation> operations = List.of(
        op(OperationType.BUY, "20000.00", 1),
        op(OperationType.SELL, "20006.85", 1)
    );

    List<TaxRecord> results = calculator.calculate(operations);

    assertEquals(List.of(
        new TaxRecord(new BigDecimal("0.0")),
        new TaxRecord(new BigDecimal("1.37"))
    ), results);
    assertEquals(new BigDecimal("1.37"), results.get(1).getTax());
  }

  @Test
  void calculate_shouldRoundWeightedAveragePriceToTwoDecimals() {
    Calculator calculator = new Calculator(0.20, 20000);
    List<Operation> operations = List.of(
        op(OperationType.BUY, "20.00", 1000),
        op(OperationType.BUY, "10.00", 500),
        op(OperationType.SELL, "30.00", 1500)
    );

    List<TaxRecord> results = calculator.calculate(operations);

    assertEquals(List.of(
        new TaxRecord(BigDecimal.ZERO),
        new TaxRecord(BigDecimal.ZERO),
        new TaxRecord(new BigDecimal("3999.0"))
    ), results);
  }

  @Test
  void calculate_shouldPreserveFractionalTaxRate() {
    Calculator calculator = new Calculator(0.125, 20000);
    List<Operation> operations = List.of(
        op(OperationType.BUY, "10.00", 1000),
        op(OperationType.SELL, "30.00", 1000)
    );

    List<TaxRecord> results = calculator.calculate(operations);

    assertEquals(new BigDecimal("2500.0"), results.get(1).getTax());
  }

  @Test
  void calculate_shouldRejectInvalidOperations() {
    Calculator calculator = new Calculator(0.20, 20000);

    assertThrows(NullPointerException.class, () -> calculator.calculate(null));
    assertThrows(IllegalArgumentException.class,
        () -> calculator.calculate(Collections.singletonList(null)));
    assertThrows(IllegalArgumentException.class,
        () -> calculator.calculate(List.of(op(null, "10.00", 10))));
    assertThrows(IllegalArgumentException.class,
        () -> calculator.calculate(List.of(op(OperationType.BUY, "-1.00", 10))));
    assertThrows(IllegalArgumentException.class,
        () -> calculator.calculate(List.of(op(OperationType.BUY, "10.00", 0))));
    assertThrows(IllegalArgumentException.class,
        () -> calculator.calculate(List.of(
            op(OperationType.BUY, "10.00", 5),
            op(OperationType.SELL, "15.00", 6)
        )));
  }

  @Test
  void calculate_shouldBeThreadSafeAcrossConcurrentCalls() throws Exception {
    Calculator calculator = new Calculator(0.20, 20000);
    List<Operation> operations = List.of(
        op(OperationType.BUY, "10.00", 10000),
        op(OperationType.SELL, "2.00", 5000),
        op(OperationType.SELL, "25.00", 5000)
    );
    List<TaxRecord> expected = List.of(
        new TaxRecord(BigDecimal.ZERO),
        new TaxRecord(BigDecimal.ZERO),
        new TaxRecord(new BigDecimal("7000.0"))
    );

    ExecutorService executor = Executors.newFixedThreadPool(4);
    try {
      List<Callable<List<TaxRecord>>> tasks = Collections.nCopies(
          16, () -> calculator.calculate(operations));
      for (Future<List<TaxRecord>> future : executor.invokeAll(tasks)) {
        assertEquals(expected, future.get());
      }
    } finally {
      executor.shutdown();
    }
  }

  private static Operation op(OperationType type, String cost, long quantity) {
    Operation operation = new Operation();
    operation.setType(type);
    operation.setCost(new BigDecimal(cost));
    operation.setQuantity(quantity);
    return operation;
  }

  @Data
  static class CalculateTestCase {
    String id;
    double taxRate;
    long taxFreeThreshold;
    List<List<Operation>> input;
    List<List<TaxRecord>> expected;
  }
}
