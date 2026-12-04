package com.pawcare.model;

import com.pawcare.exception.InvalidInputException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * A booked time slot: one pet, one staff member, one room.
 * Diagram: Pet "books" * Appointment, Appointment "with" 1 StaffMember, Appointment "leads to" 0..1 Visit.
 */
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime start;

    @Column(nullable = false)
    private int durationMinutes;

    /** For example "Consultation", "Vaccination", "Surgery" or "Grooming". */
    @Column(name = "appointment_type", nullable = false)
    private String type;

    @Column(nullable = false)
    private String room;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status = AppointmentStatus.BOOKED;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pet_id")
    private Pet pet;

    @ManyToOne(optional = false)
    @JoinColumn(name = "staff_member_id")
    private StaffMember staffMember;

    /** Empty (null) until the pet actually arrives and a visit is opened. */
    @OneToOne
    @JoinColumn(name = "visit_id")
    private Visit visit;

    /** Required by JPA; not for application code. */
    protected Appointment() {
    }

    public Appointment(Pet pet, StaffMember staffMember, LocalDateTime start, int durationMinutes,
                       String type, String room) {
        this.pet = Require.notNull(pet, "pet");
        this.staffMember = Require.notNull(staffMember, "staffMember");
        this.start = Require.notNull(start, "start");
        this.durationMinutes = Require.atLeast(durationMinutes, 10, "durationMinutes");
        this.type = Require.notBlank(type, "type");
        this.room = Require.notBlank(room, "room");
    }

    /** The moment the appointment ends. */
    public LocalDateTime getEnd() {
        return start.plusMinutes(durationMinutes);
    }

    /** True if this appointment and the time slot [otherStart, otherEnd) overlap. */
    public boolean overlapsWith(LocalDateTime otherStart, LocalDateTime otherEnd) {
        return start.isBefore(otherEnd) && otherStart.isBefore(getEnd());
    }

    public void cancel() {
        if (status != AppointmentStatus.BOOKED) {
            throw new InvalidInputException("Only a booked appointment can be cancelled");
        }
        status = AppointmentStatus.CANCELLED;
    }

    /** The pet arrived: link the visit that was opened and close the appointment. */
    public void markDone(Visit openedVisit) {
        if (status != AppointmentStatus.BOOKED) {
            throw new InvalidInputException("Only a booked appointment can be started");
        }
        this.visit = Require.notNull(openedVisit, "visit");
        status = AppointmentStatus.DONE;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public String getType() {
        return type;
    }

    public String getRoom() {
        return room;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public Pet getPet() {
        return pet;
    }

    public StaffMember getStaffMember() {
        return staffMember;
    }

    public Visit getVisit() {
        return visit;
    }
}
