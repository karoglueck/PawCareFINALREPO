package com.pawcare.repository;

import com.pawcare.model.Owner;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OwnerRepository extends JpaRepository<Owner, Long> {

    Optional<Owner> findByCode(String code);

    /** Search by part of the owner's name, ignoring upper/lower case. */
    List<Owner> findByNameContainingIgnoreCase(String namePart);

    boolean existsByEmailIgnoreCase(String email);
}
