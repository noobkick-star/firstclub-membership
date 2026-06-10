package com.firstclub.membership.service;

import com.firstclub.membership.domain.MembershipTier;
import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.dto.MembershipDtos.MembershipStatusResponse;
import com.firstclub.membership.dto.TierDtos.BenefitResponse;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.SubscriptionRepository;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.service.tier.TierEvaluationService;
import com.firstclub.membership.service.tier.TierEvaluator;
import com.firstclub.membership.support.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Read model for "what membership do I have right now" plus the criteria-driven
 * tier refresh that moves a user to whatever tier they currently qualify for.
 *
 * <p>This complements {@code SubscriptionService}'s explicit upgrade/downgrade:
 * those are user-initiated, whereas {@link #refreshTier} is the system applying
 * the tiering rules (order count / spend / cohort) automatically.
 */
@Service
public class MembershipService {

    private final SubscriptionRepository subscriptionRepository;
    private final MembershipTierRepository tierRepository;
    private final UserRepository userRepository;
    private final BenefitService benefitService;
    private final TierEvaluationService tierEvaluationService;

    public MembershipService(SubscriptionRepository subscriptionRepository,
                             MembershipTierRepository tierRepository,
                             UserRepository userRepository,
                             BenefitService benefitService,
                             TierEvaluationService tierEvaluationService) {
        this.subscriptionRepository = subscriptionRepository;
        this.tierRepository = tierRepository;
        this.userRepository = userRepository;
        this.benefitService = benefitService;
        this.tierEvaluationService = tierEvaluationService;
    }

    @Transactional(readOnly = true)
    public MembershipStatusResponse getStatus(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw ResourceNotFoundException.of("User", userId);
        }
        return subscriptionRepository
                .findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
                .map(sub -> {
                    List<BenefitResponse> benefits = sub.getTier().getBenefits().stream()
                            .map(DtoMapper::toBenefitResponse)
                            .toList();
                    return new MembershipStatusResponse(
                            userId,
                            true,
                            DtoMapper.toSubscriptionResponse(sub),
                            benefits,
                            sub.getEndDate(),
                            DtoMapper.daysRemaining(sub.getEndDate()));
                })
                .orElseGet(() -> MembershipStatusResponse.none(userId));
    }

    /**
     * Re-evaluates the user against the tiering criteria and, if they have an
     * active subscription, moves it to the qualifying tier (up or down).
     */
    @Transactional
    public MembershipStatusResponse refreshTier(Long userId) {
        TierEvaluator.Result result = tierEvaluationService.evaluate(userId);
        TierLevel eligible = result.eligibleTier().getLevel();

        Subscription sub = subscriptionRepository
                .findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
                .orElse(null);

        if (sub != null && sub.getTier().getLevel() != eligible) {
            MembershipTier newTier = tierRepository.findByLevel(eligible)
                    .orElseThrow(() -> ResourceNotFoundException.of("Tier", eligible));
            sub.setTier(newTier);
            sub.touch();
            subscriptionRepository.save(sub);
        }
        return getStatus(userId);
    }
}
