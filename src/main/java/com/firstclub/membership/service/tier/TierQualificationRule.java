package com.firstclub.membership.service.tier;

import com.firstclub.membership.domain.MembershipTier;

/**
 * A single, independent criterion that a user must satisfy to qualify for a
 * tier. New criteria are added by implementing this interface and annotating
 * the implementation with {@code @Component} — Spring injects all of them into
 * {@link TierEvaluator} automatically, so the evaluator never changes
 * (Open/Closed Principle).
 */
public interface TierQualificationRule {

    /** @return true if {@code context} satisfies this rule for {@code tier}. */
    boolean isSatisfiedBy(TierEvaluationContext context, MembershipTier tier);

    /** Human-readable requirement, surfaced when a user falls short. */
    String describeRequirement(MembershipTier tier);
}
