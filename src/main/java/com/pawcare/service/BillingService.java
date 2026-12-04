package com.pawcare.service;

import com.pawcare.dto.PaymentForm;
import com.pawcare.exception.DuplicateEntryException;
import com.pawcare.exception.InvalidInputException;
import com.pawcare.exception.NotFoundException;
import com.pawcare.exception.UnauthorizedActionException;
import com.pawcare.model.Invoice;
import com.pawcare.model.RecordStatus;
import com.pawcare.model.TreatmentRecord;
import com.pawcare.model.Visit;
import com.pawcare.model.VisitStatus;
import com.pawcare.repository.InvoiceRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Invoices and payments. */
@Service
@Transactional
public class BillingService {

    private final InvoiceRepository invoices;
    private final VisitService visitService;

    public BillingService(InvoiceRepository invoices, VisitService visitService) {
        this.invoices = invoices;
        this.visitService = visitService;
    }

    /** Creates the invoice of a finished, approved visit: one line per completed record. */
    public Invoice createInvoice(Long visitId) {
        Visit visit = visitService.getVisit(visitId);
        if (visit.getStatus() == VisitStatus.OPEN) {
            throw new InvalidInputException("Finish the visit before creating the invoice");
        }
        if (visit.getStatus() == VisitStatus.PENDING_APPROVAL) {
            throw new InvalidInputException("The owner has to approve the final cost before the visit can be invoiced");
        }
        if (invoices.findByVisitId(visitId) != null) {
            throw new DuplicateEntryException("Visit " + visitId + " already has an invoice");
        }

        Invoice invoice = new Invoice(visit.getPet().getOwner(), visit, LocalDate.now());
        for (TreatmentRecord record : visit.getRecords()) {
            if (record.getStatus() == RecordStatus.COMPLETED) {
                invoice.addLine(record.getRecordType() + ": " + record.getService(), record.getCost(), record);
            }
        }
        return invoices.save(invoice);
    }

    /** ownerId = the logged-in client (may only pay their own invoices), or null for staff. */
    public Invoice pay(Long invoiceId, PaymentForm form, Long ownerId) {
        Invoice invoice = getInvoice(invoiceId);
        if (ownerId != null && !invoice.getOwner().getId().equals(ownerId)) {
            throw new UnauthorizedActionException("You can only pay your own invoices");
        }
        if (invoice.isPaid()) {
            throw new InvalidInputException("This invoice is already fully paid");
        }
        String method = form.method();
        if (method == null || method.isBlank()) {
            method = "CARD";
        }
        invoice.addPayment(form.amount(), method, LocalDate.now());
        return invoices.save(invoice);
    }

    public Invoice getInvoice(Long id) {
        Invoice invoice = invoices.findById(id).orElse(null);
        if (invoice == null) {
            throw new NotFoundException("Invoice", id);
        }
        return invoice;
    }

    public Invoice findInvoiceOfVisit(Long visitId) {
        return invoices.findByVisitId(visitId);
    }

    public List<Invoice> listAll() {
        return invoices.findAllByOrderByIssuedOnDesc();
    }

    public List<Invoice> listForOwner(Long ownerId) {
        return invoices.findByOwnerIdOrderByIssuedOnDesc(ownerId);
    }

    /** Money the clinic is still waiting for, over all invoices. */
    public BigDecimal totalOpenBalance() {
        BigDecimal open = BigDecimal.ZERO;
        for (Invoice invoice : invoices.findAll()) {
            open = open.add(invoice.getBalance());
        }
        return open;
    }
}
