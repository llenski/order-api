package com.llenski.orderapi.domain.strategy;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/** Factory: picks the discount rule. New rules are added here, not in the service. */
@Component
public class DiscountStrategyFactory {

    private static final BigDecimal THRESHOLD = new BigDecimal("500.00");

    public DiscountStrategy forSubtotal(BigDecimal subtotal) {
        if (subtotal.compareTo(THRESHOLD) >= 0) {
            return new PercentageDiscountStrategy();
        }
        return new NoDiscountStrategy();
    }
}
