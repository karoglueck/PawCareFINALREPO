package com.pawcare.dto;

import com.pawcare.model.AuditEntry;
import java.time.LocalDateTime;

public record AuditView(LocalDateTime changedAt, String petName, String field, String oldValue, String newValue,
                        String changedBy) {

    public static AuditView from(AuditEntry e) {
        return new AuditView(e.getChangedAt(), e.getPet().getName(), e.getField(), e.getOldValue(), e.getNewValue(),
                e.getChangedBy().getName());
    }
}
