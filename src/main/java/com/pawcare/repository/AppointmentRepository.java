package com.pawcare.repository;

import com.pawcare.model.Appointment;
import com.pawcare.model.AppointmentStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring writes the code of these methods for us, based on their names. */
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findAllByOrderByStartAsc();

    List<Appointment> findByPetOwnerIdOrderByStartAsc(Long ownerId);

    List<Appointment> findByStaffMemberIdAndStatus(Long staffMemberId, AppointmentStatus status);

    List<Appointment> findByRoomAndStatus(String room, AppointmentStatus status);
}
