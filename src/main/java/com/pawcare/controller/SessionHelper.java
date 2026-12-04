package com.pawcare.controller;

import com.pawcare.exception.LoginFailedException;
import com.pawcare.exception.UnauthorizedActionException;
import com.pawcare.model.Owner;
import com.pawcare.model.StaffMember;
import com.pawcare.model.UserAccount;
import com.pawcare.model.UserRole;
import com.pawcare.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

/**
 * Remembers who is logged in. After a successful login we store the account id in the browser
 * session (the server keeps it, the browser only keeps a cookie). Every controller asks this class
 * "who is calling?" and "are they allowed?".
 */
@Component
public class SessionHelper {

    private static final String USER_ID = "userId";

    private final AuthService authService;

    public SessionHelper(AuthService authService) {
        this.authService = authService;
    }

    public void logIn(HttpSession session, UserAccount account) {
        session.setAttribute(USER_ID, account.getId());
    }

    public void logOut(HttpSession session) {
        session.invalidate();
    }

    public UserAccount currentUser(HttpSession session) {
        Long id = (Long) session.getAttribute(USER_ID);
        if (id == null) {
            throw new LoginFailedException("Please log in first");
        }
        UserAccount account = authService.findAccount(id);
        if (account == null) {
            throw new LoginFailedException("Please log in first");
        }
        return account;
    }

    /** The logged-in pet owner. Throws if nobody, or a staff member, is logged in. */
    public Owner requireClient(HttpSession session) {
        UserAccount account = currentUser(session);
        if (account.getRole() != UserRole.CLIENT) {
            throw new UnauthorizedActionException("This page is only for clients");
        }
        return account.getOwner();
    }

    /** The logged-in staff member. Throws if nobody, or a client, is logged in. */
    public StaffMember requireStaff(HttpSession session) {
        UserAccount account = currentUser(session);
        if (account.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedActionException("This page is only for clinic staff");
        }
        return account.getStaffMember();
    }
}
