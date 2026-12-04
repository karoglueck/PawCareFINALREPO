package com.pawcare.dto;

import com.pawcare.model.Pet;
import com.pawcare.model.RecordLock;
import java.math.BigDecimal;
import java.time.LocalDate;

/** lockedBy is the name of the staff member editing the record right now, or null. */
public record PetView(Long id, String code, String name, String species, String breed, LocalDate birthDate,
                      BigDecimal weightKg, String microchipNumber, Long ownerId, String ownerName, String lockedBy) {

    public static PetView from(Pet pet, RecordLock activeLock) {
        String lockedBy = null;
        if (activeLock != null) {
            lockedBy = activeLock.getHeldBy().getName();
        }
        return new PetView(pet.getId(), pet.getCode(), pet.getName(), pet.getSpecies().name(), pet.getBreed(),
                pet.getBirthDate(), pet.getWeightKg(), pet.getMicrochipNumber(), pet.getOwner().getId(),
                pet.getOwner().getName(), lockedBy);
    }
}
