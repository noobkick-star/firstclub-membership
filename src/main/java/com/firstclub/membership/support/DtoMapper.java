package com.firstclub.membership.support;

import com.firstclub.membership.domain.MembershipPlan;
import com.firstclub.membership.domain.MembershipTier;
import com.firstclub.membership.domain.Order;
import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.TierBenefit;
import com.firstclub.membership.domain.User;
import com.firstclub.membership.dto.OrderDtos.OrderResponse;
import com.firstclub.membership.dto.PlanDtos.PlanResponse;
import com.firstclub.membership.dto.SubscriptionDtos.SubscriptionResponse;
import com.firstclub.membership.dto.TierDtos.BenefitResponse;
import com.firstclub.membership.dto.TierDtos.TierResponse;
import com.firstclub.membership.dto.UserDtos.UserResponse;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Centralised entity -> DTO conversion. Kept as pure static helpers so it has
 * no Spring lifecycle of its own; callers must invoke these inside an active
 * transaction when lazy associations are traversed.
 */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static UserResponse toUserResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCohort());
    }

    public static PlanResponse toPlanResponse(MembershipPlan plan) {
        return new PlanResponse(
                plan.getId(),
                plan.getPlanType(),
                plan.getDisplayName(),
                plan.getPrice(),
                plan.getDurationInDays(),
                plan.isActive());
    }

    public static BenefitResponse toBenefitResponse(TierBenefit benefit) {
        return new BenefitResponse(benefit.getType(), benefit.getValue(), benefit.getDescription());
    }

    public static TierResponse toTierResponse(MembershipTier tier) {
        List<BenefitResponse> benefits = tier.getBenefits().stream()
                .map(DtoMapper::toBenefitResponse)
                .toList();
        return new TierResponse(
                tier.getId(),
                tier.getLevel(),
                tier.getRank(),
                tier.getDisplayName(),
                tier.getMinMonthlyOrders(),
                tier.getMinMonthlySpend(),
                tier.getRequiredCohort(),
                benefits);
    }

    public static SubscriptionResponse toSubscriptionResponse(Subscription sub) {
        return new SubscriptionResponse(
                sub.getId(),
                sub.getUser().getId(),
                sub.getPlan().getPlanType(),
                sub.getTier().getLevel(),
                sub.getStatus(),
                sub.getStartDate(),
                sub.getEndDate(),
                sub.getCancelledAt(),
                sub.isAutoRenew(),
                daysRemaining(sub.getEndDate()));
    }

    public static OrderResponse toOrderResponse(Order order) {
        return new OrderResponse(order.getId(), order.getUser().getId(), order.getAmount(),
                order.getCreatedAt());
    }

    public static long daysRemaining(Instant endDate) {
        long days = Duration.between(Instant.now(), endDate).toDays();
        return Math.max(days, 0);
    }
}
