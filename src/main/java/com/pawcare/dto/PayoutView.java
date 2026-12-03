package com.pawcare.dto;

import java.math.BigDecimal;

/** What one staff member earned from their completed records. */
public record PayoutView(Long staffMemberId, String staffName, String role, String rule, int completedRecords,
                         BigDecimal amount) {
}
