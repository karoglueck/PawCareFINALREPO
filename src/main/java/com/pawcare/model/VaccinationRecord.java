package com.pawcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Record type for vaccinations: which vaccine, which batch, which dose of the series. */
@Entity
@Table(name = "vaccination_records")
public class VaccinationRecord extends TreatmentRecord {

    @Column(nullable = false)
    private String vaccine;

    @Column(nullable = false)
    private String batchNumber;

    /** 1 for the first dose of a series, 2 for the second, and so on. */
    @Column(nullable = false)
    private int doseNumber;

    /** Required by JPA; not for application code. */
    protected VaccinationRecord() {
    }

    public VaccinationRecord(Visit visit, String service, StaffMember performedBy, BigDecimal cost,
                             String vaccine, String batchNumber, int doseNumber) {
        super(visit, service, performedBy, cost);
        this.vaccine = Require.notBlank(vaccine, "vaccine");
        this.batchNumber = Require.notBlank(batchNumber, "batchNumber");
        this.doseNumber = Require.atLeast(doseNumber, 1, "doseNumber");
    }

    @Override
    public String getRecordType() {
        return "VACCINATION";
    }

    @Override
    public boolean isMedical() {
        return true;
    }

    public String getVaccine() {
        return vaccine;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public int getDoseNumber() {
        return doseNumber;
    }
}
