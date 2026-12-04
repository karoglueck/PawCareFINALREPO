package com.pawcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Record type for check-ups: symptoms, diagnosis and prescription. */
@Entity
@Table(name = "consultation_records")
public class ConsultationRecord extends TreatmentRecord {

    @Column(nullable = false, length = 1000)
    private String symptoms;

    @Column(length = 1000)
    private String diagnosis;

    @Column(length = 1000)
    private String prescription;

    /** Required by JPA; not for application code. */
    protected ConsultationRecord() {
    }

    public ConsultationRecord(Visit visit, String service, StaffMember performedBy, BigDecimal cost,
                              String symptoms, String diagnosis, String prescription) {
        super(visit, service, performedBy, cost);
        this.symptoms = Require.notBlank(symptoms, "symptoms");
        this.diagnosis = Require.optional(diagnosis);
        this.prescription = Require.optional(prescription);
    }

    public void recordDiagnosis(String diagnosis, String prescription) {
        this.diagnosis = Require.notBlank(diagnosis, "diagnosis");
        this.prescription = Require.optional(prescription);
    }

    @Override
    public String getRecordType() {
        return "CONSULTATION";
    }

    @Override
    public boolean isMedical() {
        return true;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getPrescription() {
        return prescription;
    }
}
