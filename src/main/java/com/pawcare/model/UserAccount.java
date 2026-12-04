package com.pawcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * A login for the website. Not part of the domain diagram: it only connects a username and
 * password to either an Owner (role CLIENT) or a StaffMember (role ADMIN).
 *
 * <p>The password is never stored as plain text, only its SHA-256 "fingerprint" (hash).
 */
@Entity
@Table(name = "user_accounts")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    /** Filled in for clients, empty for staff. */
    @OneToOne
    @JoinColumn(name = "owner_id")
    private Owner owner;

    /** Filled in for staff, empty for clients. */
    @OneToOne
    @JoinColumn(name = "staff_member_id")
    private StaffMember staffMember;

    /** Required by JPA; not for application code. */
    protected UserAccount() {
    }

    public UserAccount(String username, String password, UserRole role, Owner owner, StaffMember staffMember) {
        this.username = Require.notBlank(username, "username").toLowerCase();
        this.passwordHash = hash(Require.notBlank(password, "password"));
        this.role = Require.notNull(role, "role");
        this.owner = owner;
        this.staffMember = staffMember;
        if (role == UserRole.CLIENT) {
            Require.notNull(owner, "owner");
        } else {
            Require.notNull(staffMember, "staffMember");
        }
    }

    /** True if the typed password is the right one. */
    public boolean checkPassword(String typedPassword) {
        if (typedPassword == null) {
            return false;
        }
        return passwordHash.equals(hash(typedPassword));
    }

    /** Turns a password into a fixed-length hex text. The same password always gives the same text. */
    private static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is missing from this Java installation", e);
        }
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }

    public Owner getOwner() {
        return owner;
    }

    public StaffMember getStaffMember() {
        return staffMember;
    }
}
