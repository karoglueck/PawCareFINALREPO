package com.pawcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * One line of history: which field of a pet's record changed, from what, to what, when and by whom.
 * Entries are only created, never changed. Diagram: AuditEntry "about" 1 Pet, "changedBy" 1 StaffMember.
 */
@Entity
@Table(name = "audit_entries")
public class AuditEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "field_name", nullable = false)
    private String field;

    @Column(name = "old_value")
    private String oldValue;

    @Column(name = "new_value")
    private String newValue;

    @Column(nullable = false)
    private LocalDateTime changedAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pet_id")
    private Pet pet;

    @ManyToOne(optional = false)
    @JoinColumn(name = "changed_by_id")
    private StaffMember changedBy;

    /** Required by JPA; not for application code. */
    protected AuditEntry() {
    }

    public AuditEntry(Pet pet, String field, String oldValue, String newValue, StaffMember changedBy,
                      LocalDateTime changedAt) {
        this.pet = Require.notNull(pet, "pet");
        this.field = Require.notBlank(field, "field");
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.changedBy = Require.notNull(changedBy, "changedBy");
        this.changedAt = Require.notNull(changedAt, "changedAt");
    }

    public Long getId() {
        return id;
    }

    public String getField() {
        return field;
    }

    public String getOldValue() {
        return oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public Pet getPet() {
        return pet;
    }

    public StaffMember getChangedBy() {
        return changedBy;
    }
}
