package com.llenski.orderapi.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.llenski.orderapi.domain.model.OrderStatus;
import com.llenski.orderapi.domain.strategy.DiscountStrategyFactory;
import com.llenski.orderapi.domain.strategy.PercentageDiscountStrategy;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class DiscountAndStatusTest {

    @Test
    void discountIs10PercentFrom500() {
        PercentageDiscountStrategy strategy = new PercentageDiscountStrategy();
        assertEquals(new BigDecimal("60.00"), strategy.calculateDiscount(new BigDecimal("600.00")));
        assertEquals(BigDecimal.ZERO, strategy.calculateDiscount(new BigDecimal("499.99")));
    }

    @Test
    void factoryPicksStrategyBySubtotal() {
        DiscountStrategyFactory factory = new DiscountStrategyFactory();
        assertEquals(BigDecimal.ZERO,
                factory.forSubtotal(new BigDecimal("100.00")).calculateDiscount(new BigDecimal("100.00")));
        assertEquals(new BigDecimal("50.00"),
                factory.forSubtotal(new BigDecimal("500.00")).calculateDiscount(new BigDecimal("500.00")));
    }

    @Test
    void statusTransitionsFollowTheStateMachine() {
        assertTrue(OrderStatus.CREATED.canTransitionTo(OrderStatus.PAID));
        assertTrue(OrderStatus.CREATED.canTransitionTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.CREATED.canTransitionTo(OrderStatus.DELIVERED));
        assertFalse(OrderStatus.DELIVERED.canTransitionTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.CANCELLED.canTransitionTo(OrderStatus.PAID));
    }
}
