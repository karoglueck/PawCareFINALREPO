package com.pawcare.dto;

import com.pawcare.model.Appointment;
import java.time.LocalDateTime;

public record AppointmentView(Long id, LocalDateTime start, int durationMinutes, String type, String room,
                              String status, Long petId, String petName, String ownerName, String staffName,
                              Long visitId) {

    public static AppointmentView from(Appointment a) {
        Long visitId = null;
        if (a.getVisit() != null) {
            visitId = a.getVisit().getId();
        }
        return new AppointmentView(a.getId(), a.getStart(), a.getDurationMinutes(), a.getType(), a.getRoom(),
                a.getStatus().name(), a.getPet().getId(), a.getPet().getName(), a.getPet().getOwner().getName(),
                a.getStaffMember().getName(), visitId);
    }
}
