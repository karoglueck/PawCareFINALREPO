package com.pawcare.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.pawcare.dto.PetForm;
import com.pawcare.exception.DuplicateEntryException;
import com.pawcare.exception.RecordLockedException;
import com.pawcare.model.AuditEntry;
import com.pawcare.model.Owner;
import com.pawcare.model.Pet;
import com.pawcare.model.Species;
import com.pawcare.model.StaffMember;
import com.pawcare.model.StaffRole;
import com.pawcare.repository.OwnerRepository;
import com.pawcare.repository.StaffMemberRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class PetServiceTest {

    @Autowired
    private PetService petService;
    @Autowired
    private LockService lockService;
    @Autowired
    private AuditService auditService;
    @Autowired
    private OwnerRepository ownerRepository;
    @Autowired
    private StaffMemberRepository staffRepository;

    private Owner laura;
    private Pet bruno;
    private StaffMember drBrown;
    private StaffMember drMeyer;

    @BeforeEach
    void setUp() {
        drBrown = staffRepository.save(new StaffMember("Dr. Brown", StaffRole.VETERINARIAN));
        drMeyer = staffRepository.save(new StaffMember("Dr. Meyer", StaffRole.VETERINARIAN));
        laura = ownerRepository.save(new Owner("OWN-0001", "Laura", "laura@example.com", null,
                new BigDecimal("500")));
        bruno = petService.registerPet(laura.getId(), new PetForm(null, "Bruno", Species.DOG, null,
                LocalDate.of(2020, 1, 1), new BigDecimal("20"), "985112000111222"));
    }

    @Test
    void weightChange_isWrittenToTheAuditLog() {
        petService.updateWeight(bruno.getId(), new BigDecimal("21.5"), drBrown);

        List<AuditEntry> history = auditService.listAll();
        assertEquals(1, history.size());
        assertEquals("20.00", history.get(0).getOldValue());
        assertEquals("21.50", history.get(0).getNewValue());
        assertEquals("Dr. Brown", history.get(0).getChangedBy().getName());
    }

    @Test
    void aLockedRecord_cannotBeChangedByAnotherStaffMember() {
        lockService.lock(bruno.getId(), drBrown);

        assertThrows(RecordLockedException.class,
                () -> petService.updateWeight(bruno.getId(), new BigDecimal("25"), drMeyer));
        assertThrows(RecordLockedException.class, () -> lockService.lock(bruno.getId(), drMeyer));
    }

    @Test
    void theStaffMemberHoldingTheLock_canStillEdit() {
        lockService.lock(bruno.getId(), drBrown);

        Pet updated = petService.updateWeight(bruno.getId(), new BigDecimal("22"), drBrown);

        assertEquals(new BigDecimal("22.00"), updated.getWeightKg());
    }

    @Test
    void aSecondPetWithTheSameMicrochip_isRejected() {
        PetForm copy = new PetForm(null, "Rex", Species.DOG, null, LocalDate.of(2021, 1, 1), new BigDecimal("10"),
                "985112000111222");

        assertThrows(DuplicateEntryException.class, () -> petService.registerPet(laura.getId(), copy));
    }
}
