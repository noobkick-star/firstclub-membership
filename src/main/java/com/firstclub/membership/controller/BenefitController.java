package com.firstclub.membership.controller;

import com.firstclub.membership.dto.BenefitDtos.BenefitPreviewRequest;
import com.firstclub.membership.dto.BenefitDtos.BenefitPreviewResponse;
import com.firstclub.membership.dto.TierDtos.BenefitResponse;
import com.firstclub.membership.service.BenefitService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users/{userId}/benefits")
public class BenefitController {

    private final BenefitService benefitService;

    public BenefitController(BenefitService benefitService) {
        this.benefitService = benefitService;
    }

    @GetMapping
    public List<BenefitResponse> getBenefits(@PathVariable Long userId) {
        return benefitService.getActiveBenefits(userId);
    }

    @PostMapping("/preview")
    public BenefitPreviewResponse preview(@PathVariable Long userId,
                                          @Valid @RequestBody BenefitPreviewRequest request) {
        return benefitService.preview(userId, request);
    }
}
