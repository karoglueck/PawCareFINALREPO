package com.pawcare.service;

import com.pawcare.dto.RecordForm;
import com.pawcare.exception.InvalidInputException;
import com.pawcare.exception.NotFoundException;
import com.pawcare.exception.UnauthorizedActionException;
import com.pawcare.model.ConsultationRecord;
import com.pawcare.model.GroomingRecord;
import com.pawcare.model.RecordStatus;
import com.pawcare.model.StaffMember;
import com.pawcare.model.StaffRole;
import com.pawcare.model.SurgeryRecord;
import com.pawcare.model.TreatmentRecord;
import com.pawcare.model.VaccinationRecord;
import com.pawcare.model.Visit;
import com.pawcare.model.VisitStatus;
import com.pawcare.repository.TreatmentRecordRepository;
import com.pawcare.repository.VisitRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Visits and the treatment records inside them. */
@Service
@Transactional
public class VisitService {

    /** The final cost may be at most 10% above the estimate without asking the owner. */
    private static final BigDecimal ALLOWED_INCREASE = new BigDecimal("1.10");

    private final VisitRepository visits;
    private final TreatmentRecordRepository records;
    private final StaffService staffService;
    private final NotificationService notificationService;

    public VisitService(VisitRepository visits, TreatmentRecordRepository records, StaffService staffService,
                        NotificationService notificationService) {
        this.visits = visits;
        this.records = records;
        this.staffService = staffService;
        this.notificationService = notificationService;
    }

    public List<Visit> listAll() {
        return visits.findAllByOrderByVisitDateDesc();
    }

    public List<Visit> listForOwner(Long ownerId) {
        return visits.findByPetOwnerIdOrderByVisitDateDesc(ownerId);
    }

    public Visit getVisit(Long id) {
        Visit visit = visits.findById(id).orElse(null);
        if (visit == null) {
            throw new NotFoundException("Visit", id);
        }
        return visit;
    }

    /** Groomers do not see medical records. Everybody else (and the owner, viewer = null) sees all of them. */
    public List<TreatmentRecord> visibleRecords(Visit visit, StaffMember viewer) {
        List<TreatmentRecord> result = new ArrayList<>();
        for (TreatmentRecord record : visit.getRecords()) {
            boolean hidden = viewer != null && viewer.getRole() == StaffRole.GROOMER && record.isMedical();
            if (!hidden) {
                result.add(record);
            }
        }
        return result;
    }

    /** Adds one record. Which subclass is created depends on the type chosen in the form. */
    public TreatmentRecord addRecord(Long visitId, RecordForm form, StaffMember loggedIn) {
        Visit visit = getVisit(visitId);
        if (visit.getStatus() != VisitStatus.OPEN) {
            throw new InvalidInputException("This visit is already finished; no more records can be added");
        }
        StaffMember performer = loggedIn;
        if (form.staffMemberId() != null) {
            performer = staffService.getStaff(form.staffMemberId());
        }
        String type = "";
        if (form.type() != null) {
            type = form.type().trim().toUpperCase();
        }

        boolean medical = !type.equals("GROOMING");
        if (medical && (loggedIn.getRole() == StaffRole.GROOMER || performer.getRole() == StaffRole.GROOMER)) {
            throw new UnauthorizedActionException("Groomers cannot create or perform medical records");
        }

        TreatmentRecord record;
        if (type.equals("CONSULTATION")) {
            record = new ConsultationRecord(visit, form.service(), performer, form.cost(), form.symptoms(),
                    form.diagnosis(), form.prescription());
        } else if (type.equals("VACCINATION")) {
            int dose = 1;
            if (form.doseNumber() != null) {
                dose = form.doseNumber();
            }
            record = new VaccinationRecord(visit, form.service(), performer, form.cost(), form.vaccine(),
                    form.batchNumber(), dose);
        } else if (type.equals("SURGERY")) {
            record = new SurgeryRecord(visit, form.service(), performer, form.cost(), form.procedure(),
                    form.anaesthesia(), form.recoveryNotes());
        } else if (type.equals("GROOMING")) {
            record = new GroomingRecord(visit, form.service(), performer, form.cost(), form.serviceType(),
                    form.coatCondition(), form.productsUsed());
        } else {
            throw new InvalidInputException("Unknown record type: " + form.type());
        }
        return records.save(record);
    }

