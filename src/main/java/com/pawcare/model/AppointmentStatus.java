package com.pawcare.model;

/** Life cycle of an appointment. BOOKED -> DONE (a visit was opened) or BOOKED -> CANCELLED. */
public enum AppointmentStatus {
    BOOKED, DONE, CANCELLED
}
