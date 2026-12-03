package com.pawcare.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pawcare.repository.OwnerRepository;
import com.pawcare.repository.PetRepository;
import com.pawcare.repository.StaffMemberRepository;
import com.pawcare.repository.TreatmentRecordRepository;
import com.pawcare.repository.VisitRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

/** Checks that the entities and their mappings really work against the H2 database. */
@DataJpaTest
class CoreDataPersistenceTest {

    @Autowired
    private OwnerRepository owners;
    @Autowired
    private PetRepository pets;
    @Autowired
    private VisitRepository visits;
    @Autowired
    private TreatmentRecordRepository records;
    @Autowired
    private StaffMemberRepository staff;
    @Autowired
    private TestEntityManager entityManager;

    private Owner laura;
    private Visit visit;

    @BeforeEach
    void saveDemoData() {
        StaffMember vet = staff.save(new StaffMember("Dr. Brown", StaffRole.VETERINARIAN));
        StaffMember groomer = staff.save(new StaffMember("Sam", StaffRole.GROOMER));

        laura = new Owner("OWN-0001", "Laura García", "laura@example.com", null, new BigDecimal("450"));
        Pet bruno = new Pet("PET-0001", "Bruno", Species.DOG, "Labrador", LocalDate.of(2020, 3, 14),
                new BigDecimal("28.5"), "985112000111222", laura);
        visit = new Visit(bruno, LocalDate.of(2026, 11, 20), new BigDecimal("120"));
        new ConsultationRecord(visit, "Check-up", vet, new BigDecimal("40"), "Limping", null, null);
        new VaccinationRecord(visit, "Rabies booster", vet, new BigDecimal("45"), "Rabies", "B-123", 2);
        new SurgeryRecord(visit, "Dental surgery", vet, new BigDecimal("250"), "Extraction", "Local", null);
        new GroomingRecord(visit, "Grooming", groomer, new BigDecimal("35"), "Full groom", "Matted", null);

        owners.saveAndFlush(laura); // cascades to pets, visits and records
        entityManager.clear();      // force every later query to read from the database
    }

    @Test
    void savedRecords_comeBackAsTheirOwnSubclass() {
        Long visitId = visits.findByPetId(pets.findByCode("PET-0001").orElseThrow().getId()).get(0).getId();

        List<TreatmentRecord> loaded = records.findByVisitId(visitId);

        assertEquals(4, loaded.size());
        assertTrue(loaded.stream().anyMatch(r -> r instanceof ConsultationRecord));
        assertTrue(loaded.stream().anyMatch(r -> r instanceof VaccinationRecord));
        assertTrue(loaded.stream().anyMatch(r -> r instanceof SurgeryRecord));
        assertTrue(loaded.stream().anyMatch(r -> r instanceof GroomingRecord));
    }

    @Test
    void subclassFields_surviveTheRoundTrip() {
        Long visitId = visits.findAll().get(0).getId();

        VaccinationRecord vaccination = records.findByVisitId(visitId).stream()
                .filter(VaccinationRecord.class::isInstance)
                .map(r -> assertInstanceOf(VaccinationRecord.class, r))
                .findFirst().orElseThrow();

        assertEquals("B-123", vaccination.getBatchNumber());
        assertEquals(2, vaccination.getDoseNumber());
    }

    @Test
    void petCanBeFoundByMicrochipNumber() {
        Pet found = pets.findByMicrochipNumber("985112000111222").orElseThrow();

        assertEquals("Bruno", found.getName());
    }

    @Test
    void ownerCanBeSearchedByPartOfTheNameIgnoringCase() {
        List<Owner> found = owners.findByNameContainingIgnoreCase("garcía");

        assertEquals(1, found.size());
        assertEquals("OWN-0001", found.get(0).getCode());
    }

    @Test
    void secondPetWithTheSameMicrochipIsRejectedByTheDatabase() {
        Owner other = owners.findByCode("OWN-0001").orElseThrow();
        Pet duplicate = new Pet("PET-0099", "Rex", Species.DOG, null, LocalDate.of(2021, 1, 1),
                new BigDecimal("12"), "985112000111222", other);

        assertThrows(DataIntegrityViolationException.class, () -> pets.saveAndFlush(duplicate));
    }
}
