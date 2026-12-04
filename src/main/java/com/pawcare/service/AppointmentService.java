package com.pawcare.service;

import com.pawcare.dto.AppointmentForm;
import com.pawcare.exception.BookingConflictException;
import com.pawcare.exception.InvalidInputException;
import com.pawcare.exception.NotFoundException;
import com.pawcare.exception.UnauthorizedActionException;
import com.pawcare.model.Appointment;
import com.pawcare.model.AppointmentStatus;
import com.pawcare.model.Pet;
import com.pawcare.model.StaffMember;
import com.pawcare.model.StaffRole;
import com.pawcare.model.Visit;
import com.pawcare.repository.AppointmentRepository;
import com.pawcare.repository.VisitRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Booking, cancelling and starting appointments. */
@Service
@Transactional
public class AppointmentService {

    private static final DateTimeFormatter NICE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy 'at' HH:mm");

    private final AppointmentRepository appointments;
    private final VisitRepository visits;
    private final PetService petService;
    private final StaffService staffService;
    private final NotificationService notificationService;

    public AppointmentService(AppointmentRepository appointments, VisitRepository visits, PetService petService,
                              StaffService staffService, NotificationService notificationService) {
        this.appointments = appointments;
        this.visits = visits;
        this.petService = petService;
        this.staffService = staffService;
        this.notificationService = notificationService;
    }

    /**
     * Books an appointment. ownerId is the logged-in client (they may only book for their own pets),
     * or null when clinic staff book for someone.
     */
    public Appointment book(AppointmentForm form, Long ownerId) {
        Pet pet;
        if (ownerId == null) {
            pet = petService.getPet(form.petId());
        } else {
            pet = petService.getPetOfOwner(form.petId(), ownerId);
        }
        StaffMember staff = staffService.getStaff(form.staffMemberId());

        // 1. date and time
        LocalDateTime start = form.start();
        if (start == null) {
            throw new InvalidInputException("Please choose a date and time");
        }
        if (start.isBefore(LocalDateTime.now())) {
            throw new InvalidInputException("An appointment cannot be in the past");
        }
        int duration = 30;
        if (form.durationMinutes() != null) {
            duration = form.durationMinutes();
        }
        LocalDateTime end = start.plusMinutes(duration);

        // 2. the right person for the job
        String type = form.type();
        if (type == null || type.isBlank()) {
            throw new InvalidInputException("Please choose the type of appointment");
        }
        boolean grooming = type.equalsIgnoreCase("Grooming");
        if (grooming && staff.getRole() != StaffRole.GROOMER) {
            throw new InvalidInputException("Grooming must be booked with a groomer");
        }
        if (!grooming && staff.getRole() != StaffRole.VETERINARIAN) {
            throw new InvalidInputException(type + " must be booked with a veterinarian");
        }

        // 3. no double booking of the staff member
        List<Appointment> staffBookings = appointments.findByStaffMemberIdAndStatus(staff.getId(),
                AppointmentStatus.BOOKED);
        for (Appointment other : staffBookings) {
            if (other.overlapsWith(start, end)) {
                throw new BookingConflictException(staff.getName() + " already has an appointment on "
                        + other.getStart().format(NICE_TIME) + ". Please choose another time.");
            }
        }

        // 4. no double booking of the room
        String room = form.room();
        if (room == null || room.isBlank()) {
            room = defaultRoom(type);
        }
        for (Appointment other : appointments.findByRoomAndStatus(room, AppointmentStatus.BOOKED)) {
            if (other.overlapsWith(start, end)) {
                throw new BookingConflictException(room + " is already taken on "
                        + other.getStart().format(NICE_TIME) + ". Please choose another time or room.");
            }
        }

        Appointment appointment = appointments.save(new Appointment(pet, staff, start, duration, type, room));
        notificationService.notify(pet.getOwner().getEmail(), "Appointment confirmed: " + type + " for "
                + pet.getName() + " with " + staff.getName() + " on " + start.format(NICE_TIME) + " in " + room);
        return appointment;
    }

    private String defaultRoom(String type) {
        if (type.equalsIgnoreCase("Grooming")) {
            return "Grooming Room";
        }
        if (type.equalsIgnoreCase("Surgery")) {
            return "Operating Room";
        }
        return "Consultation Room 1";
    }

    public List<Appointment> listAll() {
        return appointments.findAllByOrderByStartAsc();
    }

    public List<Appointment> listForOwner(Long ownerId) {
        return appointments.findByPetOwnerIdOrderByStartAsc(ownerId);
    }

    public Appointment getAppointment(Long id) {
        Appointment appointment = appointments.findById(id).orElse(null);
        if (appointment == null) {
            throw new NotFoundException("Appointment", id);
        }
        return appointment;
    }

    /** ownerId = the logged-in client, or null for staff. */
    public Appointment cancel(Long appointmentId, Long ownerId) {
        Appointment appointment = getAppointment(appointmentId);
        if (ownerId != null && !appointment.getPet().getOwner().getId().equals(ownerId)) {
            throw new UnauthorizedActionException("You can only cancel your own appointments");
        }
        appointment.cancel();
        notificationService.notify(appointment.getPet().getOwner().getEmail(), "Your appointment for "
                + appointment.getPet().getName() + " on " + appointment.getStart().format(NICE_TIME) + " was cancelled.");
        return appointment;
    }

    /** The pet has arrived: open a visit with an estimated cost and link it to the appointment. */
    public Visit startVisit(Long appointmentId, BigDecimal estimatedCost) {
        Appointment appointment = getAppointment(appointmentId);
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new InvalidInputException("Only a booked appointment can be started");
        }
        if (estimatedCost == null) {
            throw new InvalidInputException("Please enter the estimated cost");
        }
        Visit visit = visits.save(new Visit(appointment.getPet(), LocalDate.now(), estimatedCost));
        appointment.markDone(visit);
        return visit;
    }
}
