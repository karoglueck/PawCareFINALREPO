package com.pawcare.repository;

import com.pawcare.model.VaccinationSchedule;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VaccinationScheduleRepository extends JpaRepository<VaccinationSchedule, Long> {

    List<VaccinationSchedule> findAllByOrderByNextDueDateAsc();

    List<VaccinationSchedule> findByPetOwnerIdOrderByNextDueDateAsc(Long ownerId);
}
