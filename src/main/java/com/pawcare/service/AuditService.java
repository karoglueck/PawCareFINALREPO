package com.pawcare.service;

import com.pawcare.model.AuditEntry;
import com.pawcare.model.Pet;
import com.pawcare.model.StaffMember;
import com.pawcare.repository.AuditEntryRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Keeps the history of every change made to a pet's record. */
@Service
@Transactional
public class AuditService {

    private final AuditEntryRepository entries;

    public AuditService(AuditEntryRepository entries) {
        this.entries = entries;
    }

    public AuditEntry record(Pet pet, String field, String oldValue, String newValue, StaffMember changedBy) {
        return entries.save(new AuditEntry(pet, field, oldValue, newValue, changedBy, LocalDateTime.now()));
    }

    public List<AuditEntry> listAll() {
        return entries.findAllByOrderByChangedAtDesc();
    }
}
