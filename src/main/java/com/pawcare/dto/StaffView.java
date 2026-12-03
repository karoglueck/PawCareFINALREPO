package com.pawcare.dto;

import com.pawcare.model.StaffMember;

public record StaffView(Long id, String name, String role) {

    public static StaffView from(StaffMember staff) {
        return new StaffView(staff.getId(), staff.getName(), staff.getRole().name());
    }
}
