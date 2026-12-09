package com.percenty.app;

import java.math.BigDecimal;
import java.math.MathContext;

/** Pure calculation logic; no Android dependencies. */
public final class Calculator {
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final MathContext PRECISION = MathContext.DECIMAL64;

    private Calculator() {}

    public static BigDecimal percentOf(BigDecimal number, BigDecimal percent) {
        return number.multiply(percent, PRECISION).divide(HUNDRED, PRECISION);
    }

    public static BigDecimal increase(BigDecimal number, BigDecimal percent) {
        return number.add(percentOf(number, percent), PRECISION);
    }

    public static BigDecimal decrease(BigDecimal number, BigDecimal percent) {
        return number.subtract(percentOf(number, percent), PRECISION);
    }

    public static BigDecimal whatPercent(BigDecimal part, BigDecimal whole) {
        if (whole.signum() == 0) throw new IllegalArgumentException("Целое число должно быть больше нуля");
        return part.multiply(HUNDRED, PRECISION).divide(whole, PRECISION);
    }

    public static BigDecimal weightPrice(BigDecimal price, BigDecimal baseGrams, BigDecimal wantedGrams) {
        if (baseGrams.signum() <= 0) throw new IllegalArgumentException("Вес основы должен быть больше нуля");
        return price.multiply(wantedGrams, PRECISION).divide(baseGrams, PRECISION);
    }
}
