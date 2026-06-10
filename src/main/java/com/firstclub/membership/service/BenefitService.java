package com.firstclub.membership.service;

import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.TierBenefit;
import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.dto.BenefitDtos.BenefitPreviewRequest;
import com.firstclub.membership.dto.BenefitDtos.BenefitPreviewResponse;
import com.firstclub.membership.dto.TierDtos.BenefitResponse;
import com.firstclub.membership.exception.BusinessRuleException;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.SubscriptionRepository;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.support.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Resolves the perks granted by a user's active tier and shows their effect on
 * a hypothetical cart. Keeping perk application here (rather than scattered in
 * controllers) means new benefit types are handled in exactly one place.
 */
@Service
public class BenefitService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    public BenefitService(SubscriptionRepository subscriptionRepository,
                          UserRepository userRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<BenefitResponse> getActiveBenefits(Long userId) {
        return activeSubscription(userId)
                .map(sub -> sub.getTier().getBenefits().stream()
                        .map(DtoMapper::toBenefitResponse)
                        .toList())
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    public BenefitPreviewResponse preview(Long userId, BenefitPreviewRequest request) {
        Subscription sub = activeSubscription(userId)
                .orElseThrow(() -> new BusinessRuleException(
                        "User has no active membership; no benefits to apply"));

        List<TierBenefit> benefits = sub.getTier().getBenefits();
        List<String> applied = new ArrayList<>();

        boolean freeDelivery = false;
        BigDecimal discountPercent = BigDecimal.ZERO;
        for (TierBenefit benefit : benefits) {
            if (benefit.getType() == BenefitType.FREE_DELIVERY) {
                freeDelivery = true;
                applied.add(benefit.getDescription());
            } else if (benefit.getType() == BenefitType.EXTRA_DISCOUNT_PERCENT
                    && benefit.getValue() != null) {
                discountPercent = benefit.getValue();
                applied.add(benefit.getDescription());
            }
        }

        BigDecimal orderAmount = request.orderAmount();
        BigDecimal discountAmount = orderAmount
                .multiply(discountPercent)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal payableDelivery = freeDelivery ? BigDecimal.ZERO : request.deliveryFee();
        BigDecimal finalPayable = orderAmount.subtract(discountAmount).add(payableDelivery)
                .setScale(2, RoundingMode.HALF_UP);

        return new BenefitPreviewResponse(
                userId,
                sub.getTier().getLevel(),
                orderAmount,
                request.deliveryFee(),
                freeDelivery,
                discountPercent,
                discountAmount,
                payableDelivery,
                finalPayable,
                applied);
    }

    private java.util.Optional<Subscription> activeSubscription(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw ResourceNotFoundException.of("User", userId);
        }
        return subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE);
    }
}
