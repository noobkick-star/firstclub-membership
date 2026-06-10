package com.firstclub.membership.service.tier;

import java.math.BigDecimal;

/**
 * Immutable snapshot of the signals used to decide a user's tier. Built once
 * per evaluation from order history + user profile, then passed to every rule.
 */
public record TierEvaluationContext(
        Long userId,
        String cohort,
        long ordersInWindow,
        BigDecimal spendInWindow) {
}
