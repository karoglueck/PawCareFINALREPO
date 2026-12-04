package com.pawcare.model;

import com.pawcare.exception.InvalidInputException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * One service done during a visit. This abstract class holds what every record has in common; each
 * subclass adds the fields of its own service type (consultation, vaccination, surgery, grooming).
 * It is never created on its own.
 *
 * <p>A new service, such as physiotherapy, only needs one new subclass; nothing else changes.
 */
@Entity
@Table(name = "treatment_records")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class TreatmentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "visit_id")
    private Visit visit;

    @Column(nullable = false)
    private String service;

    /** Who did the work. A vet may only edit records where this is themselves. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "performed_by_id")
    private StaffMember performedBy;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cost;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecordStatus status = RecordStatus.PLANNED;

    /** Required by JPA; not for application code. */
    protected TreatmentRecord() {
    }

    protected TreatmentRecord(Visit visit, String service, StaffMember performedBy, BigDecimal cost) {
        this.visit = Require.notNull(visit, "visit");
        this.service = Require.notBlank(service, "service");
        this.performedBy = Require.notNull(performedBy, "performedBy");
        this.cost = Require.money(cost, "cost");
        visit.attach(this);
    }

    /** Short label of the record type, e.g. "VACCINATION". */
    public abstract String getRecordType();

    /**
     * True for records a groomer must not see (consultation, vaccination, surgery). The role rule in
     * the service layer asks this question instead of checking each subclass.
     */
    public abstract boolean isMedical();

    public void complete() {
        if (status == RecordStatus.CANCELLED) {
            throw new InvalidInputException("A cancelled record cannot be completed");
        }
        status = RecordStatus.COMPLETED;
    }

    public void cancel() {
        if (status == RecordStatus.COMPLETED) {
            throw new InvalidInputException("A completed record cannot be cancelled");
        }
        status = RecordStatus.CANCELLED;
    }

    public Long getId() {
        return id;
    }

    public Visit getVisit() {
        return visit;
    }

    public String getService() {
        return service;
    }

    public StaffMember getPerformedBy() {
        return performedBy;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public RecordStatus getStatus() {
        return status;
    }
}
