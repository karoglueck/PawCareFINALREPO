package com.pawcare.dto;

import java.math.BigDecimal;

/**
 * Data for adding a treatment record to a visit. "type" says which kind of record it is
 * (CONSULTATION, VACCINATION, SURGERY or GROOMING); only the fields of that kind are used.
 */
public record RecordForm(String type, String service, BigDecimal cost, Long staffMemberId,
                         String symptoms, String diagnosis, String prescription,
                         String vaccine, String batchNumber, Integer doseNumber,
                         String procedure, String anaesthesia, String recoveryNotes,
                         String serviceType, String coatCondition, String productsUsed) {
}
