package com.pawcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** A vaccine series a pet follows, for example "Rabies every 365 days". Diagram: Pet "follows" * VaccinationSchedule. */
@Entity
@Table(name = "vaccination_schedules")
public class VaccinationSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String vaccineType;

    @Column(nullable = false)
    private int daysBetweenDoses;

    @Column(nullable = false)
    private int dosesGiven;

    @Column(nullable = false)
    private LocalDate nextDueDate;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pet_id")
    private Pet pet;

    /** Required by JPA; not for application code. */
    protected VaccinationSchedule() {
    }

    public VaccinationSchedule(Pet pet, String vaccineType, int daysBetweenDoses, LocalDate firstDueDate) {
        this.pet = Require.notNull(pet, "pet");
        this.vaccineType = Require.notBlank(vaccineType, "vaccineType");
        this.daysBetweenDoses = Require.atLeast(daysBetweenDoses, 1, "daysBetweenDoses");
        this.nextDueDate = Require.notNull(firstDueDate, "firstDueDate");
        this.dosesGiven = 0;
    }

    /** A dose was given on this date: count it and move the next due date forward. */
    public void recordDose(LocalDate dateGiven) {
        Require.notNull(dateGiven, "dateGiven");
        dosesGiven = dosesGiven + 1;
        nextDueDate = dateGiven.plusDays(daysBetweenDoses);
    }

    /** True if the next dose is due within the given number of days (or is already overdue). */
    public boolean isDueWithin(int days, LocalDate today) {
        return !nextDueDate.isAfter(today.plusDays(days));
    }

    public Long getId() {
        return id;
    }

    public String getVaccineType() {
        return vaccineType;
    }

    public int getDaysBetweenDoses() {
        return daysBetweenDoses;
    }

    public int getDosesGiven() {
        return dosesGiven;
    }

    public LocalDate getNextDueDate() {
        return nextDueDate;
    }

    public Pet getPet() {
        return pet;
    }
}
