package com.pawcare.model;

import java.math.BigDecimal;

/**
 * How much a staff member earns for one completed treatment record.
 *
 * <p>This is an interface: it only says WHAT a payout rule can do. Each class that implements it
 * decides HOW. The PayoutService can then work with "any PayoutRule" without knowing which one it
 * has (polymorphism).
 */
public interface PayoutRule {

    BigDecimal calculate(TreatmentRecord record);
}
