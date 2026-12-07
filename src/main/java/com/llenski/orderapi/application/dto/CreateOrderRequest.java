package com.llenski.orderapi.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CreateOrderRequest(
        @NotNull(message = "Customer id is required")
        Long customerId,

        @NotEmpty(message = "Order must have at least one item")
        List<@Valid CreateOrderItemRequest> items
) {
}
