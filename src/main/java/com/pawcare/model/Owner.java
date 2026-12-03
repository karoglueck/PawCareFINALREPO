package com.pawcare.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A pet owner. One owner has many pets. The budget limit is the most the owner agreed to spend and
 * is checked by the finance rules.
 */
@Entity
@Table(name = "owners")
public class Owner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Business ID such as OWN-0001, assigned by the service. */
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    private String phone;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal budgetLimit;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pet> pets = new ArrayList<>();

    /** Required by JPA; not for application code. */
    protected Owner() {
    }

    public Owner(String code, String name, String email, String phone, BigDecimal budgetLimit) {
        this.code = Require.notBlank(code, "code");
        this.name = Require.notBlank(name, "name");
        this.email = Require.email(email);
        this.phone = Require.optional(phone);
        this.budgetLimit = Require.money(budgetLimit, "budgetLimit");
    }

    public void updateContact(String name, String email, String phone) {
        this.name = Require.notBlank(name, "name");
        this.email = Require.email(email);
        this.phone = Require.optional(phone);
    }

    public void changeBudgetLimit(BigDecimal newLimit) {
        this.budgetLimit = Require.money(newLimit, "budgetLimit");
    }

    /** Called by the Pet constructor so both sides of the relationship always agree. */
    void registerPet(Pet pet) {
        pets.add(pet);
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

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public BigDecimal getBudgetLimit() {
        return budgetLimit;
    }

    /** Read-only view: pets are added only by creating a Pet for this owner. */
    public List<Pet> getPets() {
        return Collections.unmodifiableList(pets);
    }
}
