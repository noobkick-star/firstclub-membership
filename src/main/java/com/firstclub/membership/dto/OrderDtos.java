package com.firstclub.membership.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;

public final class OrderDtos {
    private OrderDtos() {
    }

    public record CreateOrderRequest(
            @NotNull Long userId,
            @NotNull @Positive BigDecimal amount) {
    }

    public record OrderResponse(Long id, Long userId, BigDecimal amount, Instant createdAt) {
    }
}
