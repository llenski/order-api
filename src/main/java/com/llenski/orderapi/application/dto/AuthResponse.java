package com.llenski.orderapi.application.dto;

public record AuthResponse(String token, String email, String role) {
}
