package com.pawcare.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Shows polymorphism: two classes implement the same interface in different ways. */
class PayoutRuleTest {

    private TreatmentRecord surgeryCosting200() {
        Owner owner = new Owner("OWN-0001", "Laura", "laura@example.com", null, new BigDecimal("500"));
        Pet pet = new Pet("PET-0001", "Bruno", Species.DOG, null, LocalDate.of(2020, 1, 1), new BigDecimal("20"),
                null, owner);
        Visit visit = new Visit(pet, LocalDate.now(), new BigDecimal("200"));
        StaffMember vet = new StaffMember("Dr. Brown", StaffRole.VETERINARIAN);
        return new SurgeryRecord(visit, "Surgery", vet, new BigDecimal("200"), "Extraction", "General", null);
    }

    @Test
    void percentageRule_paysAShareOfTheCost() {
        PayoutRule rule = new PercentageRule(new BigDecimal("30"));

        assertEquals(new BigDecimal("60.00"), rule.calculate(surgeryCosting200()));
    }

    @Test
    void fixedFeeRule_paysTheSameAmountWhateverTheCost() {
        PayoutRule rule = new FixedFeePerServiceRule(new BigDecimal("15"));

        assertEquals(new BigDecimal("15.00"), rule.calculate(surgeryCosting200()));
    }

    @Test
    void theSameCallGivesDifferentResultsDependingOnTheObject() {
        List<PayoutRule> rules = new ArrayList<>();
        rules.add(new PercentageRule(new BigDecimal("10")));
        rules.add(new FixedFeePerServiceRule(new BigDecimal("25")));
        TreatmentRecord record = surgeryCosting200();

        List<BigDecimal> results = new ArrayList<>();
        for (PayoutRule rule : rules) {
            results.add(rule.calculate(record));
        }

        assertEquals(List.of(new BigDecimal("20.00"), new BigDecimal("25.00")), results);
    }
}
