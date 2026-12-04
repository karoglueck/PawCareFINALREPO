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
 * While a staff member edits a pet's record, the record is locked so two people cannot change it
 * at the same time. A lock ends by itself when it expires.
 * Diagram: RecordLock "locks" 1 Pet, RecordLock "heldBy" 1 StaffMember.
 */
@Entity
@Table(name = "record_locks")
public class RecordLock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime lockedAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pet_id")
    private Pet pet;

    @ManyToOne(optional = false)
    @JoinColumn(name = "held_by_id")
    private StaffMember heldBy;

    /** Required by JPA; not for application code. */
    protected RecordLock() {
    }

    public RecordLock(Pet pet, StaffMember heldBy, LocalDateTime lockedAt, int minutes) {
        this.pet = Require.notNull(pet, "pet");
        this.heldBy = Require.notNull(heldBy, "heldBy");
        this.lockedAt = Require.notNull(lockedAt, "lockedAt");
        this.expiresAt = lockedAt.plusMinutes(Require.atLeast(minutes, 1, "minutes"));
    }

    /** True while the lock has not expired yet. */
    public boolean isActive(LocalDateTime now) {
        return now.isBefore(expiresAt);
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getLockedAt() {
        return lockedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public Pet getPet() {
        return pet;
    }

    public StaffMember getHeldBy() {
        return heldBy;
    }
}
