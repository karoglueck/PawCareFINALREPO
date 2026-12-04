package com.pawcare.repository;

import com.pawcare.model.Pet;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PetRepository extends JpaRepository<Pet, Long> {

    Optional<Pet> findByCode(String code);

    Optional<Pet> findByMicrochipNumber(String microchipNumber);

    List<Pet> findByOwnerId(Long ownerId);

    boolean existsByMicrochipNumber(String microchipNumber);
}
