package com.firstclub.membership.dto;

import com.firstclub.membership.domain.enums.TierLevel;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.List;

public final class BenefitDtos {
    private BenefitDtos() {
    }

    public record BenefitPreviewRequest(
            @NotNull @Positive BigDecimal orderAmount,
            @NotNull @PositiveOrZero BigDecimal deliveryFee) {
    }

    /** What the user's tier perks do to a hypothetical cart. */
    public record BenefitPreviewResponse(
            Long userId,
            TierLevel tier,
            BigDecimal orderAmount,
            BigDecimal originalDeliveryFee,
            boolean freeDeliveryApplied,
            BigDecimal discountPercent,
            BigDecimal discountAmount,
            BigDecimal payableDeliveryFee,
            BigDecimal finalPayable,
            List<String> appliedBenefits) {
    }
}
