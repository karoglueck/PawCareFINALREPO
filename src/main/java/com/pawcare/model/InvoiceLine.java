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

/** One line of an invoice. Diagram: Invoice "lines" * InvoiceLine, InvoiceLine "for" 1 TreatmentRecord. */
@Entity
@Table(name = "invoice_lines")
public class InvoiceLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @ManyToOne(optional = false)
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    @ManyToOne(optional = false)
    @JoinColumn(name = "treatment_record_id")
    private TreatmentRecord treatmentRecord;

    /** Required by JPA; not for application code. */
    protected InvoiceLine() {
    }

    /** Package-private: lines are only created through {@link Invoice#addLine}. */
    InvoiceLine(Invoice invoice, String description, BigDecimal amount, TreatmentRecord treatmentRecord) {
        this.invoice = Require.notNull(invoice, "invoice");
        this.description = Require.notBlank(description, "description");
        this.amount = Require.money(amount, "amount");
        this.treatmentRecord = Require.notNull(treatmentRecord, "treatmentRecord");
    }

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public TreatmentRecord getTreatmentRecord() {
        return treatmentRecord;
    }
}
