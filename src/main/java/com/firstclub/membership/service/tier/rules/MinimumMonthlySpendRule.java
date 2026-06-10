package com.firstclub.membership.service.tier.rules;

import com.firstclub.membership.domain.MembershipTier;
import com.firstclub.membership.service.tier.TierEvaluationContext;
import com.firstclub.membership.service.tier.TierQualificationRule;
import org.springframework.stereotype.Component;

/** Qualifies when total spend meets the tier's {@code minMonthlySpend}. */
@Component
public class MinimumMonthlySpendRule implements TierQualificationRule {

    @Override
    public boolean isSatisfiedBy(TierEvaluationContext context, MembershipTier tier) {
        return context.spendInWindow().compareTo(tier.getMinMonthlySpend()) >= 0;
    }

    @Override
    public String describeRequirement(MembershipTier tier) {
        return "at least " + tier.getMinMonthlySpend() + " total spend in the evaluation window";
    }
}