    public TreatmentRecord completeRecord(Long recordId, StaffMember staff) {
        TreatmentRecord record = getEditableRecord(recordId, staff);
        record.complete();
        return record;
    }

    public TreatmentRecord cancelRecord(Long recordId, StaffMember staff) {
        TreatmentRecord record = getEditableRecord(recordId, staff);
        record.cancel();
        return record;
    }

    private TreatmentRecord getEditableRecord(Long recordId, StaffMember staff) {
        TreatmentRecord record = records.findById(recordId).orElse(null);
        if (record == null) {
            throw new NotFoundException("Treatment record", recordId);
        }
        if (record.isMedical() && staff.getRole() == StaffRole.GROOMER) {
            throw new UnauthorizedActionException("Groomers cannot open medical records");
        }
        if (record.getVisit().getStatus() != VisitStatus.OPEN) {
            throw new InvalidInputException("This visit is already finished; its records cannot change");
        }
        return record;
    }

    /**
     * Ends the visit: the final cost is the sum of all completed records. If that is more than 10%
     * above the estimate, or above the owner's budget limit, the owner must approve it first.
     */
    public Visit finishVisit(Long visitId) {
        Visit visit = getVisit(visitId);
        if (visit.getStatus() != VisitStatus.OPEN) {
            throw new InvalidInputException("This visit is already finished");
        }
        BigDecimal total = BigDecimal.ZERO;
        int completed = 0;
        for (TreatmentRecord record : visit.getRecords()) {
            if (record.getStatus() == RecordStatus.PLANNED) {
                throw new InvalidInputException("Complete or cancel every planned record before finishing the visit");
            }
            if (record.getStatus() == RecordStatus.COMPLETED) {
                total = total.add(record.getCost());
                completed++;
            }
        }
        if (completed == 0) {
            throw new InvalidInputException("Complete at least one treatment record before finishing the visit");
        }

        visit.recordFinalCost(total);
        BigDecimal budget = visit.getPet().getOwner().getBudgetLimit();
        if (needsOwnerApproval(visit.getFinalCost(), visit.getEstimatedCost(), budget)) {
            visit.changeStatus(VisitStatus.PENDING_APPROVAL);
            notificationService.notify(visit.getPet().getOwner().getEmail(), "The final cost of "
                    + visit.getFinalCost() + " EUR for " + visit.getPet().getName()
                    + " is above the estimate or your budget. Please log in and approve it.");
        } else {
            visit.changeStatus(VisitStatus.APPROVED);
        }
        return visit;
    }

    /** True if the final cost is more than 10% above the estimate or above the owner's budget. */
    public static boolean needsOwnerApproval(BigDecimal finalCost, BigDecimal estimatedCost, BigDecimal budgetLimit) {
        BigDecimal maxWithoutAsking = estimatedCost.multiply(ALLOWED_INCREASE);
        boolean overEstimate = finalCost.compareTo(maxWithoutAsking) > 0;
        boolean overBudget = finalCost.compareTo(budgetLimit) > 0;
        return overEstimate || overBudget;
    }

    /** The owner agrees to the higher final cost. */
    public Visit approveCost(Long visitId, Long ownerId) {
        Visit visit = getVisit(visitId);
        if (!visit.getPet().getOwner().getId().equals(ownerId)) {
            throw new UnauthorizedActionException("You can only approve visits of your own pets");
        }
        if (visit.getStatus() != VisitStatus.PENDING_APPROVAL) {
            throw new InvalidInputException("This visit does not need your approval");
        }
        visit.changeStatus(VisitStatus.APPROVED);
        return visit;
    }
}
