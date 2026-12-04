package com.pawcare.controller;

import com.pawcare.dto.AppointmentForm;
import com.pawcare.dto.AppointmentView;
import com.pawcare.dto.NumberForm;
import com.pawcare.dto.RecordForm;
import com.pawcare.dto.RecordView;
import com.pawcare.dto.ScheduleForm;
import com.pawcare.dto.ScheduleView;
import com.pawcare.dto.VisitView;
import com.pawcare.model.Appointment;
import com.pawcare.model.StaffMember;
import com.pawcare.model.VaccinationSchedule;
import com.pawcare.model.Visit;
import com.pawcare.service.AppointmentService;
import com.pawcare.service.BillingService;
import com.pawcare.service.VaccinationService;
import com.pawcare.service.VisitService;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Staff side: appointments, visits with their treatment records, vaccinations. */
@RestController
@RequestMapping("/api/admin")
public class AdminClinicController {

    private final SessionHelper session;
    private final AppointmentService appointmentService;
    private final VisitService visitService;
    private final BillingService billingService;
    private final VaccinationService vaccinationService;

    public AdminClinicController(SessionHelper session, AppointmentService appointmentService,
                                 VisitService visitService, BillingService billingService,
                                 VaccinationService vaccinationService) {
        this.session = session;
        this.appointmentService = appointmentService;
        this.visitService = visitService;
        this.billingService = billingService;
        this.vaccinationService = vaccinationService;
    }

    // ---------- appointments ----------

    @GetMapping("/appointments")
    public List<AppointmentView> appointments(HttpSession httpSession) {
        session.requireStaff(httpSession);
        List<AppointmentView> result = new ArrayList<>();
        for (Appointment appointment : appointmentService.listAll()) {
            result.add(AppointmentView.from(appointment));
        }
        return result;
    }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentView book(@RequestBody AppointmentForm form, HttpSession httpSession) {
        session.requireStaff(httpSession);
        return AppointmentView.from(appointmentService.book(form, null));
    }

    @PostMapping("/appointments/{id}/cancel")
    public AppointmentView cancel(@PathVariable Long id, HttpSession httpSession) {
        session.requireStaff(httpSession);
        return AppointmentView.from(appointmentService.cancel(id, null));
    }

    /** The pet arrived: open the visit. form.value() is the estimated cost. */
    @PostMapping("/appointments/{id}/start")
    public VisitView startVisit(@PathVariable Long id, @RequestBody NumberForm form, HttpSession httpSession) {
        StaffMember me = session.requireStaff(httpSession);
        Visit visit = appointmentService.startVisit(id, form.value());
        return VisitView.from(visit, visitService.visibleRecords(visit, me), null);
    }

    // ---------- visits and records ----------

    @GetMapping("/visits")
    public List<VisitView> visits(HttpSession httpSession) {
        StaffMember me = session.requireStaff(httpSession);
        List<VisitView> result = new ArrayList<>();
        for (Visit visit : visitService.listAll()) {
            result.add(VisitView.from(visit, visitService.visibleRecords(visit, me),
                    billingService.findInvoiceOfVisit(visit.getId())));
        }
        return result;
    }

    @PostMapping("/visits/{id}/records")
    @ResponseStatus(HttpStatus.CREATED)
    public RecordView addRecord(@PathVariable Long id, @RequestBody RecordForm form, HttpSession httpSession) {
        StaffMember me = session.requireStaff(httpSession);
        return RecordView.from(visitService.addRecord(id, form, me));
    }

    @PostMapping("/records/{id}/complete")
    public RecordView completeRecord(@PathVariable Long id, HttpSession httpSession) {
        StaffMember me = session.requireStaff(httpSession);
        return RecordView.from(visitService.completeRecord(id, me));
    }

    @PostMapping("/records/{id}/cancel")
    public RecordView cancelRecord(@PathVariable Long id, HttpSession httpSession) {
        StaffMember me = session.requireStaff(httpSession);
        return RecordView.from(visitService.cancelRecord(id, me));
    }

    @PostMapping("/visits/{id}/finish")
    public VisitView finishVisit(@PathVariable Long id, HttpSession httpSession) {
        StaffMember me = session.requireStaff(httpSession);
        Visit visit = visitService.finishVisit(id);
        return VisitView.from(visit, visitService.visibleRecords(visit, me), null);
    }

    // ---------- vaccinations ----------

    @GetMapping("/vaccinations")
    public List<ScheduleView> vaccinations(HttpSession httpSession) {
        session.requireStaff(httpSession);
        List<ScheduleView> result = new ArrayList<>();
        for (VaccinationSchedule schedule : vaccinationService.listAll()) {
            result.add(ScheduleView.from(schedule));
        }
        return result;
    }

    @PostMapping("/vaccinations")
    @ResponseStatus(HttpStatus.CREATED)
    public ScheduleView createSchedule(@RequestBody ScheduleForm form, HttpSession httpSession) {
        session.requireStaff(httpSession);
        return ScheduleView.from(vaccinationService.createSchedule(form));
    }

    @PostMapping("/vaccinations/{id}/dose")
    public ScheduleView recordDose(@PathVariable Long id, HttpSession httpSession) {
        StaffMember me = session.requireStaff(httpSession);
        return ScheduleView.from(vaccinationService.recordDose(id, me));
    }

    @PostMapping("/vaccinations/reminders")
    public Map<String, Integer> sendReminders(HttpSession httpSession) {
        session.requireStaff(httpSession);
        Map<String, Integer> answer = new HashMap<>();
        answer.put("sent", vaccinationService.sendReminders());
        return answer;
    }
}
