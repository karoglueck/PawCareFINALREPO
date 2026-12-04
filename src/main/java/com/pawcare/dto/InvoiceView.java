package com.pawcare.dto;

import com.pawcare.model.Invoice;
import com.pawcare.model.InvoiceLine;
import com.pawcare.model.Payment;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public record InvoiceView(Long id, LocalDate issuedOn, String ownerName, String petName, Long visitId,
                          BigDecimal total, BigDecimal amountPaid, BigDecimal balance, boolean paid,
                          List<Line> lines, List<PaymentLine> payments) {

    /** One invoice line, as shown on the page. */
    public record Line(String description, BigDecimal amount) {
    }

    /** One payment, as shown on the page. */
    public record PaymentLine(LocalDate paidOn, String method, BigDecimal amount) {
    }

    public static InvoiceView from(Invoice invoice) {
        List<Line> lines = new ArrayList<>();
        for (InvoiceLine line : invoice.getLines()) {
            lines.add(new Line(line.getDescription(), line.getAmount()));
        }
        List<PaymentLine> payments = new ArrayList<>();
        for (Payment p : invoice.getPayments()) {
            payments.add(new PaymentLine(p.getPaidOn(), p.getMethod(), p.getAmount()));
        }
        return new InvoiceView(invoice.getId(), invoice.getIssuedOn(), invoice.getOwner().getName(),
                invoice.getVisit().getPet().getName(), invoice.getVisit().getId(), invoice.getTotal(),
                invoice.getAmountPaid(), invoice.getBalance(), invoice.isPaid(), lines, payments);
    }
}
