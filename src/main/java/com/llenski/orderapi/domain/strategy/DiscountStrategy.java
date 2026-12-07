package com.llenski.orderapi.domain.strategy;

import java.math.BigDecimal;

/** Strategy pattern: discount rules are interchangeable and independently testable. */
public interface DiscountStrategy {
    BigDecimal calculateDiscount(BigDecimal subtotal);
}
