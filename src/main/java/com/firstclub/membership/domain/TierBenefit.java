package com.firstclub.membership.domain;

import com.firstclub.membership.domain.enums.BenefitType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * A single perk granted by a tier. {@code value} carries a numeric parameter
 * where relevant (e.g. the discount percentage for {@code EXTRA_DISCOUNT_PERCENT});
 * it is null for flag-style perks such as {@code FREE_DELIVERY}.
 */
@Entity
@Table(name = "tier_benefits")
public class TierBenefit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private BenefitType type;

    @Column(name = "benefit_value", precision = 12, scale = 2)
    private BigDecimal value;

    @Column(nullable = false)
    private String description;

    protected TierBenefit() {
    }

    public TierBenefit(MembershipTier tier, BenefitType type, BigDecimal value, String description) {
        this.tier = tier;
        this.type = type;
        this.value = value;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public MembershipTier getTier() {
        return tier;
    }

    public BenefitType getType() {
        return type;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
