package com.pawcare.model;

/**
 * Life cycle of one treatment record. Staff pay and invoices only count COMPLETED records
 * (and, for pay, only on an approved visit).
 */
public enum RecordStatus {
    PLANNED, COMPLETED, CANCELLED
}
