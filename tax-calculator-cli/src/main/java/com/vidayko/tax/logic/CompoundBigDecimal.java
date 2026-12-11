/*
 * Copyright (c) 2026 Roman Vidayko
 * www.linkedin.com/in/roman-vidayko
 */

package com.vidayko.tax.logic;

import com.fasterxml.jackson.annotation.JsonValue;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import lombok.Getter;

public final class CompoundBigDecimal implements Comparable<CompoundBigDecimal> {

  @JsonValue
  @Getter
  private final BigDecimal value;

  private static final int SCALE = 2;

  private static final int CALCULATION_SCALE = 8;

  private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

  public static final CompoundBigDecimal ZERO = new CompoundBigDecimal(BigDecimal.ZERO);

  public CompoundBigDecimal(String literal) {
    this(new BigDecimal(literal));
  }

  public CompoundBigDecimal(BigDecimal value) {
    this(value, SCALE);
  }

  private CompoundBigDecimal(BigDecimal value, int scale) {
    this.value = Objects.requireNonNull(value, "value").setScale(scale, ROUNDING_MODE);
  }

  public CompoundBigDecimal(long value) {
    this(BigDecimal.valueOf(value));
  }

  public CompoundBigDecimal(double value) {
    this(BigDecimal.valueOf(value));
  }

  public static CompoundBigDecimal withCalculationScale(BigDecimal value) {
    return new CompoundBigDecimal(value, CALCULATION_SCALE);
  }

  public CompoundBigDecimal add(CompoundBigDecimal other) {
    Objects.requireNonNull(other, "other");
    return new CompoundBigDecimal(value.add(other.value), CALCULATION_SCALE);
  }

  public CompoundBigDecimal subtract(CompoundBigDecimal other) {
    Objects.requireNonNull(other, "other");
    return new CompoundBigDecimal(value.subtract(other.value), CALCULATION_SCALE);
  }

  public CompoundBigDecimal multiply(CompoundBigDecimal other) {
    Objects.requireNonNull(other, "other");
    return new CompoundBigDecimal(value.multiply(other.value), CALCULATION_SCALE);
  }

  public CompoundBigDecimal divide(CompoundBigDecimal other) {
    Objects.requireNonNull(other, "other");
    return new CompoundBigDecimal(value.divide(other.value, CALCULATION_SCALE, ROUNDING_MODE),
        CALCULATION_SCALE);
  }

  public CompoundBigDecimal abs() {
    return new CompoundBigDecimal(value.abs(), value.scale());
  }

  public CompoundBigDecimal round() {
    return new CompoundBigDecimal(value, SCALE);
  }

  @Override
  public int compareTo(CompoundBigDecimal other) {
    Objects.requireNonNull(other, "other");
    return this.value.compareTo(other.value);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof CompoundBigDecimal)) {
      return false;
    }

    final CompoundBigDecimal other = (CompoundBigDecimal) o;
    return Objects.compare(this.value, other.value, BigDecimal::compareTo) == 0;
  }

  @Override
  public int hashCode() {
    return value.stripTrailingZeros().hashCode();
  }

  @Override
  public String toString() {
    return value.toPlainString();
  }

}