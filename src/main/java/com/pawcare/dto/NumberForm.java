package com.pawcare.dto;

import java.math.BigDecimal;

/** A form with one number, used for a new weight or an estimated cost. */
public record NumberForm(BigDecimal value) {
}
