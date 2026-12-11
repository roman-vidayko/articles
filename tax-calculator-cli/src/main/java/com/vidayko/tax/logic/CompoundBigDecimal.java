package com.vidayko.tax.logic;

import com.fasterxml.jackson.annotation.JsonValue;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.Objects;
import lombok.Getter;

public class CompoundBigDecimal implements Comparable<CompoundBigDecimal> {

  @JsonValue
  @Getter
  private final BigDecimal value;

  private static final int SCALE = 2;

  private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

  public static final CompoundBigDecimal ZERO = new CompoundBigDecimal(BigDecimal.ZERO);

  public CompoundBigDecimal(String literal) {
    this(new BigDecimal(literal));
  }

  public CompoundBigDecimal(BigDecimal value) {
    this.value = Objects.requireNonNull(value, "value").setScale(SCALE, ROUNDING_MODE);
  }

  public CompoundBigDecimal(long value) {
    this(BigDecimal.valueOf(value));
  }

  public CompoundBigDecimal(double value) {
    this(BigDecimal.valueOf(value));
  }

  public CompoundBigDecimal add(CompoundBigDecimal other) {
    return new CompoundBigDecimal(value.add(other.value));
  }

  public CompoundBigDecimal subtract(CompoundBigDecimal other) {
    return new CompoundBigDecimal(value.subtract(other.value));
  }

  public CompoundBigDecimal multiply(CompoundBigDecimal other) {
    return new CompoundBigDecimal(value.multiply(other.value));
  }

  public CompoundBigDecimal divide(CompoundBigDecimal other) {
    return new CompoundBigDecimal(value.divide(other.value, SCALE, ROUNDING_MODE));
  }

  public CompoundBigDecimal abs() {
    return new CompoundBigDecimal(value.abs());
  }

  @Override
  public int compareTo(CompoundBigDecimal other) {
    return Comparator.<BigDecimal>naturalOrder().compare(this.value, other.value);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof CompoundBigDecimal)) return false;

    final CompoundBigDecimal other = (CompoundBigDecimal) o;
    return  (this.value == null && other.value == null)
        || (this.value != null && other.value != null
        && this.value.compareTo(other.value) == 0);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(value);
  }

}
