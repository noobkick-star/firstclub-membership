package com.firstclub.membership.dto;

import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.dto.SubscriptionDtos.SubscriptionResponse;
import com.firstclub.membership.dto.TierDtos.BenefitResponse;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class MembershipDtos {
    private MembershipDtos() {
    }

    /** Snapshot of a user's current membership, expiry, and active perks. */
    public record MembershipStatusResponse(
            Long userId,
            boolean hasActiveMembership,
            SubscriptionResponse subscription,
            List<BenefitResponse> benefits,
            Instant expiresAt,
            long daysRemaining) {

        public static MembershipStatusResponse none(Long userId) {
            return new MembershipStatusResponse(userId, false, null, List.of(), null, 0);
        }
    }

    /** Per-tier breakdown of why a user does or does not qualify. */
    public record TierQualification(
            TierLevel level,
            boolean qualifies,
            List<String> unmetRequirements) {
    }

    public record TierEvaluationResponse(
            Long userId,
            String cohort,
            long ordersInWindow,
            BigDecimal spendInWindow,
            TierLevel eligibleTier,
            List<TierQualification> breakdown) {
    }
}
