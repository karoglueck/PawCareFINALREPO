package com.pawcare.controller;

import com.pawcare.dto.LoginForm;
import com.pawcare.dto.RegisterForm;
import com.pawcare.dto.UserView;
import com.pawcare.model.UserAccount;
import com.pawcare.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Register, log in, log out. Used by both kinds of users. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SessionHelper sessionHelper;

    public AuthController(AuthService authService, SessionHelper sessionHelper) {
        this.authService = authService;
        this.sessionHelper = sessionHelper;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserView register(@RequestBody RegisterForm form, HttpSession session) {
        UserAccount account = authService.registerClient(form);
        sessionHelper.logIn(session, account);
        return UserView.from(account);
    }

    @PostMapping("/login")
    public UserView login(@RequestBody LoginForm form, HttpSession session) {
        UserAccount account = authService.login(form);
        sessionHelper.logIn(session, account);
        return UserView.from(account);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpSession session) {
        sessionHelper.logOut(session);
    }

    @GetMapping("/me")
    public UserView me(HttpSession session) {
        return UserView.from(sessionHelper.currentUser(session));
    }
}
