package com.pawcare.dto;

import java.math.BigDecimal;

/** A client changes their own contact details and budget limit. */
public record ProfileForm(String name, String email, String phone, BigDecimal budgetLimit) {
}
