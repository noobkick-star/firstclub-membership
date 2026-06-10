package com.firstclub.membership.service.tier.rules;

import com.firstclub.membership.domain.MembershipTier;
import com.firstclub.membership.service.tier.TierEvaluationContext;
import com.firstclub.membership.service.tier.TierQualificationRule;
import org.springframework.stereotype.Component;

/**
 * Qualifies when the tier is open to everyone (no required cohort) or the user
 * belongs to the required cohort.
 */
@Component
public class CohortRule implements TierQualificationRule {

    @Override
    public boolean isSatisfiedBy(TierEvaluationContext context, MembershipTier tier) {
        String required = tier.getRequiredCohort();
        if (required == null || required.isBlank()) {
            return true;
        }
        return required.equalsIgnoreCase(context.cohort());
    }

    @Override
    public String describeRequirement(MembershipTier tier) {
        return "membership of cohort '" + tier.getRequiredCohort() + "'";
    }
}
