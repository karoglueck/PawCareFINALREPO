package com.pawcare.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pawcare.exception.InvalidInputException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class AppointmentTest {

    private final Owner owner = new Owner("OWN-0001", "Laura", "laura@example.com", null, new BigDecimal("500"));
    private final Pet bruno = new Pet("PET-0001", "Bruno", Species.DOG, null, LocalDate.of(2020, 1, 1),
            new BigDecimal("20"), null, owner);
    private final StaffMember vet = new StaffMember("Dr. Brown", StaffRole.VETERINARIAN);
    private final LocalDateTime ten = LocalDateTime.of(2030, 5, 10, 10, 0);

    private Appointment tenToHalfPastTen() {
        return new Appointment(bruno, vet, ten, 30, "Consultation", "Room 1");
    }

    @Test
    void overlapsWith_detectsATimeInsideTheSlot() {
        assertTrue(tenToHalfPastTen().overlapsWith(ten.plusMinutes(15), ten.plusMinutes(45)));
    }

    @Test
    void overlapsWith_allowsBackToBackAppointments() {
        assertFalse(tenToHalfPastTen().overlapsWith(ten.plusMinutes(30), ten.plusMinutes(60)));
    }

    @Test
    void markDone_linksTheVisit() {
        Appointment appointment = tenToHalfPastTen();
        Visit visit = new Visit(bruno, LocalDate.now(), new BigDecimal("50"));

        appointment.markDone(visit);

        assertEquals(AppointmentStatus.DONE, appointment.getStatus());
        assertEquals(visit, appointment.getVisit());
    }

    @Test
    void cancellingTwice_isRejected() {
        Appointment appointment = tenToHalfPastTen();
        appointment.cancel();

        assertThrows(InvalidInputException.class, appointment::cancel);
    }

    @Test
    void durationBelowTenMinutes_isRejected() {
        assertThrows(InvalidInputException.class,
                () -> new Appointment(bruno, vet, ten, 5, "Consultation", "Room 1"));
    }

    @Test
    void vaccinationSchedule_recordDoseMovesTheNextDueDate() {
        VaccinationSchedule schedule = new VaccinationSchedule(bruno, "Rabies", 365, LocalDate.of(2026, 1, 1));

        schedule.recordDose(LocalDate.of(2026, 1, 3));

        assertEquals(1, schedule.getDosesGiven());
        assertEquals(LocalDate.of(2027, 1, 3), schedule.getNextDueDate());
    }
}
