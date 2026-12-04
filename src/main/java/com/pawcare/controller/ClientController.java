package com.pawcare.controller;

import com.pawcare.dto.AppointmentForm;
import com.pawcare.dto.AppointmentView;
import com.pawcare.dto.InvoiceView;
import com.pawcare.dto.OwnerView;
import com.pawcare.dto.PaymentForm;
import com.pawcare.dto.PetForm;
import com.pawcare.dto.PetView;
import com.pawcare.dto.ProfileForm;
import com.pawcare.dto.ScheduleView;
import com.pawcare.dto.StaffView;
import com.pawcare.dto.VisitView;
import com.pawcare.model.Appointment;
import com.pawcare.model.Invoice;
import com.pawcare.model.Owner;
import com.pawcare.model.Pet;
import com.pawcare.model.StaffMember;
import com.pawcare.model.VaccinationSchedule;
import com.pawcare.model.Visit;
import com.pawcare.service.AppointmentService;
import com.pawcare.service.BillingService;
import com.pawcare.service.OwnerService;
import com.pawcare.service.PetService;
import com.pawcare.service.StaffService;
import com.pawcare.service.VaccinationService;
import com.pawcare.service.VisitService;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Everything a logged-in pet owner (CLIENT) can do. Every method first asks SessionHelper who is
 * logged in, so a client only ever sees and changes their own data.
 */
@RestController
@RequestMapping("/api/client")
public class ClientController {

    private final SessionHelper session;
    private final OwnerService ownerService;
    private final PetService petService;
    private final StaffService staffService;
    private final AppointmentService appointmentService;
    private final VisitService visitService;
    private final BillingService billingService;
    private final VaccinationService vaccinationService;

    public ClientController(SessionHelper session, OwnerService ownerService, PetService petService,
                            StaffService staffService, AppointmentService appointmentService,
                            VisitService visitService, BillingService billingService,
                            VaccinationService vaccinationService) {
        this.session = session;
        this.ownerService = ownerService;
        this.petService = petService;
        this.staffService = staffService;
        this.appointmentService = appointmentService;
        this.visitService = visitService;
        this.billingService = billingService;
        this.vaccinationService = vaccinationService;
    }

    // ---------- profile ----------

    @GetMapping("/profile")
    public OwnerView profile(HttpSession httpSession) {
        Owner me = session.requireClient(httpSession);
        return OwnerView.from(ownerService.getOwner(me.getId()));
    }

    @PutMapping("/profile")
    public OwnerView updateProfile(@RequestBody ProfileForm form, HttpSession httpSession) {
        Owner me = session.requireClient(httpSession);
        return OwnerView.from(ownerService.updateProfile(me.getId(), form));
    }

    // ---------- pets ----------

    @GetMapping("/pets")
    public List<PetView> myPets(HttpSession httpSession) {
        Owner me = session.requireClient(httpSession);
        List<PetView> result = new ArrayList<>();
        for (Pet pet : petService.listForOwner(me.getId())) {
            result.add(PetView.from(pet, null));
        }
        return result;
    }

    @PostMapping("/pets")
    @ResponseStatus(HttpStatus.CREATED)
    public PetView addPet(@RequestBody PetForm form, HttpSession httpSession) {
        Owner me = session.requireClient(httpSession);
        return PetView.from(petService.registerPet(me.getId(), form), null);
    }

    // ---------- appointments ----------

    /** Vets and groomers the client can book. */
    @GetMapping("/staff")
    public List<StaffView> bookableStaff(HttpSession httpSession) {
        session.requireClient(httpSession);
        List<StaffView> result = new ArrayList<>();
        for (StaffMember member : staffService.listBookable()) {
            result.add(StaffView.from(member));
        }
        return result;
    }

    @GetMapping("/appointments")
    public List<AppointmentView> myAppointments(HttpSession httpSession) {
        Owner me = session.requireClient(httpSession);
        List<AppointmentView> result = new ArrayList<>();
        for (Appointment appointment : appointmentService.listForOwner(me.getId())) {
            result.add(AppointmentView.from(appointment));
        }
        return result;
    }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentView book(@RequestBody AppointmentForm form, HttpSession httpSession) {
        Owner me = session.requireClient(httpSession);
        return AppointmentView.from(appointmentService.book(form, me.getId()));
    }

    @PostMapping("/appointments/{id}/cancel")
    public AppointmentView cancel(@PathVariable Long id, HttpSession httpSession) {
        Owner me = session.requireClient(httpSession);
        return AppointmentView.from(appointmentService.cancel(id, me.getId()));
    }

    // ---------- visits ----------

    @GetMapping("/visits")
    public List<VisitView> myVisits(HttpSession httpSession) {
        Owner me = session.requireClient(httpSession);
        List<VisitView> result = new ArrayList<>();
        for (Visit visit : visitService.listForOwner(me.getId())) {
            Invoice invoice = billingService.findInvoiceOfVisit(visit.getId());
            result.add(VisitView.from(visit, visitService.visibleRecords(visit, null), invoice));
        }
        return result;
    }

    @PostMapping("/visits/{id}/approve")
    public VisitView approve(@PathVariable Long id, HttpSession httpSession) {
        Owner me = session.requireClient(httpSession);
        Visit visit = visitService.approveCost(id, me.getId());
        return VisitView.from(visit, visitService.visibleRecords(visit, null), null);
    }

    // ---------- invoices ----------

    @GetMapping("/invoices")
    public List<InvoiceView> myInvoices(HttpSession httpSession) {
        Owner me = session.requireClient(httpSession);
        List<InvoiceView> result = new ArrayList<>();
        for (Invoice invoice : billingService.listForOwner(me.getId())) {
            result.add(InvoiceView.from(invoice));
        }
        return result;
    }

    @PostMapping("/invoices/{id}/pay")
    public InvoiceView pay(@PathVariable Long id, @RequestBody PaymentForm form, HttpSession httpSession) {
        Owner me = session.requireClient(httpSession);
        return InvoiceView.from(billingService.pay(id, form, me.getId()));
    }

    // ---------- vaccinations ----------

    @GetMapping("/vaccinations")
    public List<ScheduleView> myVaccinations(HttpSession httpSession) {
        Owner me = session.requireClient(httpSession);
        List<ScheduleView> result = new ArrayList<>();
        for (VaccinationSchedule schedule : vaccinationService.listForOwner(me.getId())) {
            result.add(ScheduleView.from(schedule));
        }
        return result;
    }
}
