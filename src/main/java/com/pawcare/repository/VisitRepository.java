package com.pawcare.repository;

import com.pawcare.model.Visit;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    List<Visit> findByPetId(Long petId);

    List<Visit> findAllByOrderByVisitDateDesc();

    List<Visit> findByPetOwnerIdOrderByVisitDateDesc(Long ownerId);
}
