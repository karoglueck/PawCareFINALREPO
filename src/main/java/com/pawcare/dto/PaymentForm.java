package com.pawcare.dto;

import java.math.BigDecimal;

/** Data for paying (part of) an invoice. method is CARD, CASH or TRANSFER. */
public record PaymentForm(BigDecimal amount, String method) {
}
