package com.pawcare.model;

/**
 * Approval state of a visit's cost. A visit whose final cost is more than 10% above the estimate
 * becomes PENDING_APPROVAL and cannot be invoiced until the owner agrees (rule owned by the
 * finance area).
 */
public enum VisitStatus {
    OPEN, PENDING_APPROVAL, APPROVED
}
