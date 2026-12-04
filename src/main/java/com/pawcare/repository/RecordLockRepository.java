package com.pawcare.repository;

import com.pawcare.model.RecordLock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecordLockRepository extends JpaRepository<RecordLock, Long> {

    /** The lock on this pet, or null if there is none. */
    RecordLock findByPetId(Long petId);
}
