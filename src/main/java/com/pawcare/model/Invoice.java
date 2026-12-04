package com.pawcare.model;

import com.pawcare.exception.InvalidInputException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The bill for one visit. An invoice is made of lines (one per completed service) and collects
 * payments. Lines and payments cannot exist without their invoice (composition in the diagram).
 * Diagram: Owner "is billed" * Invoice, Invoice "bills" 1 Visit.
 */
@Entity
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate issuedOn;

    /** Sum of all lines. Updated every time a line is added. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id")
    private Owner owner;

    @ManyToOne(optional = false)
    @JoinColumn(name = "visit_id")
    private Visit visit;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceLine> lines = new ArrayList<>();

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Payment> payments = new ArrayList<>();

    /** Required by JPA; not for application code. */
    protected Invoice() {
    }

    public Invoice(Owner owner, Visit visit, LocalDate issuedOn) {
        this.owner = Require.notNull(owner, "owner");
        this.visit = Require.notNull(visit, "visit");
        this.issuedOn = Require.notNull(issuedOn, "issuedOn");
        this.total = BigDecimal.ZERO.setScale(2);
    }

    /** Adds one line for a treatment record and increases the total. */
    public InvoiceLine addLine(String description, BigDecimal amount, TreatmentRecord record) {
        InvoiceLine line = new InvoiceLine(this, description, amount, record);
        lines.add(line);
        total = total.add(line.getAmount());
        return line;
    }

    /** Records a payment. Paying more than what is still open is not allowed. */
    public Payment addPayment(BigDecimal amount, String method, LocalDate paidOn) {
        Require.positive(amount, "amount");
        if (amount.compareTo(getBalance()) > 0) {
            throw new InvalidInputException("Payment of " + amount + " EUR is more than the open balance of "
                    + getBalance() + " EUR");
        }
        Payment payment = new Payment(this, amount, method, paidOn);
        payments.add(payment);
        return payment;
    }

    /** Everything paid so far. */
    public BigDecimal getAmountPaid() {
        BigDecimal paid = BigDecimal.ZERO.setScale(2);
        for (Payment payment : payments) {
            paid = paid.add(payment.getAmount());
        }
        return paid;
    }

    /** What the owner still has to pay. */
    public BigDecimal getBalance() {
        return total.subtract(getAmountPaid());
    }

    public boolean isPaid() {
        return getBalance().signum() == 0;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getIssuedOn() {
        return issuedOn;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public Owner getOwner() {
        return owner;
    }

    public Visit getVisit() {
        return visit;
    }

    public List<InvoiceLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }
}
