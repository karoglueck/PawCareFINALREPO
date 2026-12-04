package com.pawcare.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pawcare.dto.AppointmentForm;
import com.pawcare.dto.PaymentForm;
import com.pawcare.dto.PetForm;
import com.pawcare.dto.RecordForm;
import com.pawcare.exception.DuplicateEntryException;
import com.pawcare.exception.InvalidInputException;
import com.pawcare.exception.UnauthorizedActionException;
import com.pawcare.model.Appointment;
import com.pawcare.model.Invoice;
import com.pawcare.model.Owner;
import com.pawcare.model.Pet;
import com.pawcare.model.Species;
import com.pawcare.model.StaffMember;
import com.pawcare.model.StaffRole;
import com.pawcare.model.TreatmentRecord;
import com.pawcare.model.Visit;
import com.pawcare.model.VisitStatus;
import com.pawcare.repository.OwnerRepository;
import com.pawcare.repository.StaffMemberRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** The whole clinic flow: appointment -> visit -> records -> finish -> approval -> invoice -> payment. */
@SpringBootTest
@Transactional
class VisitAndBillingFlowTest {

    @Autowired
    private OwnerRepository ownerRepository;
    @Autowired
    private PetService petService;
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private VisitService visitService;
    @Autowired
    private BillingService billingService;
    @Autowired
    private StaffMemberRepository staffRepository;

    private Owner laura;
    private StaffMember vet;
    private StaffMember groomer;
    private Visit visit;

    @BeforeEach
    void openAVisitWithEstimate100() {
        vet = staffRepository.save(new StaffMember("Dr. Brown", StaffRole.VETERINARIAN));
        groomer = staffRepository.save(new StaffMember("Sam", StaffRole.GROOMER));
        laura = ownerRepository.save(new Owner("OWN-0001", "Laura", "laura@example.com", null,
                new BigDecimal("500")));
        Pet bruno = petService.registerPet(laura.getId(), new PetForm(null, "Bruno", Species.DOG, null,
                LocalDate.of(2020, 1, 1), new BigDecimal("20"), null));
        Appointment appointment = appointmentService.book(new AppointmentForm(bruno.getId(), vet.getId(),
                LocalDate.now().plusDays(1).atTime(9, 0), 30, "Consultation", null), null);
        visit = appointmentService.startVisit(appointment.getId(), new BigDecimal("100"));
    }

    private TreatmentRecord addConsultation(String cost) {
        RecordForm form = new RecordForm("CONSULTATION", "Check-up", new BigDecimal(cost), null, "Cough", null, null,
                null, null, null, null, null, null, null, null, null);
        return visitService.addRecord(visit.getId(), form, vet);
    }

    @Test
    void costWithinTenPercent_isApprovedAutomaticallyAndCanBeInvoiced() {
        TreatmentRecord record = addConsultation("105");
        visitService.completeRecord(record.getId(), vet);

        visitService.finishVisit(visit.getId());
        Invoice invoice = billingService.createInvoice(visit.getId());

        assertEquals(VisitStatus.APPROVED, visit.getStatus());
        assertEquals(new BigDecimal("105.00"), invoice.getTotal());
        assertEquals(1, invoice.getLines().size());
    }

    /** More than 10% above the estimate: no invoice until the owner approves. */
    @Test
    void costMoreThanTenPercentAboveEstimate_needsTheOwnersApproval() {
        TreatmentRecord record = addConsultation("150");
        visitService.completeRecord(record.getId(), vet);
        visitService.finishVisit(visit.getId());

        assertEquals(VisitStatus.PENDING_APPROVAL, visit.getStatus());
        assertThrows(InvalidInputException.class, () -> billingService.createInvoice(visit.getId()));

        visitService.approveCost(visit.getId(), laura.getId());
        Invoice invoice = billingService.createInvoice(visit.getId());

        assertEquals(new BigDecimal("150.00"), invoice.getTotal());
    }

    @Test
    void aVisitCanOnlyBeInvoicedOnce() {
        TreatmentRecord record = addConsultation("80");
        visitService.completeRecord(record.getId(), vet);
        visitService.finishVisit(visit.getId());
        billingService.createInvoice(visit.getId());

        assertThrows(DuplicateEntryException.class, () -> billingService.createInvoice(visit.getId()));
    }

    @Test
    void payments_cannotBeMoreThanTheOpenBalance() {
        TreatmentRecord record = addConsultation("80");
        visitService.completeRecord(record.getId(), vet);
        visitService.finishVisit(visit.getId());
        Invoice invoice = billingService.createInvoice(visit.getId());

        assertThrows(InvalidInputException.class,
                () -> billingService.pay(invoice.getId(), new PaymentForm(new BigDecimal("90"), "CARD"), laura.getId()));

        billingService.pay(invoice.getId(), new PaymentForm(new BigDecimal("30"), "CARD"), laura.getId());
        assertFalse(invoice.isPaid());
        billingService.pay(invoice.getId(), new PaymentForm(new BigDecimal("50"), "CASH"), null);
        assertTrue(invoice.isPaid());
    }

    @Test
    void finishingAVisitWithPlannedRecords_isRejected() {
        addConsultation("50"); // still PLANNED

        assertThrows(InvalidInputException.class, () -> visitService.finishVisit(visit.getId()));
    }

    @Test
    void aGroomerCannotCreateMedicalRecords() {
        RecordForm surgery = new RecordForm("SURGERY", "Extraction", new BigDecimal("200"), null, null, null, null,
                null, null, null, "Extraction", "General", null, null, null, null);

        assertThrows(UnauthorizedActionException.class, () -> visitService.addRecord(visit.getId(), surgery, groomer));
    }

    @Test
    void needsOwnerApproval_checksEstimateAndBudget() {
        assertFalse(VisitService.needsOwnerApproval(new BigDecimal("110"), new BigDecimal("100"), new BigDecimal("500")));
        assertTrue(VisitService.needsOwnerApproval(new BigDecimal("111"), new BigDecimal("100"), new BigDecimal("500")));
        assertTrue(VisitService.needsOwnerApproval(new BigDecimal("90"), new BigDecimal("100"), new BigDecimal("80")));
    }
}
