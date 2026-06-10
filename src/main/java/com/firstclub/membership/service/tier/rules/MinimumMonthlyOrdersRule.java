package com.firstclub.membership.service.tier.rules;

import com.firstclub.membership.domain.MembershipTier;
import com.firstclub.membership.service.tier.TierEvaluationContext;
import com.firstclub.membership.service.tier.TierQualificationRule;
import org.springframework.stereotype.Component;

/** Qualifies when the user placed at least {@code minMonthlyOrders} orders. */
@Component
public class MinimumMonthlyOrdersRule implements TierQualificationRule {

    @Override
    public boolean isSatisfiedBy(TierEvaluationContext context, MembershipTier tier) {
        return context.ordersInWindow() >= tier.getMinMonthlyOrders();
    }

    @Override
    public String describeRequirement(MembershipTier tier) {
        return "at least " + tier.getMinMonthlyOrders() + " order(s) in the evaluation window";
    }
}
