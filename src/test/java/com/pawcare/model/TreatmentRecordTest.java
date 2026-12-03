package com.pawcare.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pawcare.exception.InvalidInputException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class TreatmentRecordTest {

    private final Owner laura = new Owner("OWN-0001", "Laura García", "laura@example.com", null,
            new BigDecimal("450"));
    private final Pet bruno = new Pet("PET-0001", "Bruno", Species.DOG, "Labrador", LocalDate.of(2020, 3, 14),
            new BigDecimal("28.5"), null, laura);
    private final Visit visit = new Visit(bruno, LocalDate.of(2026, 11, 20), new BigDecimal("120"));
    private final StaffMember vet = new StaffMember("Dr. Brown", StaffRole.VETERINARIAN);
    private final StaffMember groomer = new StaffMember("Sam", StaffRole.GROOMER);

    private ConsultationRecord consultation() {
        return new ConsultationRecord(visit, "Check-up", vet, new BigDecimal("40"), "Limping", null, null);
    }

    @Test
    void isMedical_isDecidedByEachRecordTypeThroughPolymorphism() {
        List<TreatmentRecord> records = List.of(
                consultation(),
                new VaccinationRecord(visit, "Rabies booster", vet, new BigDecimal("45"), "Rabies", "B-123", 2),
                new SurgeryRecord(visit, "Dental surgery", vet, new BigDecimal("250"), "Extraction", "Local", null),
                new GroomingRecord(visit, "Grooming", groomer, new BigDecimal("35"), "Full groom", "Matted", null));

        List<Boolean> medicalFlags = records.stream().map(TreatmentRecord::isMedical).toList();

        assertEquals(List.of(true, true, true, false), medicalFlags);
    }

    @Test
    void getRecordType_returnsTheLabelOfTheSubclass() {
        TreatmentRecord grooming = new GroomingRecord(visit, "Grooming", groomer, new BigDecimal("35"),
                "Full groom", "Matted", "Oat shampoo");

        assertEquals("GROOMING", grooming.getRecordType());
    }

    @Test
    void constructor_addsTheRecordToItsVisit() {
        TreatmentRecord record = consultation();

        assertEquals(List.of(record), visit.getRecords());
    }

    @Test
    void constructor_storesCostWithTwoDecimalsAndStartsPlanned() {
        TreatmentRecord record = consultation();

        assertEquals(new BigDecimal("40.00"), record.getCost());
        assertEquals(RecordStatus.PLANNED, record.getStatus());
    }

    @Test
    void constructor_rejectsNegativeCost() {
        assertThrows(InvalidInputException.class,
                () -> new ConsultationRecord(visit, "Check-up", vet, new BigDecimal("-5"), "Limping", null, null));
    }

    @Test
    void complete_marksRecordCompleted() {
        TreatmentRecord record = consultation();

        record.complete();

        assertEquals(RecordStatus.COMPLETED, record.getStatus());
    }

    @Test
    void complete_rejectsCancelledRecord() {
        TreatmentRecord record = consultation();
        record.cancel();

        assertThrows(InvalidInputException.class, record::complete);
        assertEquals(RecordStatus.CANCELLED, record.getStatus());
    }

    @Test
    void cancel_rejectsCompletedRecord() {
        TreatmentRecord record = consultation();
        record.complete();

        assertThrows(InvalidInputException.class, record::cancel);
    }

    @Test
    void vaccinationRecord_rejectsDoseNumberBelowOne() {
        assertThrows(InvalidInputException.class,
                () -> new VaccinationRecord(visit, "Rabies", vet, new BigDecimal("45"), "Rabies", "B-123", 0));
    }

    @Test
    void consultationRecord_diagnosisCanBeAddedAfterTheCheckUp() {
        ConsultationRecord record = consultation();
        assertNull(record.getDiagnosis());

        record.recordDiagnosis("Sprained paw", "Rest and anti-inflammatory");

        assertTrue(record.getDiagnosis().contains("Sprained"));
    }

    @Test
    void visit_recordFinalCostKeepsEstimateAndFinalCostSeparate() {
        visit.recordFinalCost(new BigDecimal("134.50"));

        assertEquals(new BigDecimal("120.00"), visit.getEstimatedCost());
        assertEquals(new BigDecimal("134.50"), visit.getFinalCost());
        assertEquals(VisitStatus.OPEN, visit.getStatus());
    }
}
