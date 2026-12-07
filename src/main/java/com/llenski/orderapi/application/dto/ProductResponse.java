package com.llenski.orderapi.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        int stock,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
