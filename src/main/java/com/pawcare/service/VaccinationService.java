package com.pawcare.service;

import com.pawcare.dto.ScheduleForm;
import com.pawcare.exception.InvalidInputException;
import com.pawcare.exception.NotFoundException;
import com.pawcare.model.Pet;
import com.pawcare.model.StaffMember;
import com.pawcare.model.VaccinationSchedule;
import com.pawcare.repository.VaccinationScheduleRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Vaccination schedules and reminders. */
@Service
@Transactional
public class VaccinationService {

    /** Owners are reminded when a dose is due in the next 7 days (or overdue). */
    public static final int REMIND_DAYS_BEFORE = 7;

    private final VaccinationScheduleRepository schedules;
    private final PetService petService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public VaccinationService(VaccinationScheduleRepository schedules, PetService petService,
                              AuditService auditService, NotificationService notificationService) {
        this.schedules = schedules;
        this.petService = petService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    public VaccinationSchedule createSchedule(ScheduleForm form) {
        Pet pet = petService.getPet(form.petId());
        if (form.daysBetweenDoses() == null) {
            throw new InvalidInputException("Please enter the number of days between doses");
        }
        LocalDate firstDue = form.firstDueDate();
        if (firstDue == null) {
            firstDue = LocalDate.now();
        }
        return schedules.save(new VaccinationSchedule(pet, form.vaccineType(), form.daysBetweenDoses(), firstDue));
    }

    /** A dose was given today. The change is written to the audit log. */
    public VaccinationSchedule recordDose(Long scheduleId, StaffMember staff) {
        VaccinationSchedule schedule = getSchedule(scheduleId);
        String before = "doses given: " + schedule.getDosesGiven();
        schedule.recordDose(LocalDate.now());
        String after = "doses given: " + schedule.getDosesGiven() + ", next due " + schedule.getNextDueDate();
        auditService.record(schedule.getPet(), "vaccination " + schedule.getVaccineType(), before, after, staff);
        return schedule;
    }

    /** Sends a reminder for every dose that is due soon. Returns how many reminders were sent. */
    public int sendReminders() {
        int sent = 0;
        LocalDate today = LocalDate.now();
        for (VaccinationSchedule schedule : schedules.findAll()) {
            if (schedule.isDueWithin(REMIND_DAYS_BEFORE, today)) {
                Pet pet = schedule.getPet();
                notificationService.notify(pet.getOwner().getEmail(), "Reminder: " + pet.getName() + " is due for the "
                        + schedule.getVaccineType() + " vaccine on " + schedule.getNextDueDate() + ".");
                sent++;
            }
        }
        return sent;
    }

    public VaccinationSchedule getSchedule(Long id) {
        VaccinationSchedule schedule = schedules.findById(id).orElse(null);
        if (schedule == null) {
            throw new NotFoundException("Vaccination schedule", id);
        }
        return schedule;
    }

    public List<VaccinationSchedule> listAll() {
        return schedules.findAllByOrderByNextDueDateAsc();
    }

    public List<VaccinationSchedule> listForOwner(Long ownerId) {
        return schedules.findByPetOwnerIdOrderByNextDueDateAsc(ownerId);
    }
}
