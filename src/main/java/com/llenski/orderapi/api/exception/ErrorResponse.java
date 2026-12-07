package com.llenski.orderapi.api.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(int status, String message, LocalDateTime timestamp) {
    public static Map<String, Object> body(int status, String message) {
        return Map.of(
                "status", status,
                "message", message,
                "timestamp", LocalDateTime.now().toString());
    }
}
