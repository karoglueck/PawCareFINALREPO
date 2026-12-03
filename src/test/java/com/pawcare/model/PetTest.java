package com.pawcare.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pawcare.exception.InvalidInputException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PetTest {

    private final Owner laura = new Owner("OWN-0001", "Laura García", "laura@example.com", null,
            new BigDecimal("450"));

    private Pet bruno() {
        return new Pet("PET-0001", "Bruno", Species.DOG, "Labrador", LocalDate.of(2020, 3, 14),
                new BigDecimal("28.5"), "985112000111222", laura);
    }

    @Test
    void constructor_linksPetAndOwnerOnBothSides() {
        Pet bruno = bruno();

        assertSame(laura, bruno.getOwner());
        assertTrue(laura.getPets().contains(bruno));
    }

    @Test
    void constructor_allowsOneOwnerWithManyPets() {
        Pet bruno = bruno();
        Pet mia = new Pet("PET-0002", "Mia", Species.CAT, null, LocalDate.of(2022, 6, 1),
                new BigDecimal("4.2"), null, laura);

        assertEquals(2, laura.getPets().size());
        assertTrue(laura.getPets().containsAll(java.util.List.of(bruno, mia)));
    }

    @Test
    void constructor_rejectsBirthDateInTheFuture() {
        assertThrows(InvalidInputException.class,
                () -> new Pet("PET-0001", "Bruno", Species.DOG, null, LocalDate.now().plusDays(1),
                        new BigDecimal("10"), null, laura));
    }

    @Test
    void constructor_rejectsZeroWeight() {
        assertThrows(InvalidInputException.class,
                () -> new Pet("PET-0001", "Bruno", Species.DOG, null, LocalDate.of(2020, 1, 1),
                        BigDecimal.ZERO, null, laura));
    }

    @Test
    void constructor_rejectsMissingOwner() {
        assertThrows(InvalidInputException.class,
                () -> new Pet("PET-0001", "Bruno", Species.DOG, null, LocalDate.of(2020, 1, 1),
                        BigDecimal.ONE, null, null));
    }

    @Test
    void constructor_storesBlankMicrochipAsNull() {
        Pet mia = new Pet("PET-0002", "Mia", Species.CAT, null, LocalDate.of(2022, 6, 1),
                new BigDecimal("4.2"), "  ", laura);

        assertNull(mia.getMicrochipNumber());
    }

    @Test
    void updateWeight_rejectsNegativeWeight() {
        Pet bruno = bruno();

        assertThrows(InvalidInputException.class, () -> bruno.updateWeight(new BigDecimal("-3")));
        assertEquals(new BigDecimal("28.50"), bruno.getWeightKg(), "weight is unchanged after a rejected update");
    }
}
