package com.pawcare.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Money received for an invoice. Diagram: Invoice "payments" * Payment. */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate paidOn;

    /** For example "CARD", "CASH" or "TRANSFER". */
    @Column(nullable = false)
    private String method;

    @ManyToOne(optional = false)
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    /** Required by JPA; not for application code. */
    protected Payment() {
    }

    /** Package-private: payments are only created through {@link Invoice#addPayment}. */
    Payment(Invoice invoice, BigDecimal amount, String method, LocalDate paidOn) {
        this.invoice = Require.notNull(invoice, "invoice");
        this.amount = Require.positive(amount, "amount");
        this.method = Require.notBlank(method, "method");
        this.paidOn = Require.notNull(paidOn, "paidOn");
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getPaidOn() {
        return paidOn;
    }

    public String getMethod() {
        return method;
    }

    public Invoice getInvoice() {
        return invoice;
    }
}
