package com.pawcare.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.pawcare.dto.AppointmentForm;
import com.pawcare.dto.PetForm;
import com.pawcare.exception.BookingConflictException;
import com.pawcare.exception.InvalidInputException;
import com.pawcare.exception.UnauthorizedActionException;
import com.pawcare.model.Appointment;
import com.pawcare.model.AppointmentStatus;
import com.pawcare.model.Owner;
import com.pawcare.model.Pet;
import com.pawcare.model.Species;
import com.pawcare.model.StaffMember;
import com.pawcare.model.StaffRole;
import com.pawcare.repository.OwnerRepository;
import com.pawcare.repository.StaffMemberRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class AppointmentServiceTest {

    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private OwnerRepository ownerRepository;
    @Autowired
    private PetService petService;
    @Autowired
    private StaffMemberRepository staffRepository;

    private Owner laura;
    private Pet bruno;
    private StaffMember vet;
    private StaffMember groomer;
    private final LocalDateTime tomorrowAtTen = LocalDate.now().plusDays(1).atTime(10, 0);

    @BeforeEach
    void setUp() {
        vet = staffRepository.save(new StaffMember("Dr. Brown", StaffRole.VETERINARIAN));
        groomer = staffRepository.save(new StaffMember("Sam", StaffRole.GROOMER));
        laura = ownerRepository.save(new Owner("OWN-0001", "Laura", "laura@example.com", null,
                new BigDecimal("500")));
        bruno = petService.registerPet(laura.getId(), new PetForm(null, "Bruno", Species.DOG, null,
                LocalDate.of(2020, 1, 1), new BigDecimal("20"), null));
    }

    private AppointmentForm consultation(LocalDateTime start) {
        return new AppointmentForm(bruno.getId(), vet.getId(), start, 30, "Consultation", "Consultation Room 1");
    }

    @Test
    void book_savesABookedAppointment() {
        Appointment appointment = appointmentService.book(consultation(tomorrowAtTen), laura.getId());

        assertEquals(AppointmentStatus.BOOKED, appointment.getStatus());
        assertEquals(1, appointmentService.listForOwner(laura.getId()).size());
    }

    /** The same vet cannot have two appointments at the same time. */
    @Test
    void bookingTheSameVetTwiceAtTheSameTime_isRejected() {
        appointmentService.book(consultation(tomorrowAtTen), laura.getId());

        assertThrows(BookingConflictException.class,
                () -> appointmentService.book(consultation(tomorrowAtTen.plusMinutes(15)), laura.getId()));
    }

    @Test
    void bookingInThePast_isRejected() {
        assertThrows(InvalidInputException.class,
                () -> appointmentService.book(consultation(LocalDateTime.now().minusDays(1)), laura.getId()));
    }

    @Test
    void aConsultationCannotBeBookedWithAGroomer() {
        AppointmentForm withGroomer = new AppointmentForm(bruno.getId(), groomer.getId(), tomorrowAtTen, 30,
                "Consultation", null);

        assertThrows(InvalidInputException.class, () -> appointmentService.book(withGroomer, laura.getId()));
    }

    @Test
    void aClientCannotBookForSomebodyElsesPet() {
        Owner marco = ownerRepository.save(new Owner("OWN-0002", "Marco", "marco@example.com", null,
                new BigDecimal("500")));

        assertThrows(UnauthorizedActionException.class,
                () -> appointmentService.book(consultation(tomorrowAtTen), marco.getId()));
    }
}
