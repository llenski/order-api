package com.llenski.orderapi.api.dto;

import com.llenski.orderapi.domain.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeOrderStatusRequest(
        @NotNull(message = "Status is required")
        OrderStatus status
) {
}
