package com.pawcare.dto;

import java.time.LocalDate;

/** Data for starting a vaccination schedule for a pet. */
public record ScheduleForm(Long petId, String vaccineType, Integer daysBetweenDoses, LocalDate firstDueDate) {
}
