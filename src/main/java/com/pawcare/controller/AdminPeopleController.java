package com.pawcare.controller;

import com.pawcare.dto.AuditView;
import com.pawcare.dto.DashboardView;
import com.pawcare.dto.NumberForm;
import com.pawcare.dto.OwnerView;
import com.pawcare.dto.PetForm;
import com.pawcare.dto.PetView;
import com.pawcare.dto.StaffView;
import com.pawcare.model.Appointment;
import com.pawcare.model.AppointmentStatus;
import com.pawcare.model.AuditEntry;
import com.pawcare.model.Owner;
import com.pawcare.model.Pet;
import com.pawcare.model.StaffMember;
import com.pawcare.model.Visit;
import com.pawcare.model.VisitStatus;
import com.pawcare.service.AppointmentService;
import com.pawcare.service.AuditService;
import com.pawcare.service.BillingService;
import com.pawcare.service.LockService;
import com.pawcare.service.OwnerService;
import com.pawcare.service.PetService;
import com.pawcare.service.StaffService;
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

/** Staff side: overview numbers, owners, pets (weight, locks), staff list and the audit log. */
@RestController
@RequestMapping("/api/admin")
public class AdminPeopleController {

    private final SessionHelper session;
    private final OwnerService ownerService;
    private final PetService petService;
    private final LockService lockService;
    private final StaffService staffService;
    private final AuditService auditService;
    private final AppointmentService appointmentService;
    private final VisitService visitService;
    private final BillingService billingService;

    public AdminPeopleController(SessionHelper session, OwnerService ownerService, PetService petService,
                                 LockService lockService, StaffService staffService, AuditService auditService,
                                 AppointmentService appointmentService, VisitService visitService,
                                 BillingService billingService) {
        this.session = session;
        this.ownerService = ownerService;
        this.petService = petService;
        this.lockService = lockService;
        this.staffService = staffService;
        this.auditService = auditService;
        this.appointmentService = appointmentService;
        this.visitService = visitService;
        this.billingService = billingService;
    }

    @GetMapping("/dashboard")
    public DashboardView dashboard(HttpSession httpSession) {
        session.requireStaff(httpSession);
        long booked = 0;
        for (Appointment appointment : appointmentService.listAll()) {
            if (appointment.getStatus() == AppointmentStatus.BOOKED) {
                booked++;
            }
        }
        long open = 0;
        long waiting = 0;
        for (Visit visit : visitService.listAll()) {
            if (visit.getStatus() == VisitStatus.OPEN) {
                open++;
            } else if (visit.getStatus() == VisitStatus.PENDING_APPROVAL) {
                waiting++;
            }
        }
        return new DashboardView(ownerService.listAll().size(), petService.listAll().size(), booked, open, waiting,
                billingService.totalOpenBalance());
    }

    @GetMapping("/owners")
    public List<OwnerView> owners(HttpSession httpSession) {
        session.requireStaff(httpSession);
        List<OwnerView> result = new ArrayList<>();
        for (Owner owner : ownerService.listAll()) {
            result.add(OwnerView.from(owner));
        }
        return result;
    }

    @GetMapping("/pets")
    public List<PetView> pets(HttpSession httpSession) {
        session.requireStaff(httpSession);
        List<PetView> result = new ArrayList<>();
        for (Pet pet : petService.listAll()) {
            result.add(PetView.from(pet, lockService.getActiveLock(pet)));
        }
        return result;
    }

    /** Reception registers a pet for an existing owner (form.ownerId). */
    @PostMapping("/pets")
    @ResponseStatus(HttpStatus.CREATED)
    public PetView addPet(@RequestBody PetForm form, HttpSession httpSession) {
        session.requireStaff(httpSession);
        return PetView.from(petService.registerPet(form.ownerId(), form), null);
    }

    @PutMapping("/pets/{id}/weight")
    public PetView updateWeight(@PathVariable Long id, @RequestBody NumberForm form, HttpSession httpSession) {
        StaffMember me = session.requireStaff(httpSession);
        Pet pet = petService.updateWeight(id, form.value(), me);
        return PetView.from(pet, lockService.getActiveLock(pet));
    }

    @PostMapping("/pets/{id}/lock")
    public PetView lock(@PathVariable Long id, HttpSession httpSession) {
        StaffMember me = session.requireStaff(httpSession);
        lockService.lock(id, me);
        Pet pet = petService.getPet(id);
        return PetView.from(pet, lockService.getActiveLock(pet));
    }

    @PostMapping("/pets/{id}/unlock")
    public PetView unlock(@PathVariable Long id, HttpSession httpSession) {
        StaffMember me = session.requireStaff(httpSession);
        lockService.unlock(id, me);
        return PetView.from(petService.getPet(id), null);
    }

    @GetMapping("/staff")
    public List<StaffView> staff(HttpSession httpSession) {
        session.requireStaff(httpSession);
        List<StaffView> result = new ArrayList<>();
        for (StaffMember member : staffService.listAll()) {
            result.add(StaffView.from(member));
        }
        return result;
    }

    @GetMapping("/audit")
    public List<AuditView> audit(HttpSession httpSession) {
        session.requireStaff(httpSession);
        List<AuditView> result = new ArrayList<>();
        for (AuditEntry entry : auditService.listAll()) {
            result.add(AuditView.from(entry));
        }
        return result;
    }
}
