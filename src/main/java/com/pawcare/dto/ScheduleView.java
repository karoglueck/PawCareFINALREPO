package com.pawcare.dto;

import com.pawcare.model.VaccinationSchedule;
import java.time.LocalDate;

public record ScheduleView(Long id, String petName, String ownerName, String vaccineType, int daysBetweenDoses,
                           int dosesGiven, LocalDate nextDueDate, boolean dueSoon) {

    public static ScheduleView from(VaccinationSchedule s) {
        return new ScheduleView(s.getId(), s.getPet().getName(), s.getPet().getOwner().getName(), s.getVaccineType(),
                s.getDaysBetweenDoses(), s.getDosesGiven(), s.getNextDueDate(), s.isDueWithin(7, LocalDate.now()));
    }
}
