package com.firstclub.membership.service.tier;

import com.firstclub.membership.domain.MembershipTier;
import com.firstclub.membership.dto.MembershipDtos.TierQualification;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Pure decision logic for tier assignment. Holds no state and touches no
 * database — it takes a {@link TierEvaluationContext} plus the candidate tiers
 * and returns the result. This makes it trivially unit-testable.
 *
 * <p>Spring injects every {@link TierQualificationRule} bean, so adding a new
 * criterion requires no change here. A user qualifies for a tier only when
 * <em>all</em> rules pass; the user is assigned the highest such tier.
 */
@Component
public class TierEvaluator {

    private final List<TierQualificationRule> rules;

    public TierEvaluator(List<TierQualificationRule> rules) {
        this.rules = rules;
    }

    /**
     * @param context candidate tiers, highest-rank first, are evaluated until
     *                one fully qualifies.
     * @return the breakdown for every tier (highest rank first) and the chosen
     *         tier. The lowest-ranked tier is the baseline everyone receives.
     */
    public Result evaluate(TierEvaluationContext context, List<MembershipTier> tiers) {
        if (tiers.isEmpty()) {
            throw new IllegalStateException("No membership tiers are configured");
        }

        List<MembershipTier> byRankDesc = tiers.stream()
                .sorted(Comparator.comparingInt(MembershipTier::getRank).reversed())
                .toList();

        List<TierQualification> breakdown = new ArrayList<>();
        MembershipTier chosen = null;

        for (MembershipTier tier : byRankDesc) {
            List<String> unmet = new ArrayList<>();
            for (TierQualificationRule rule : rules) {
                if (!rule.isSatisfiedBy(context, tier)) {
                    unmet.add(rule.describeRequirement(tier));
                }
            }
            boolean qualifies = unmet.isEmpty();
            breakdown.add(new TierQualification(tier.getLevel(), qualifies, List.copyOf(unmet)));
            if (qualifies && chosen == null) {
                chosen = tier;
            }
        }

        if (chosen == null) {
            // Fall back to the lowest-ranked tier as the universal baseline.
            chosen = byRankDesc.get(byRankDesc.size() - 1);
        }
        return new Result(chosen, breakdown);
    }

    public record Result(MembershipTier eligibleTier, List<TierQualification> breakdown) {
    }
}
