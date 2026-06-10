package com.firstclub.membership.controller;

import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.dto.PlanDtos.PlanResponse;
import com.firstclub.membership.dto.TierDtos.ConfigureBenefitRequest;
import com.firstclub.membership.dto.TierDtos.TierResponse;
import com.firstclub.membership.dto.TierDtos.UpdateTierRequirementsRequest;
import com.firstclub.membership.service.MembershipCatalogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/v1")
public class CatalogController {

    private final MembershipCatalogService catalogService;

    public CatalogController(MembershipCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/plans")
    public List<PlanResponse> getPlans() {
        return catalogService.getPlans();
    }

    @GetMapping("/tiers")
    public List<TierResponse> getTiers() {
        return catalogService.getTiers();
    }

    @GetMapping("/tiers/{level}")
    public TierResponse getTier(@PathVariable TierLevel level) {
        return catalogService.getTier(level);
    }

    @PostMapping("/tiers/{level}/benefits")
    public TierResponse configureBenefit(@PathVariable TierLevel level,
                                         @Valid @RequestBody ConfigureBenefitRequest request) {
        return catalogService.configureBenefit(level, request);
    }

    @PutMapping("/tiers/{level}/requirements")
    public TierResponse updateRequirements(@PathVariable TierLevel level,
                                           @RequestBody UpdateTierRequirementsRequest request) {
        return catalogService.updateRequirements(level, request);
    }
}
