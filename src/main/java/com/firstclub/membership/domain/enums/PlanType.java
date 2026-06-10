package com.firstclub.membership.domain.enums;

/**
 * Billing cadence of a membership plan. Duration is intrinsic to the cadence,
 * so it lives here rather than being duplicated per plan row.
 */
public enum PlanType {
    MONTHLY(30),
    QUARTERLY(90),
    YEARLY(365);

    private final int durationInDays;

    PlanType(int durationInDays) {
        this.durationInDays = durationInDays;
    }

    public int getDurationInDays() {
        return durationInDays;
    }
}
