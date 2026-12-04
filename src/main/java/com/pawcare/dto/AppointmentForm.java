package com.pawcare.dto;

import java.time.LocalDateTime;

/** Data for booking an appointment. */
public record AppointmentForm(Long petId, Long staffMemberId, LocalDateTime start, Integer durationMinutes,
                              String type, String room) {
}
