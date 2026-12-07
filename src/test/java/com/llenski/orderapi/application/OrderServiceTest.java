package com.llenski.orderapi.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.llenski.orderapi.application.dto.CreateOrderItemRequest;
import com.llenski.orderapi.domain.exception.InsufficientStockException;
import com.llenski.orderapi.domain.factory.OrderFactory;
import com.llenski.orderapi.domain.model.Customer;
import com.llenski.orderapi.domain.model.Product;
import com.llenski.orderapi.domain.strategy.DiscountStrategyFactory;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests the order-creation rules through the factory (the only place that assembles an Order). */
class OrderServiceTest {

    private final OrderFactory orderFactory = new OrderFactory(new DiscountStrategyFactory());

    @Test
    void createShouldFailWhenStockIsInsufficient() {
        Customer customer = new Customer("Ana", "ana@example.com");
        Product product = new Product("Keyboard", "Mechanical", new BigDecimal("250.00"), 1);

        assertThrows(InsufficientStockException.class, () -> orderFactory.create(customer,
                List.of(new CreateOrderItemRequest(1L, 5)),
                Map.of(1L, product)));
    }

    @Test
    void createShouldApplyDiscountAbove500() {
        Customer customer = new Customer("Ana", "ana@example.com");
        Product product = new Product("Monitor", "27 inch", new BigDecimal("600.00"), 10);

        var order = orderFactory.create(customer,
                List.of(new CreateOrderItemRequest(1L, 1)),
                Map.of(1L, product));

        assertEquals(new BigDecimal("600.00"), order.getSubtotal());
        assertEquals(new BigDecimal("60.00"), order.getDiscount());
        assertEquals(new BigDecimal("540.00"), order.getTotal());
    }

    @Test
    void createShouldSnapshotPriceAtOrderTime() {
        Customer customer = new Customer("Ana", "ana@example.com");
        Product product = new Product("Mouse", "Wireless", new BigDecimal("120.00"), 10);

        var order = orderFactory.create(customer,
                List.of(new CreateOrderItemRequest(1L, 2)),
                Map.of(1L, product));

        assertEquals(new BigDecimal("240.00"), order.getTotal());
        assertEquals(new BigDecimal("120.00"), order.getItems().get(0).getUnitPrice());
    }
}
