package com.pawcare.dto;

import com.pawcare.model.UserAccount;

/** Who is logged in. staffRole is empty for clients. */
public record UserView(String username, String role, String displayName, String staffRole) {

    public static UserView from(UserAccount account) {
        if (account.getOwner() != null) {
            return new UserView(account.getUsername(), account.getRole().name(), account.getOwner().getName(), null);
        }
        return new UserView(account.getUsername(), account.getRole().name(),
                account.getStaffMember().getName(), account.getStaffMember().getRole().name());
    }
}
