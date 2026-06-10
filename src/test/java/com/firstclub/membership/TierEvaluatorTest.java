package com.firstclub.membership;

import com.firstclub.membership.domain.MembershipTier;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.dto.MembershipDtos.TierQualification;
import com.firstclub.membership.service.tier.TierEvaluationContext;
import com.firstclub.membership.service.tier.TierEvaluator;
import com.firstclub.membership.service.tier.TierQualificationRule;
import com.firstclub.membership.service.tier.rules.CohortRule;
import com.firstclub.membership.service.tier.rules.MinimumMonthlyOrdersRule;
import com.firstclub.membership.service.tier.rules.MinimumMonthlySpendRule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pure unit tests for the tier decision logic. No Spring context, no database:
 * the evaluator is deliberately a plain object so it can be tested like this.
 */
class TierEvaluatorTest {

    private final List<TierQualificationRule> rules = List.of(
            new MinimumMonthlyOrdersRule(),
            new MinimumMonthlySpendRule(),
            new CohortRule());

    private final TierEvaluator evaluator = new TierEvaluator(rules);

    private final MembershipTier silver =
            new MembershipTier(TierLevel.SILVER, "Silver", 0, BigDecimal.ZERO, null);
    private final MembershipTier gold =
            new MembershipTier(TierLevel.GOLD, "Gold", 3, new BigDecimal("5000"), null);
    private final MembershipTier platinum =
            new MembershipTier(TierLevel.PLATINUM, "Platinum", 6, new BigDecimal("15000"), null);
    private final MembershipTier employeeOnly =
            new MembershipTier(TierLevel.PLATINUM, "Platinum", 0, BigDecimal.ZERO, "EMPLOYEE");

    private final List<MembershipTier> tiers = List.of(silver, gold, platinum);

    @Test
    void assignsSilverWhenNoActivity() {
        var ctx = new TierEvaluationContext(1L, null, 0, BigDecimal.ZERO);
        var result = evaluator.evaluate(ctx, tiers);
        assertThat(result.eligibleTier().getLevel()).isEqualTo(TierLevel.SILVER);
    }

    @Test
    void assignsGoldWhenOrdersAndSpendMeetGoldButNotPlatinum() {
        var ctx = new TierEvaluationContext(1L, null, 3, new BigDecimal("6000"));
        var result = evaluator.evaluate(ctx, tiers);
        assertThat(result.eligibleTier().getLevel()).isEqualTo(TierLevel.GOLD);
    }

    @Test
    void assignsPlatinumWhenAllCriteriaMet() {
        var ctx = new TierEvaluationContext(1L, null, 6, new BigDecimal("18000"));
        var result = evaluator.evaluate(ctx, tiers);
        assertThat(result.eligibleTier().getLevel()).isEqualTo(TierLevel.PLATINUM);
    }

    @Test
    void doesNotAssignGoldWhenSpendShortfall() {
        // enough orders, but spend below Gold threshold -> stays Silver
        var ctx = new TierEvaluationContext(1L, null, 5, new BigDecimal("1000"));
        var result = evaluator.evaluate(ctx, tiers);
        assertThat(result.eligibleTier().getLevel()).isEqualTo(TierLevel.SILVER);

        TierQualification goldRow = result.breakdown().stream()
                .filter(b -> b.level() == TierLevel.GOLD).findFirst().orElseThrow();
        assertThat(goldRow.qualifies()).isFalse();
        assertThat(goldRow.unmetRequirements()).isNotEmpty();
    }

    @Test
    void cohortGateBlocksNonMembers() {
        var ctx = new TierEvaluationContext(1L, "REGULAR", 99, new BigDecimal("99999"));
        var result = evaluator.evaluate(ctx, List.of(silver, employeeOnly));
        // employeeOnly requires the EMPLOYEE cohort; this user is REGULAR.
        assertThat(result.eligibleTier().getLevel()).isEqualTo(TierLevel.SILVER);
    }

    @Test
    void cohortGateAllowsMembers() {
        var ctx = new TierEvaluationContext(1L, "EMPLOYEE", 0, BigDecimal.ZERO);
        var result = evaluator.evaluate(ctx, List.of(silver, employeeOnly));
        assertThat(result.eligibleTier().getLevel()).isEqualTo(TierLevel.PLATINUM);
    }
}
