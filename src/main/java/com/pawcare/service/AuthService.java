package com.pawcare.service;

import com.pawcare.dto.LoginForm;
import com.pawcare.dto.RegisterForm;
import com.pawcare.exception.DuplicateEntryException;
import com.pawcare.exception.InvalidInputException;
import com.pawcare.exception.LoginFailedException;
import com.pawcare.model.Owner;
import com.pawcare.model.StaffMember;
import com.pawcare.model.UserAccount;
import com.pawcare.model.UserRole;
import com.pawcare.repository.OwnerRepository;
import com.pawcare.repository.UserAccountRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creating accounts and checking logins. */
@Service
@Transactional
public class AuthService {

    private final UserAccountRepository users;
    private final OwnerRepository owners;

    public AuthService(UserAccountRepository users, OwnerRepository owners) {
        this.users = users;
        this.owners = owners;
    }

    /**
     * A new client registers. Creates the Owner and the login together.
     * Someone who is already registered gets a clear message instead of a second account.
     */
    public UserAccount registerClient(RegisterForm form) {
        if (form == null || form.username() == null || form.username().isBlank()) {
            throw new InvalidInputException("username must not be blank");
        }
        String username = form.username().trim().toLowerCase();

        if (users.existsByUsername(username)) {
            throw new DuplicateEntryException("The username '" + username
                    + "' is already registered. Please log in instead.");
        }
        if (form.email() != null && owners.existsByEmailIgnoreCase(form.email().trim())) {
            throw new DuplicateEntryException("An account with the email " + form.email().trim()
                    + " already exists. Please log in instead.");
        }
        if (form.password() == null || form.password().length() < 6) {
            throw new InvalidInputException("password must have at least 6 characters");
        }

        BigDecimal budget = form.budgetLimit();
        if (budget == null) {
            budget = new BigDecimal("500");
        }
        Owner owner = new Owner(nextOwnerCode(), form.name(), form.email(), form.phone(), budget);
        owners.save(owner);
        return users.save(new UserAccount(username, form.password(), UserRole.CLIENT, owner, null));
    }

    /** Creates a login for a staff member (used for the demo data). */
    public UserAccount registerStaff(String username, String password, StaffMember staffMember) {
        if (users.existsByUsername(username.toLowerCase())) {
            throw new DuplicateEntryException("The username '" + username + "' is already registered.");
        }
        return users.save(new UserAccount(username, password, UserRole.ADMIN, null, staffMember));
    }

    /** Returns the account if username and password match, otherwise throws LoginFailedException. */
    public UserAccount login(LoginForm form) {
        if (form == null || form.username() == null || form.password() == null) {
            throw new LoginFailedException("Please enter your username and password");
        }
        UserAccount account = users.findByUsername(form.username().trim().toLowerCase());
        // Same message for "unknown user" and "wrong password": we do not tell strangers which usernames exist.
        if (account == null || !account.checkPassword(form.password())) {
            throw new LoginFailedException("Wrong username or password");
        }
        return account;
    }

    public UserAccount findAccount(Long id) {
        return users.findById(id).orElse(null);
    }

    /** OWN-0001, OWN-0002, ... */
    private String nextOwnerCode() {
        return String.format("OWN-%04d", owners.count() + 1);
    }
}
