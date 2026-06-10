package com.firstclub.membership.controller;

import com.firstclub.membership.dto.MembershipDtos.MembershipStatusResponse;
import com.firstclub.membership.dto.MembershipDtos.TierEvaluationResponse;
import com.firstclub.membership.service.MembershipService;
import com.firstclub.membership.service.tier.TierEvaluationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/{userId}")
public class MembershipController {

    private final MembershipService membershipService;
    private final TierEvaluationService tierEvaluationService;

    public MembershipController(MembershipService membershipService,
                                TierEvaluationService tierEvaluationService) {
        this.membershipService = membershipService;
        this.tierEvaluationService = tierEvaluationService;
    }

    @GetMapping("/membership")
    public MembershipStatusResponse getMembership(@PathVariable Long userId) {
        return membershipService.getStatus(userId);
    }

    @GetMapping("/tier-evaluation")
    public TierEvaluationResponse evaluateTier(@PathVariable Long userId) {
        return tierEvaluationService.evaluateAsResponse(userId);
    }

    @PostMapping("/tier-refresh")
    public MembershipStatusResponse refreshTier(@PathVariable Long userId) {
        return membershipService.refreshTier(userId);
    }
}
