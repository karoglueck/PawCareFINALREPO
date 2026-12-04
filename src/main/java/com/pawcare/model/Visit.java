package com.pawcare.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One trip to the clinic. Groups every service done on that trip: one visit, one or more treatment
 * records. Holds the estimated and the final cost as two separate numbers.
 *
 * <p>The link to the Appointment entity is added by the appointments area.
 */
@Entity
@Table(name = "visits")
public class Visit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id")
    private Pet pet;

    @Column(nullable = false)
    private LocalDate visitDate;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedCost;

    /** Null until the visit is finished and the real cost is known. */
    @Column(precision = 10, scale = 2)
    private BigDecimal finalCost;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VisitStatus status = VisitStatus.OPEN;

    @OneToMany(mappedBy = "visit", cascade = CascadeType.ALL)
    private List<TreatmentRecord> records = new ArrayList<>();

    /** Required by JPA; not for application code. */
    protected Visit() {
    }

    public Visit(Pet pet, LocalDate visitDate, BigDecimal estimatedCost) {
        this.pet = Require.notNull(pet, "pet");
        this.visitDate = Require.notNull(visitDate, "visitDate");
        this.estimatedCost = Require.money(estimatedCost, "estimatedCost");
        pet.registerVisit(this);
    }

    public void updateEstimatedCost(BigDecimal newEstimate) {
        this.estimatedCost = Require.money(newEstimate, "estimatedCost");
    }

    /** Stores the real cost. The over-estimate and over-budget rules live in the finance services. */
    public void recordFinalCost(BigDecimal actualCost) {
        this.finalCost = Require.money(actualCost, "finalCost");
    }

    public void changeStatus(VisitStatus newStatus) {
        this.status = Require.notNull(newStatus, "status");
    }

    /** Called by the TreatmentRecord constructor so both sides of the relationship always agree. */
    void attach(TreatmentRecord record) {
        records.add(record);
    }

    public Long getId() {
        return id;
    }

    public Pet getPet() {
        return pet;
    }

    public LocalDate getVisitDate() {
        return visitDate;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public BigDecimal getFinalCost() {
        return finalCost;
    }

    public VisitStatus getStatus() {
        return status;
    }

    /** Read-only view: records are added only by creating a TreatmentRecord for this visit. */
    public List<TreatmentRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }
}
