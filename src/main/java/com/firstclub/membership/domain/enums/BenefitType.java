package com.firstclub.membership.domain.enums;

/**
 * Catalog of perks a tier can grant. Adding a new perk is a matter of adding a
 * constant here and (optionally) teaching {@code BenefitService} how to apply
 * it at checkout; existing tiers/benefits are unaffected.
 */
public enum BenefitType {
    FREE_DELIVERY,
    EXTRA_DISCOUNT_PERCENT,
    EARLY_ACCESS_TO_SALES,
    EXCLUSIVE_DEALS,
    PRIORITY_SUPPORT
}
