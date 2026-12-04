package com.pawcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Record type for surgeries: the procedure, the anaesthesia used and recovery notes. */
@Entity
@Table(name = "surgery_records")
public class SurgeryRecord extends TreatmentRecord {

    @Column(name = "procedure_name", nullable = false)
    private String procedure;

    @Column(nullable = false)
    private String anaesthesia;

    @Column(length = 1000)
    private String recoveryNotes;

    /** Required by JPA; not for application code. */
    protected SurgeryRecord() {
    }

    public SurgeryRecord(Visit visit, String service, StaffMember performedBy, BigDecimal cost,
                         String procedure, String anaesthesia, String recoveryNotes) {
        super(visit, service, performedBy, cost);
        this.procedure = Require.notBlank(procedure, "procedure");
        this.anaesthesia = Require.notBlank(anaesthesia, "anaesthesia");
        this.recoveryNotes = Require.optional(recoveryNotes);
    }

    public void addRecoveryNotes(String notes) {
        this.recoveryNotes = Require.notBlank(notes, "recoveryNotes");
    }

    @Override
    public String getRecordType() {
        return "SURGERY";
    }

    @Override
    public boolean isMedical() {
        return true;
    }

    public String getProcedure() {
        return procedure;
    }

    public String getAnaesthesia() {
        return anaesthesia;
    }

    public String getRecoveryNotes() {
        return recoveryNotes;
    }
}
