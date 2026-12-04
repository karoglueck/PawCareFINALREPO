package com.pawcare.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pawcare.exception.InvalidInputException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Plain unit tests: no database, no Spring. */
class InvoiceTest {

    private Invoice invoice;

    @BeforeEach
    void createInvoiceWithTwoLines() {
        Owner laura = new Owner("OWN-0001", "Laura", "laura@example.com", null, new BigDecimal("500"));
        Pet bruno = new Pet("PET-0001", "Bruno", Species.DOG, null, LocalDate.of(2020, 1, 1), new BigDecimal("20"),
                null, laura);
        Visit visit = new Visit(bruno, LocalDate.now(), new BigDecimal("100"));
        StaffMember vet = new StaffMember("Dr. Brown", StaffRole.VETERINARIAN);
        TreatmentRecord checkUp = new ConsultationRecord(visit, "Check-up", vet, new BigDecimal("40"), "Cough", null, null);
        TreatmentRecord vaccine = new VaccinationRecord(visit, "Rabies", vet, new BigDecimal("35.50"), "Rabies", "B-1", 1);

        invoice = new Invoice(laura, visit, LocalDate.now());
        invoice.addLine("Check-up", checkUp.getCost(), checkUp);
        invoice.addLine("Rabies", vaccine.getCost(), vaccine);
    }

    @Test
    void total_isTheSumOfAllLines() {
        assertEquals(new BigDecimal("75.50"), invoice.getTotal());
        assertEquals(2, invoice.getLines().size());
    }

    @Test
    void partialPayment_leavesAnOpenBalance() {
        invoice.addPayment(new BigDecimal("50"), "CASH", LocalDate.now());

        assertEquals(new BigDecimal("25.50"), invoice.getBalance());
        assertFalse(invoice.isPaid());
    }

    @Test
    void fullPayment_marksTheInvoiceAsPaid() {
        invoice.addPayment(new BigDecimal("75.50"), "CARD", LocalDate.now());

        assertTrue(invoice.isPaid());
    }

    @Test
    void payingMoreThanTheBalance_isRejected() {
        InvalidInputException error = assertThrows(InvalidInputException.class,
                () -> invoice.addPayment(new BigDecimal("100"), "CARD", LocalDate.now()));

        assertTrue(error.getMessage().contains("more than the open balance"));
        assertEquals(0, invoice.getPayments().size(), "the rejected payment was not stored");
    }

    @Test
    void negativePayment_isRejected() {
        assertThrows(InvalidInputException.class,
                () -> invoice.addPayment(new BigDecimal("-5"), "CARD", LocalDate.now()));
    }
}
