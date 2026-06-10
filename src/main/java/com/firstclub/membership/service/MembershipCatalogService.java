package com.firstclub.membership.service;

import com.firstclub.membership.domain.MembershipTier;
import com.firstclub.membership.domain.TierBenefit;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.dto.PlanDtos.PlanResponse;
import com.firstclub.membership.dto.TierDtos.ConfigureBenefitRequest;
import com.firstclub.membership.dto.TierDtos.TierResponse;
import com.firstclub.membership.dto.TierDtos.UpdateTierRequirementsRequest;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.MembershipPlanRepository;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.support.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Read access to the plan/tier catalog, plus admin operations to reconfigure
 * tier requirements and benefits at runtime (no redeploy needed).
 */
@Service
public class MembershipCatalogService {

    private final MembershipPlanRepository planRepository;
    private final MembershipTierRepository tierRepository;

    public MembershipCatalogService(MembershipPlanRepository planRepository,
                                    MembershipTierRepository tierRepository) {
        this.planRepository = planRepository;
        this.tierRepository = tierRepository;
    }

    @Transactional(readOnly = true)
    public List<PlanResponse> getPlans() {
        return planRepository.findByActiveTrueOrderByPriceAsc().stream()
                .map(DtoMapper::toPlanResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TierResponse> getTiers() {
        return tierRepository.findAllWithBenefits().stream()
                .map(DtoMapper::toTierResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TierResponse getTier(TierLevel level) {
        return DtoMapper.toTierResponse(requireTier(level));
    }

    /** Adds a benefit to a tier, replacing any existing benefit of the same type. */
    @Transactional
    public TierResponse configureBenefit(TierLevel level, ConfigureBenefitRequest request) {
        MembershipTier tier = requireTier(level);
        tier.getBenefits().removeIf(b -> b.getType() == request.type());
        String description = request.description() != null ? request.description()
                : request.type().name();
        tier.addBenefit(request.type(), request.value(), description);
        tierRepository.save(tier);
        return DtoMapper.toTierResponse(tier);
    }

    @Transactional
    public TierResponse updateRequirements(TierLevel level, UpdateTierRequirementsRequest request) {
        MembershipTier tier = requireTier(level);
        if (request.minMonthlyOrders() != null) {
            tier.setMinMonthlyOrders(request.minMonthlyOrders());
        }
        if (request.minMonthlySpend() != null) {
            tier.setMinMonthlySpend(request.minMonthlySpend());
        }
        tier.setRequiredCohort(request.requiredCohort());
        tierRepository.save(tier);
        return DtoMapper.toTierResponse(tier);
    }

    private MembershipTier requireTier(TierLevel level) {
        return tierRepository.findByLevel(level)
                .orElseThrow(() -> ResourceNotFoundException.of("Tier", level));
    }
}
