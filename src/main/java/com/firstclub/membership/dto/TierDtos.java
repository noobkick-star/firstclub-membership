package com.firstclub.membership.dto;

import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.enums.TierLevel;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public final class TierDtos {
    private TierDtos() {
    }

    public record BenefitResponse(BenefitType type, BigDecimal value, String description) {
    }

    public record TierResponse(
            Long id,
            TierLevel level,
            int rank,
            String displayName,
            int minMonthlyOrders,
            BigDecimal minMonthlySpend,
            String requiredCohort,
            List<BenefitResponse> benefits) {
    }

    /** Admin: add or replace a benefit on a tier (demonstrates configurability). */
    public record ConfigureBenefitRequest(
            @NotNull BenefitType type,
            BigDecimal value,
            String description) {
    }

    /** Admin: adjust the qualification thresholds for a tier. */
    public record UpdateTierRequirementsRequest(
            Integer minMonthlyOrders,
            BigDecimal minMonthlySpend,
            String requiredCohort) {
    }
}
