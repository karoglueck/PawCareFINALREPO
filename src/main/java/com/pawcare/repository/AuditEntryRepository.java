package com.pawcare.repository;

import com.pawcare.model.AuditEntry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEntryRepository extends JpaRepository<AuditEntry, Long> {

    List<AuditEntry> findAllByOrderByChangedAtDesc();

    List<AuditEntry> findByPetId(Long petId);
}
