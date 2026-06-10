package com.firstclub.membership.domain;

import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.enums.TierLevel;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "membership_tiers")
public class MembershipTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 20)
    private TierLevel level;

    @Column(nullable = false)
    private String displayName;

    // Minimum number of orders in the evaluation window. 0 = no constraint.
    @Column(nullable = false)
    private int minMonthlyOrders;

    // Minimum total spend in the evaluation window. 0 = no constraint.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal minMonthlySpend = BigDecimal.ZERO;

    // If set, only users in this cohort qualify. null = no constraint.
    @Column
    private String requiredCohort;

    @OneToMany(mappedBy = "tier", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TierBenefit> benefits = new ArrayList<>();

    protected MembershipTier() {
    }

    public MembershipTier(TierLevel level, String displayName, int minMonthlyOrders,
                          BigDecimal minMonthlySpend, String requiredCohort) {
        this.level = level;
        this.displayName = displayName;
        this.minMonthlyOrders = minMonthlyOrders;
        this.minMonthlySpend = minMonthlySpend == null ? BigDecimal.ZERO : minMonthlySpend;
        this.requiredCohort = requiredCohort;
    }

    // Convenience helper that wires both sides of the association.
    public TierBenefit addBenefit(BenefitType type, BigDecimal value, String description) {
        TierBenefit benefit = new TierBenefit(this, type, value, description);
        this.benefits.add(benefit);
        return benefit;
    }

    public int getRank() {
        return level.getRank();
    }

    public Long getId() {
        return id;
    }

    public TierLevel getLevel() {
        return level;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public int getMinMonthlyOrders() {
        return minMonthlyOrders;
    }

    public void setMinMonthlyOrders(int minMonthlyOrders) {
        this.minMonthlyOrders = minMonthlyOrders;
    }

    public BigDecimal getMinMonthlySpend() {
        return minMonthlySpend;
    }

    public void setMinMonthlySpend(BigDecimal minMonthlySpend) {
        this.minMonthlySpend = minMonthlySpend == null ? BigDecimal.ZERO : minMonthlySpend;
    }

    public String getRequiredCohort() {
        return requiredCohort;
    }

    public void setRequiredCohort(String requiredCohort) {
        this.requiredCohort = requiredCohort;
    }

    public List<TierBenefit> getBenefits() {
        return benefits;
    }
}
