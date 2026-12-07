package com.llenski.orderapi.application.mapper;

import com.llenski.orderapi.application.dto.OrderItemResponse;
import com.llenski.orderapi.application.dto.OrderResponse;
import com.llenski.orderapi.application.dto.ProductResponse;
import com.llenski.orderapi.domain.model.Order;
import com.llenski.orderapi.domain.model.Product;
import java.util.List;

/** Mapper: entities never leak to the API. One place converts domain -> response DTOs. */
public final class OrderMapper {

    private OrderMapper() {
    }

    public static OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.lineTotal()))
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getCustomer().getName(),
                order.getStatus(),
                order.getSubtotal(),
                order.getDiscount(),
                order.getTotal(),
                items,
                order.getCreatedAt(),
                order.getUpdatedAt());
    }

    public static ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.isActive(),
                product.getCreatedAt(),
                product.getUpdatedAt());
    }
}
