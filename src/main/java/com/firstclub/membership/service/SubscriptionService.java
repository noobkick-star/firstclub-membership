package com.firstclub.membership.service;

import com.firstclub.membership.domain.MembershipPlan;
import com.firstclub.membership.domain.MembershipTier;
import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.User;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.dto.MembershipDtos.TierQualification;
import com.firstclub.membership.dto.SubscriptionDtos.SubscribeRequest;
import com.firstclub.membership.dto.SubscriptionDtos.SubscriptionResponse;
import com.firstclub.membership.exception.BusinessRuleException;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.MembershipPlanRepository;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.SubscriptionRepository;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.service.tier.TierEvaluationService;
import com.firstclub.membership.service.tier.TierEvaluator;
import com.firstclub.membership.support.DtoMapper;
import com.firstclub.membership.support.UserLockRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.locks.Lock;

/**
 * Owns the subscription lifecycle.
 *
 * <p><strong>Concurrency.</strong> {@link #subscribe} must guarantee at most
 * one ACTIVE subscription per user even under concurrent requests. A naive
 * "check-then-insert" inside a single transaction is racy. Here we take a
 * per-user application lock <em>around</em> a programmatic transaction (via
 * {@link TransactionTemplate}) so the check and the commit both complete before
 * the lock is released. Concurrent mutations of an existing subscription are
 * additionally guarded by the {@code @Version} optimistic lock on the entity.
 */
@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final MembershipPlanRepository planRepository;
    private final MembershipTierRepository tierRepository;
    private final TierEvaluationService tierEvaluationService;
    private final UserLockRegistry lockRegistry;
    private final TransactionTemplate txTemplate;

    public SubscriptionService(SubscriptionRepository subscriptionRepository,
                               UserRepository userRepository,
                               MembershipPlanRepository planRepository,
                               MembershipTierRepository tierRepository,
                               TierEvaluationService tierEvaluationService,
                               UserLockRegistry lockRegistry,
                               PlatformTransactionManager txManager) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.planRepository = planRepository;
        this.tierRepository = tierRepository;
        this.tierEvaluationService = tierEvaluationService;
        this.lockRegistry = lockRegistry;
        this.txTemplate = new TransactionTemplate(txManager);
    }

    public SubscriptionResponse subscribe(SubscribeRequest request) {
        Lock lock = lockRegistry.lockFor(request.userId());
        lock.lock();
        try {
            return txTemplate.execute(status -> doSubscribe(request));
        } finally {
            lock.unlock();
        }
    }

    private SubscriptionResponse doSubscribe(SubscribeRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> ResourceNotFoundException.of("User", request.userId()));

        if (subscriptionRepository.existsByUserIdAndStatus(user.getId(), SubscriptionStatus.ACTIVE)) {
            throw new BusinessRuleException(
                    "User already has an active subscription; cancel it before subscribing again");
        }

        MembershipPlan plan = planRepository.findByPlanType(request.planType())
                .orElseThrow(() -> ResourceNotFoundException.of("Plan", request.planType()));
        if (!plan.isActive()) {
            throw new BusinessRuleException("Plan " + request.planType() + " is not available");
        }

        MembershipTier tier = resolveTierForSubscribe(user.getId(), request.tier());

        Instant now = Instant.now();
        Instant end = now.plus(plan.getDurationInDays(), ChronoUnit.DAYS);
        Subscription subscription =
                new Subscription(user, plan, tier, now, end, request.autoRenew());

        return DtoMapper.toSubscriptionResponse(subscriptionRepository.save(subscription));
    }

    /**
     * If the caller asked for a specific tier, they must qualify for it.
     * Otherwise we assign the highest tier they currently qualify for.
     */
    private MembershipTier resolveTierForSubscribe(Long userId, TierLevel requested) {
        if (requested == null) {
            TierEvaluator.Result result = tierEvaluationService.evaluate(userId);
            return result.eligibleTier();
        }
        MembershipTier tier = requireTier(requested);
        assertQualifies(userId, requested);
        return tier;
    }

    @Transactional
    public SubscriptionResponse upgrade(Long subscriptionId, TierLevel target) {
        Subscription sub = requireActive(subscriptionId);
        TierLevel current = sub.getTier().getLevel();
        if (!target.isHigherThan(current)) {
            throw new BusinessRuleException(
                    "Upgrade target " + target + " is not higher than current tier " + current);
        }
        assertQualifies(sub.getUser().getId(), target);
        sub.setTier(requireTier(target));
        sub.touch();
        return DtoMapper.toSubscriptionResponse(subscriptionRepository.save(sub));
    }

    @Transactional
    public SubscriptionResponse downgrade(Long subscriptionId, TierLevel target) {
        Subscription sub = requireActive(subscriptionId);
        TierLevel current = sub.getTier().getLevel();
        if (!target.isLowerThan(current)) {
            throw new BusinessRuleException(
                    "Downgrade target " + target + " is not lower than current tier " + current);
        }
        sub.setTier(requireTier(target));
        sub.touch();
        return DtoMapper.toSubscriptionResponse(subscriptionRepository.save(sub));
    }

    @Transactional
    public SubscriptionResponse cancel(Long subscriptionId) {
        Subscription sub = requireActive(subscriptionId);
        sub.setStatus(SubscriptionStatus.CANCELLED);
        sub.setCancelledAt(Instant.now());
        sub.setAutoRenew(false);
        sub.touch();
        // Access remains valid until endDate; only auto-renewal is stopped.
        return DtoMapper.toSubscriptionResponse(subscriptionRepository.save(sub));
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getById(Long subscriptionId) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> ResourceNotFoundException.of("Subscription", subscriptionId));
        return DtoMapper.toSubscriptionResponse(sub);
    }

    private Subscription requireActive(Long subscriptionId) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> ResourceNotFoundException.of("Subscription", subscriptionId));
        if (!sub.isActive()) {
            throw new BusinessRuleException(
                    "Subscription " + subscriptionId + " is " + sub.getStatus()
                            + "; only ACTIVE subscriptions can be modified");
        }
        return sub;
    }

    private MembershipTier requireTier(TierLevel level) {
        return tierRepository.findByLevel(level)
                .orElseThrow(() -> ResourceNotFoundException.of("Tier", level));
    }

    private void assertQualifies(Long userId, TierLevel target) {
        TierEvaluator.Result result = tierEvaluationService.evaluate(userId);
        TierQualification q = result.breakdown().stream()
                .filter(b -> b.level() == target)
                .findFirst()
                .orElseThrow(() -> ResourceNotFoundException.of("Tier", target));
        if (!q.qualifies()) {
            throw new BusinessRuleException(
                    "User does not qualify for " + target + ". Unmet: "
                            + String.join("; ", q.unmetRequirements()));
        }
    }
}
