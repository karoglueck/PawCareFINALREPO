package com.pawcare.service;

import com.pawcare.dto.PetForm;
import com.pawcare.exception.DuplicateEntryException;
import com.pawcare.exception.PetNotFoundException;
import com.pawcare.exception.UnauthorizedActionException;
import com.pawcare.model.Owner;
import com.pawcare.model.Pet;
import com.pawcare.model.StaffMember;
import com.pawcare.repository.PetRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PetService {

    private final PetRepository pets;
    private final OwnerService ownerService;
    private final LockService lockService;
    private final AuditService auditService;

    public PetService(PetRepository pets, OwnerService ownerService, LockService lockService,
                      AuditService auditService) {
        this.pets = pets;
        this.ownerService = ownerService;
        this.lockService = lockService;
        this.auditService = auditService;
    }

    public Pet registerPet(Long ownerId, PetForm form) {
        Owner owner = ownerService.getOwner(ownerId);
        String chip = form.microchipNumber();
        if (chip != null && !chip.isBlank() && pets.existsByMicrochipNumber(chip.trim())) {
            throw new DuplicateEntryException("A pet with microchip number " + chip.trim() + " is already registered");
        }
        String code = String.format("PET-%04d", pets.count() + 1);
        Pet pet = new Pet(code, form.name(), form.species(), form.breed(), form.birthDate(), form.weightKg(),
                chip, owner);
        return pets.save(pet);
    }

    public List<Pet> listAll() {
        return pets.findAll();
    }

    public List<Pet> listForOwner(Long ownerId) {
        return pets.findByOwnerId(ownerId);
    }

    public Pet getPet(Long id) {
        if (id == null) {
            throw new PetNotFoundException("no pet chosen");
        }
        Pet pet = pets.findById(id).orElse(null);
        if (pet == null) {
            throw new PetNotFoundException(String.valueOf(id));
        }
        return pet;
    }

    /** Like getPet, but a client may only open their own pets. */
    public Pet getPetOfOwner(Long petId, Long ownerId) {
        Pet pet = getPet(petId);
        if (!pet.getOwner().getId().equals(ownerId)) {
            throw new UnauthorizedActionException("You can only manage your own pets");
        }
        return pet;
    }

    /** Staff change the weight. Not allowed while someone else has the record locked. Every change is audited. */
    public Pet updateWeight(Long petId, BigDecimal newWeightKg, StaffMember staff) {
        Pet pet = getPet(petId);
        lockService.checkCanEdit(pet, staff);
        String oldWeight = pet.getWeightKg().toString();
        pet.updateWeight(newWeightKg);
        auditService.record(pet, "weightKg", oldWeight, pet.getWeightKg().toString(), staff);
        return pet;
    }
}
