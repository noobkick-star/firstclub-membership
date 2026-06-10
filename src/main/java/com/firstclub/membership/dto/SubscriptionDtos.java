package com.firstclub.membership.dto;

import com.firstclub.membership.domain.enums.PlanType;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierLevel;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public final class SubscriptionDtos {
    private SubscriptionDtos() {
    }

    /**
     * Subscribe request. {@code tier} is optional: when omitted the system
     * assigns the highest tier the user currently qualifies for.
     */
    public record SubscribeRequest(
            @NotNull Long userId,
            @NotNull PlanType planType,
            TierLevel tier,
            boolean autoRenew) {
    }

    public record ChangeTierRequest(@NotNull TierLevel targetTier) {
    }

    public record SubscriptionResponse(
            Long id,
            Long userId,
            PlanType planType,
            TierLevel tier,
            SubscriptionStatus status,
            Instant startDate,
            Instant endDate,
            Instant cancelledAt,
            boolean autoRenew,
            long daysRemaining) {
    }
}
