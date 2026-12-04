package com.pawcare.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** The staff member earns a percentage of what the service cost (used for vets). */
public class PercentageRule implements PayoutRule {

    private final BigDecimal percentage;

    public PercentageRule(BigDecimal percentage) {
        this.percentage = Require.money(percentage, "percentage");
    }

    @Override
    public BigDecimal calculate(TreatmentRecord record) {
        // cost * percentage / 100, rounded to cents
        return record.getCost().multiply(percentage).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getPercentage() {
        return percentage;
    }
}
