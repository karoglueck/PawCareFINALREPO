package com.pawcare.service;

import com.pawcare.exception.PetNotFoundException;
import com.pawcare.exception.RecordLockedException;
import com.pawcare.model.Pet;
import com.pawcare.model.RecordLock;
import com.pawcare.model.StaffMember;
import com.pawcare.repository.PetRepository;
import com.pawcare.repository.RecordLockRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Makes sure only one staff member edits a pet's record at a time. */
@Service
@Transactional
public class LockService {

    public static final int LOCK_MINUTES = 15;

    private final RecordLockRepository locks;
    private final PetRepository pets;

    public LockService(RecordLockRepository locks, PetRepository pets) {
        this.locks = locks;
        this.pets = pets;
    }

    /** The lock that is still running on this pet, or null if the record is free. */
    public RecordLock getActiveLock(Pet pet) {
        RecordLock lock = locks.findByPetId(pet.getId());
        if (lock != null && lock.isActive(LocalDateTime.now())) {
            return lock;
        }
        return null;
    }

    public RecordLock lock(Long petId, StaffMember staff) {
        Pet pet = findPet(petId);
        checkCanEdit(pet, staff);
        RecordLock old = locks.findByPetId(petId);
        if (old != null) {
            locks.delete(old); // an expired lock, or our own lock that we renew
        }
        return locks.save(new RecordLock(pet, staff, LocalDateTime.now(), LOCK_MINUTES));
    }

    public void unlock(Long petId, StaffMember staff) {
        Pet pet = findPet(petId);
        checkCanEdit(pet, staff);
        RecordLock old = locks.findByPetId(petId);
        if (old != null) {
            locks.delete(old);
        }
    }

    /** Throws RecordLockedException if somebody else is editing this pet right now. */
    public void checkCanEdit(Pet pet, StaffMember staff) {
        RecordLock lock = getActiveLock(pet);
        if (lock != null && !lock.getHeldBy().getId().equals(staff.getId())) {
            String until = lock.getExpiresAt().format(DateTimeFormatter.ofPattern("HH:mm"));
            throw new RecordLockedException("The record of " + pet.getName() + " is being edited by "
                    + lock.getHeldBy().getName() + " until " + until + ". Please try again later.");
        }
    }

    private Pet findPet(Long petId) {
        Pet pet = pets.findById(petId).orElse(null);
        if (pet == null) {
            throw new PetNotFoundException(String.valueOf(petId));
        }
        return pet;
    }
}
