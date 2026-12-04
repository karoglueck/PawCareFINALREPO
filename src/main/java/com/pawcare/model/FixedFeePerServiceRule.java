package com.pawcare.model;

import java.math.BigDecimal;

/** The staff member earns the same fixed amount for every completed service (used for groomers). */
public class FixedFeePerServiceRule implements PayoutRule {

    private final BigDecimal fee;

    public FixedFeePerServiceRule(BigDecimal fee) {
        this.fee = Require.money(fee, "fee");
    }

    @Override
    public BigDecimal calculate(TreatmentRecord record) {
        return fee;
    }

    public BigDecimal getFee() {
        return fee;
    }
}
