package com.pawcare.dto;

import java.math.BigDecimal;

/**
 * What the "Create account" form sends. A record is a short way to write a class that only holds
 * data: Java creates the constructor and the getters (username(), password(), ...) for us.
 */
public record RegisterForm(String username, String password, String name, String email, String phone,
                           BigDecimal budgetLimit) {
}
