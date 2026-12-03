package com.pawcare.model;

import com.pawcare.exception.InvalidInputException;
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

/** A pet. Belongs to exactly one owner and has many visits. */
@Entity
@Table(name = "pets")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Business ID such as PET-0001, assigned by the service. */
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Species species;

    private String breed;

    @Column(nullable = false)
    private LocalDate birthDate;

    /** Weight in kg. */
    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal weightKg;

    /** Optional, but unique when present: owners can be searched by microchip number. */
    @Column(unique = true, length = 30)
    private String microchipNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private Owner owner;

    @OneToMany(mappedBy = "pet", cascade = CascadeType.ALL)
    private List<Visit> visits = new ArrayList<>();

    /** Required by JPA; not for application code. */
    protected Pet() {
    }

    public Pet(String code, String name, Species species, String breed, LocalDate birthDate,
               BigDecimal weightKg, String microchipNumber, Owner owner) {
        this.code = Require.notBlank(code, "code");
        this.name = Require.notBlank(name, "name");
        this.species = Require.notNull(species, "species");
        this.breed = Require.optional(breed);
        this.birthDate = validBirthDate(birthDate);
        this.weightKg = Require.positive(weightKg, "weightKg");
        this.microchipNumber = Require.optional(microchipNumber);
        this.owner = Require.notNull(owner, "owner");
        owner.registerPet(this);
    }

    private static LocalDate validBirthDate(LocalDate birthDate) {
        Require.notNull(birthDate, "birthDate");
        if (birthDate.isAfter(LocalDate.now())) {
            throw new InvalidInputException("birthDate must not be in the future");
        }
        return birthDate;
    }

    public void updateWeight(BigDecimal newWeightKg) {
        this.weightKg = Require.positive(newWeightKg, "weightKg");
    }

    /** Called by the Visit constructor so both sides of the relationship always agree. */
    void registerVisit(Visit visit) {
        visits.add(visit);
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Species getSpecies() {
        return species;
    }

    public String getBreed() {
        return breed;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public String getMicrochipNumber() {
        return microchipNumber;
    }

    public Owner getOwner() {
        return owner;
    }

    /** Read-only view: visits are added only by creating a Visit for this pet. */
    public List<Visit> getVisits() {
        return Collections.unmodifiableList(visits);
    }
}
