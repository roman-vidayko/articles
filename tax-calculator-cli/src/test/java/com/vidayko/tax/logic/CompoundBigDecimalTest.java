/*
 * Copyright (c) 2026 Roman Vidayko
 * www.linkedin.com/in/roman-vidayko
 */

package com.vidayko.tax.logic;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CompoundBigDecimalTest {

  @Test
  void zero_shouldHaveValueWithScaleTwo() {
    assertEquals(new BigDecimal("0.00"), CompoundBigDecimal.ZERO.getValue());
    assertEquals(2, CompoundBigDecimal.ZERO.getValue().scale());
  }

  @Test
  void constructor_string_shouldCreateValue() {
    CompoundBigDecimal result = new CompoundBigDecimal("123.456");

    assertEquals(new BigDecimal("123.46"), result.getValue());
  }

  @Test
  void constructor_bigDecimal_shouldCreateValue() {
    CompoundBigDecimal result =
        new CompoundBigDecimal(new BigDecimal("123.456"));

    assertEquals(new BigDecimal("123.46"), result.getValue());
  }

  @Test
  void constructor_long_shouldCreateValue() {
    CompoundBigDecimal result = new CompoundBigDecimal(123L);

    assertEquals(new BigDecimal("123.00"), result.getValue());
  }

  @Test
  void constructor_double_shouldCreateValue() {
    CompoundBigDecimal result = new CompoundBigDecimal(123.456);
    assertEquals(new BigDecimal("123.46"), result.getValue());
  }

  @Test
  void constructor_shouldNormalizeScale() {
    assertEquals(2, new CompoundBigDecimal("1").getValue().scale());
    assertEquals(2, new CompoundBigDecimal("1.0").getValue().scale());
    assertEquals(2, new CompoundBigDecimal("1.0000").getValue().scale());
  }

  @Test
  void constructor_shouldRejectNullBigDecimal() {
    NullPointerException exception = assertThrows(
        NullPointerException.class,
        () -> new CompoundBigDecimal((BigDecimal) null)
    );

    assertEquals("value", exception.getMessage());
  }

  @Test
  void constructor_shouldRejectInvalidString() {
    assertThrows(
        NumberFormatException.class,
        () -> new CompoundBigDecimal("invalid")
    );
  }

  @Test
  void constructor_shouldRejectNullString() {
    assertThrows(
        NullPointerException.class,
        () -> new CompoundBigDecimal((String) null)
    );
  }

  @Test
  void constructor_double_shouldRejectNaN() {
    assertThrows(
        NumberFormatException.class,
        () -> new CompoundBigDecimal(Double.NaN)
    );
  }

  @Test
  void constructor_double_shouldRejectInfinity() {
    assertThrows(
        NumberFormatException.class,
        () -> new CompoundBigDecimal(Double.POSITIVE_INFINITY)
    );
  }

  @Test
  void constructor_shouldRoundHalfUpPositive() {
    assertEquals(
        new BigDecimal("1.01"),
        new CompoundBigDecimal("1.005").getValue()
    );
  }

  @Test
  void constructor_shouldRoundHalfUpNegative() {
    assertEquals(
        new BigDecimal("-1.01"),
        new CompoundBigDecimal("-1.005").getValue()
    );
  }

  @Test
  void constructor_shouldRoundBelowHalf() {
    assertEquals(
        new BigDecimal("1.00"),
        new CompoundBigDecimal("1.004").getValue()
    );
  }

  @Test
  void constructor_shouldRoundAboveHalf() {
    assertEquals(
        new BigDecimal("1.01"),
        new CompoundBigDecimal("1.006").getValue()
    );
  }

  @Test
  void add_shouldReturnSumAtCalculationScale() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("10.25")
            .add(new CompoundBigDecimal("5.50"));

    assertEquals(new BigDecimal("15.75000000"), result.getValue());
    assertEquals(8, result.getValue().scale());
  }

  @Test
  void add_shouldSupportNegativeValues() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("-10.00")
            .add(new CompoundBigDecimal("3.50"));

    assertEquals(new BigDecimal("-6.50000000"), result.getValue());
  }

  @Test
  void add_shouldRejectNull() {
    assertThrows(
        NullPointerException.class,
        () -> new CompoundBigDecimal("1.00").add(null)
    );
  }

  @Test
  void subtract_shouldReturnDifferenceAtCalculationScale() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("10.50")
            .subtract(new CompoundBigDecimal("3.25"));

    assertEquals(new BigDecimal("7.25000000"), result.getValue());
    assertEquals(8, result.getValue().scale());
  }

  @Test
  void subtract_shouldSupportNegativeResult() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("3.00")
            .subtract(new CompoundBigDecimal("5.00"));

    assertEquals(new BigDecimal("-2.00000000"), result.getValue());
  }

  @Test
  void subtract_shouldRejectNull() {
    assertThrows(
        NullPointerException.class,
        () -> new CompoundBigDecimal("1.00").subtract(null)
    );
  }

  @Test
  void multiply_shouldReturnProductAtCalculationScale() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("2.50")
            .multiply(new CompoundBigDecimal("4.00"));

    assertEquals(new BigDecimal("10.00000000"), result.getValue());
    assertEquals(8, result.getValue().scale());
  }

  @Test
  void multiply_shouldPreserveSubCentPrecision() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("1.25")
            .multiply(new CompoundBigDecimal("1.25"));

    assertEquals(new BigDecimal("1.56250000"), result.getValue());
    assertEquals(new BigDecimal("1.56"), result.round().getValue());
  }

  @Test
  void multiply_shouldSupportNegativeValues() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("-2.00")
            .multiply(new CompoundBigDecimal("3.00"));

    assertEquals(new BigDecimal("-6.00000000"), result.getValue());
  }

  @Test
  void multiply_shouldRejectNull() {
    assertThrows(
        NullPointerException.class,
        () -> new CompoundBigDecimal("1.00").multiply(null)
    );
  }

  @Test
  void divide_shouldReturnQuotientAtCalculationScale() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("10.00")
            .divide(new CompoundBigDecimal("4.00"));

    assertEquals(new BigDecimal("2.50000000"), result.getValue());
    assertEquals(8, result.getValue().scale());
  }

  @Test
  void divide_shouldRoundHalfUpToCalculationScale() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("1.00")
            .divide(new CompoundBigDecimal("3.00"));

    assertEquals(new BigDecimal("0.33333333"), result.getValue());
    assertEquals(new BigDecimal("0.33"), result.round().getValue());
  }

  @Test
  void divide_shouldRoundHalfUpAtBoundaryAfterRound() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("1.00")
            .divide(new CompoundBigDecimal("8.00"));

    assertEquals(new BigDecimal("0.12500000"), result.getValue());
    assertEquals(new BigDecimal("0.13"), result.round().getValue());
  }

  @Test
  void divide_shouldSupportNegativeResult() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("-10.00")
            .divide(new CompoundBigDecimal("4.00"));

    assertEquals(new BigDecimal("-2.50000000"), result.getValue());
  }

  @Test
  void divide_shouldRejectDivisionByZero() {
    assertThrows(
        ArithmeticException.class,
        () -> new CompoundBigDecimal("10.00")
            .divide(CompoundBigDecimal.ZERO)
    );
  }

  @Test
  void divide_shouldRejectNull() {
    assertThrows(
        NullPointerException.class,
        () -> new CompoundBigDecimal("1.00").divide(null)
    );
  }

  @Test
  void abs_shouldReturnPositiveValueAndPreserveScale() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("-10.50").abs();

    assertEquals(new BigDecimal("10.50"), result.getValue());
    assertEquals(2, result.getValue().scale());
  }

  @Test
  void abs_shouldPreserveCalculationScale() {
    CompoundBigDecimal calculated =
        new CompoundBigDecimal("-1.25").multiply(new CompoundBigDecimal("1.25"));
    CompoundBigDecimal result = calculated.abs();

    assertEquals(new BigDecimal("1.56250000"), result.getValue());
    assertEquals(8, result.getValue().scale());
  }

  @Test
  void abs_shouldPreservePositiveValue() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("10.50").abs();

    assertEquals(new BigDecimal("10.50"), result.getValue());
  }

  @Test
  void abs_shouldHandleZero() {
    CompoundBigDecimal result =
        new CompoundBigDecimal("0.00").abs();

    assertEquals(new BigDecimal("0.00"), result.getValue());
  }

  @Test
  void round_shouldSettleToScaleTwo() {
    CompoundBigDecimal calculated =
        new CompoundBigDecimal("1.00").divide(new CompoundBigDecimal("3.00"));

    CompoundBigDecimal rounded = calculated.round();

    assertEquals(new BigDecimal("0.33"), rounded.getValue());
    assertEquals(2, rounded.getValue().scale());
    assertNotSame(calculated, rounded);
  }

  @Test
  void compareTo_shouldReturnNegativeWhenLess() {
    assertTrue(
        new CompoundBigDecimal("1.00")
            .compareTo(new CompoundBigDecimal("2.00")) < 0
    );
  }

  @Test
  void compareTo_shouldReturnPositiveWhenGreater() {
    assertTrue(
        new CompoundBigDecimal("2.00")
            .compareTo(new CompoundBigDecimal("1.00")) > 0
    );
  }

  @Test
  void compareTo_shouldReturnZeroWhenEqual() {
    assertEquals(
        0,
        new CompoundBigDecimal("1.00")
            .compareTo(new CompoundBigDecimal("1.00"))
    );
  }

  @Test
  void compareTo_shouldRejectNull() {
    assertThrows(
        NullPointerException.class,
        () -> new CompoundBigDecimal("1.00").compareTo(null)
    );
  }

  @Test
  void equals_shouldReturnTrueForSameInstance() {
    CompoundBigDecimal value = new CompoundBigDecimal("10.00");

    assertEquals(value, value);
  }

  @Test
  void equals_shouldReturnTrueForEqualValues() {
    assertEquals(
        new CompoundBigDecimal("10.00"),
        new CompoundBigDecimal("10.00")
    );
  }

  @Test
  void equals_shouldReturnTrueForEquivalentValues() {
    assertEquals(
        new CompoundBigDecimal("10.0"),
        new CompoundBigDecimal("10.00")
    );
  }

  @Test
  void equals_shouldReturnTrueAcrossCalculationAndDisplayScales() {
    CompoundBigDecimal calculated =
        new CompoundBigDecimal("2.50").multiply(new CompoundBigDecimal("4.00"));
    CompoundBigDecimal display = new CompoundBigDecimal("10.00");

    assertEquals(display, calculated);
    assertEquals(calculated.hashCode(), display.hashCode());
  }

  @Test
  void equals_shouldReturnFalseForDifferentValues() {
    assertNotEquals(
        new CompoundBigDecimal("10.00"),
        new CompoundBigDecimal("20.00")
    );
  }

  @Test
  void equals_shouldReturnFalseForNull() {
    assertNotEquals(new CompoundBigDecimal("10.00"), null);
  }

  @Test
  void equals_shouldReturnFalseForDifferentType() {
    assertNotEquals(new CompoundBigDecimal("10.00"), "10.00");
  }

  @Test
  void hashCode_shouldBeEqualForEquivalentValues() {
    CompoundBigDecimal first = new CompoundBigDecimal("10.0");
    CompoundBigDecimal second = new CompoundBigDecimal("10.00");

    assertEquals(first.hashCode(), second.hashCode());
  }

  @Test
  void hashCode_shouldWorkWithHashSet() {
    Set<CompoundBigDecimal> values = new HashSet<>();

    values.add(new CompoundBigDecimal("10.0"));
    values.add(new CompoundBigDecimal("10.00"));
    values.add(new CompoundBigDecimal("5.00").add(new CompoundBigDecimal("5.00")));

    assertEquals(1, values.size());
  }

  @Test
  void hashCode_shouldBeConsistent() {
    CompoundBigDecimal value = new CompoundBigDecimal("10.50");

    assertEquals(value.hashCode(), value.hashCode());
  }

  @Test
  void toString_shouldReturnPlainString() {
    assertEquals("123.46", new CompoundBigDecimal("123.456").toString());
    assertEquals(
        "1.56250000",
        new CompoundBigDecimal("1.25").multiply(new CompoundBigDecimal("1.25")).toString()
    );
  }

  @Test
  void arithmetic_shouldNotModifyOriginalInstances() {
    CompoundBigDecimal first = new CompoundBigDecimal("10.00");
    CompoundBigDecimal second = new CompoundBigDecimal("5.00");

    first.add(second);

    assertEquals(new BigDecimal("10.00"), first.getValue());
    assertEquals(new BigDecimal("5.00"), second.getValue());
  }

  @Test
  void arithmetic_shouldReturnNewInstance() {
    CompoundBigDecimal first = new CompoundBigDecimal("10.00");
    CompoundBigDecimal second = new CompoundBigDecimal("5.00");

    CompoundBigDecimal result = first.add(second);

    assertNotSame(first, result);
    assertNotSame(second, result);
  }

  @Test
  void abs_shouldReturnNewInstance() {
    CompoundBigDecimal original = new CompoundBigDecimal("10.00");

    CompoundBigDecimal result = original.abs();

    assertNotSame(original, result);
  }
}