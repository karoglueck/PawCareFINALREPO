package com.pawcare.dto;

import java.math.BigDecimal;

/** The numbers on the admin overview page. */
public record DashboardView(long owners, long pets, long bookedAppointments, long openVisits,
                            long visitsWaitingForApproval, BigDecimal openBalance) {
}
