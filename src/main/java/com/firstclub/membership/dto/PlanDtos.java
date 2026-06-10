package com.firstclub.membership.dto;

import com.firstclub.membership.domain.enums.PlanType;

import java.math.BigDecimal;

public final class PlanDtos {
    private PlanDtos() {
    }

    public record PlanResponse(
            Long id,
            PlanType planType,
            String displayName,
            BigDecimal price,
            int durationInDays,
            boolean active) {
    }
}
