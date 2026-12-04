package com.pawcare.service;

import com.pawcare.dto.ProfileForm;
import com.pawcare.exception.DuplicateEntryException;
import com.pawcare.exception.OwnerNotFoundException;
import com.pawcare.model.Owner;
import com.pawcare.repository.OwnerRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OwnerService {

    private final OwnerRepository owners;

    public OwnerService(OwnerRepository owners) {
        this.owners = owners;
    }

    public List<Owner> listAll() {
        return owners.findAll();
    }

    public Owner getOwner(Long id) {
        Owner owner = owners.findById(id).orElse(null);
        if (owner == null) {
            throw new OwnerNotFoundException(String.valueOf(id));
        }
        return owner;
    }

    /** The client changes their contact details and budget limit. */
    public Owner updateProfile(Long ownerId, ProfileForm form) {
        Owner owner = getOwner(ownerId);
        boolean emailChanged = form.email() != null && !form.email().trim().equalsIgnoreCase(owner.getEmail());
        if (emailChanged && owners.existsByEmailIgnoreCase(form.email().trim())) {
            throw new DuplicateEntryException("Another account already uses the email " + form.email().trim());
        }
        owner.updateContact(form.name(), form.email(), form.phone());
        if (form.budgetLimit() != null) {
            owner.changeBudgetLimit(form.budgetLimit());
        }
        return owners.save(owner);
    }
}
