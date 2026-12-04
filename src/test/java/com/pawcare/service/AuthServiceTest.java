package com.pawcare.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pawcare.dto.LoginForm;
import com.pawcare.dto.RegisterForm;
import com.pawcare.exception.DuplicateEntryException;
import com.pawcare.exception.InvalidInputException;
import com.pawcare.exception.LoginFailedException;
import com.pawcare.model.UserAccount;
import com.pawcare.model.UserRole;
import com.pawcare.repository.UserAccountRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tests with the real services and a real (in-memory) database.
 * {@code @Transactional}: after each test everything is rolled back, so tests do not affect each other.
 */
@SpringBootTest
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private UserAccountRepository users;

    private RegisterForm laura() {
        return new RegisterForm("laura", "secret123", "Laura García", "laura@example.com", null, new BigDecimal("400"));
    }

    @Test
    void register_createsAClientAccountWithItsOwner() {
        UserAccount account = authService.registerClient(laura());

        assertEquals(UserRole.CLIENT, account.getRole());
        assertNotNull(account.getOwner().getId());
        assertEquals("OWN-0001", account.getOwner().getCode());
    }

    /** Professor's example: a user who is already registered cannot register again. */
    @Test
    void registeringTheSameUsernameTwice_isRejected() {
        authService.registerClient(laura());

        DuplicateEntryException error = assertThrows(DuplicateEntryException.class,
                () -> authService.registerClient(laura()));

        assertTrue(error.getMessage().contains("already registered"));
        assertEquals(1, users.count(), "no second account was created");
    }

    @Test
    void registeringWithAnEmailThatIsAlreadyUsed_isRejected() {
        authService.registerClient(laura());
        RegisterForm sameEmail = new RegisterForm("laura2", "secret123", "Laura G.", "LAURA@example.com", null, null);

        assertThrows(DuplicateEntryException.class, () -> authService.registerClient(sameEmail));
    }

    @Test
    void registeringWithAShortPassword_isRejected() {
        RegisterForm shortPassword = new RegisterForm("tom", "123", "Tom", "tom@example.com", null, null);

        assertThrows(InvalidInputException.class, () -> authService.registerClient(shortPassword));
    }

    @Test
    void login_withTheRightPassword_returnsTheAccount() {
        authService.registerClient(laura());

        UserAccount account = authService.login(new LoginForm("Laura", "secret123"));

        assertEquals("laura", account.getUsername());
    }

    /** Professor's example: wrong password. */
    @Test
    void login_withAWrongPassword_isRejected() {
        authService.registerClient(laura());

        LoginFailedException error = assertThrows(LoginFailedException.class,
                () -> authService.login(new LoginForm("laura", "wrong-password")));

        assertEquals("Wrong username or password", error.getMessage());
    }

    @Test
    void login_withAnUnknownUser_isRejected() {
        assertThrows(LoginFailedException.class, () -> authService.login(new LoginForm("nobody", "secret123")));
    }
}
