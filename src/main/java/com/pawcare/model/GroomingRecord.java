package com.pawcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Record type for grooming: service type, coat condition and products used. Not a medical record. */
@Entity
@Table(name = "grooming_records")
public class GroomingRecord extends TreatmentRecord {

    @Column(nullable = false)
    private String serviceType;

    @Column(nullable = false)
    private String coatCondition;

    @Column(length = 500)
    private String productsUsed;

    /** Required by JPA; not for application code. */
    protected GroomingRecord() {
    }

    public GroomingRecord(Visit visit, String service, StaffMember performedBy, BigDecimal cost,
                          String serviceType, String coatCondition, String productsUsed) {
        super(visit, service, performedBy, cost);
        this.serviceType = Require.notBlank(serviceType, "serviceType");
        this.coatCondition = Require.notBlank(coatCondition, "coatCondition");
        this.productsUsed = Require.optional(productsUsed);
    }

    @Override
    public String getRecordType() {
        return "GROOMING";
    }

    @Override
    public boolean isMedical() {
        return false;
    }

    public String getServiceType() {
        return serviceType;
    }

    public String getCoatCondition() {
        return coatCondition;
    }

    public String getProductsUsed() {
        return productsUsed;
    }
}
