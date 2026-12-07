package com.llenski.orderapi.domain.factory;

import com.llenski.orderapi.application.dto.CreateOrderItemRequest;
import com.llenski.orderapi.domain.exception.InsufficientStockException;
import com.llenski.orderapi.domain.model.Customer;
import com.llenski.orderapi.domain.model.Order;
import com.llenski.orderapi.domain.model.OrderItem;
import com.llenski.orderapi.domain.model.Product;
import com.llenski.orderapi.domain.strategy.DiscountStrategyFactory;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Factory pattern: the only place that knows how to assemble a valid Order.
 * Validates stock, snapshots the price at order time and applies the discount rule.
 */
@Component
public class OrderFactory {

    private final DiscountStrategyFactory discountFactory;

    public OrderFactory(DiscountStrategyFactory discountFactory) {
        this.discountFactory = discountFactory;
    }

    public Order create(Customer customer, List<CreateOrderItemRequest> itemRequests,
                        Map<Long, Product> productsById) {
        Order order = new Order(customer);
        for (CreateOrderItemRequest req : itemRequests) {
            Product product = productsById.get(req.productId());
            if (product == null) {
                throw new IllegalArgumentException("Product not found with id " + req.productId());
            }
            if (!product.isActive()) {
                throw new IllegalStateException("Product '" + product.getName() + "' is inactive");
            }
            if (req.quantity() > product.getStock()) {
                throw new InsufficientStockException(product.getName(), req.quantity(), product.getStock());
            }
            order.addItem(new OrderItem(product, req.quantity(), product.getPrice()));
        }
        BigDecimal subtotal = order.getItems().stream()
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = discountFactory.forSubtotal(subtotal).calculateDiscount(subtotal);
        order.recalculate(discount);
        return order;
    }

    public static Map<Long, Product> indexById(List<Product> products) {
        return products.stream().collect(Collectors.toMap(Product::getId, Function.identity()));
    }
}
