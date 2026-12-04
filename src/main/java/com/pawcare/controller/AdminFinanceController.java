package com.pawcare.controller;

import com.pawcare.dto.InvoiceView;
import com.pawcare.dto.PaymentForm;
import com.pawcare.dto.PayoutView;
import com.pawcare.model.Invoice;
import com.pawcare.service.BillingService;
import com.pawcare.service.PayoutService;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Staff side: invoices, payments at the desk and staff payouts. */
@RestController
@RequestMapping("/api/admin")
public class AdminFinanceController {

    private final SessionHelper session;
    private final BillingService billingService;
    private final PayoutService payoutService;

    public AdminFinanceController(SessionHelper session, BillingService billingService, PayoutService payoutService) {
        this.session = session;
        this.billingService = billingService;
        this.payoutService = payoutService;
    }

    @GetMapping("/invoices")
    public List<InvoiceView> invoices(HttpSession httpSession) {
        session.requireStaff(httpSession);
        List<InvoiceView> result = new ArrayList<>();
        for (Invoice invoice : billingService.listAll()) {
            result.add(InvoiceView.from(invoice));
        }
        return result;
    }

    @PostMapping("/visits/{id}/invoice")
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceView createInvoice(@PathVariable Long id, HttpSession httpSession) {
        session.requireStaff(httpSession);
        return InvoiceView.from(billingService.createInvoice(id));
    }

    @PostMapping("/invoices/{id}/pay")
    public InvoiceView pay(@PathVariable Long id, @RequestBody PaymentForm form, HttpSession httpSession) {
        session.requireStaff(httpSession);
        return InvoiceView.from(billingService.pay(id, form, null));
    }

    @GetMapping("/payouts")
    public List<PayoutView> payouts(HttpSession httpSession) {
        session.requireStaff(httpSession);
        return payoutService.calculateForEveryone();
    }
}
