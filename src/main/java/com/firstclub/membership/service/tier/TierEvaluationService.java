package com.firstclub.membership.service.tier;

import com.firstclub.membership.domain.MembershipTier;
import com.firstclub.membership.domain.User;
import com.firstclub.membership.dto.MembershipDtos.TierEvaluationResponse;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.OrderRepository;
import com.firstclub.membership.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.time.LocalDate;
import java.util.List;

/**
 * Computes a user's tier-qualification context from their order history and
 * profile, then delegates the decision to {@link TierEvaluator}.
 */
@Service
public class TierEvaluationService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final MembershipTierRepository tierRepository;
    private final TierEvaluator tierEvaluator;
    private final String window;

    public TierEvaluationService(UserRepository userRepository,
                                 OrderRepository orderRepository,
                                 MembershipTierRepository tierRepository,
                                 TierEvaluator tierEvaluator,
                                 @Value("${membership.tier-evaluation.window:CALENDAR_MONTH}") String window) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.tierRepository = tierRepository;
        this.tierEvaluator = tierEvaluator;
        this.window = window;
    }

    @Transactional(readOnly = true)
    public TierEvaluator.Result evaluate(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", userId));

        Instant from = windowStart();
        long orders = orderRepository.countByUserSince(userId, from);
        BigDecimal spend = orderRepository.sumByUserSince(userId, from);
        if (spend == null) {
            spend = BigDecimal.ZERO;
        }

        TierEvaluationContext context =
                new TierEvaluationContext(userId, user.getCohort(), orders, spend);

        List<MembershipTier> tiers = tierRepository.findAll();
        return tierEvaluator.evaluate(context, tiers);
    }

    @Transactional(readOnly = true)
    public TierEvaluationResponse evaluateAsResponse(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", userId));

        Instant from = windowStart();
        long orders = orderRepository.countByUserSince(userId, from);
        BigDecimal spend = orderRepository.sumByUserSince(userId, from);
        if (spend == null) {
            spend = BigDecimal.ZERO;
        }

        TierEvaluationContext context =
                new TierEvaluationContext(userId, user.getCohort(), orders, spend);
        TierEvaluator.Result result = tierEvaluator.evaluate(context, tierRepository.findAll());

        return new TierEvaluationResponse(
                userId,
                user.getCohort(),
                orders,
                spend,
                result.eligibleTier().getLevel(),
                result.breakdown());
    }

    private Instant windowStart() {
        if ("ROLLING_30_DAYS".equalsIgnoreCase(window)) {
            return Instant.now().minus(30, ChronoUnit.DAYS);
        }
        // CALENDAR_MONTH (default): first instant of the current month, UTC.
        LocalDate firstOfMonth = LocalDate.now(ZoneOffset.UTC).with(TemporalAdjusters.firstDayOfMonth());
        return firstOfMonth.atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
