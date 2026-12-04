package com.pawcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A person working at the clinic. The role decides what they may do. */
@Entity
@Table(name = "staff_members")
public class StaffMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StaffRole role;

    /** Required by JPA; not for application code. */
    protected StaffMember() {
    }

    public StaffMember(String name, StaffRole role) {
        this.name = Require.notBlank(name, "name");
        this.role = Require.notNull(role, "role");
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public StaffRole getRole() {
        return role;
    }
}
