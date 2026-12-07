package com.llenski.orderapi.domain.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** 10% off orders of R$ 500.00 or more. */
public class PercentageDiscountStrategy implements DiscountStrategy {

    private static final BigDecimal THRESHOLD = new BigDecimal("500.00");
    private static final BigDecimal RATE = new BigDecimal("0.10");

    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal) {
        if (subtotal.compareTo(THRESHOLD) < 0) {
            return BigDecimal.ZERO;
        }
        return subtotal.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
    }
}
