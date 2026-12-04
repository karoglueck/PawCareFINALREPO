package com.pawcare.config;

import com.pawcare.dto.AppointmentForm;
import com.pawcare.dto.PaymentForm;
import com.pawcare.dto.PetForm;
import com.pawcare.dto.RegisterForm;
import com.pawcare.dto.ScheduleForm;
import com.pawcare.model.ConsultationRecord;
import com.pawcare.model.GroomingRecord;
import com.pawcare.model.Invoice;
import com.pawcare.model.Owner;
import com.pawcare.model.Pet;
import com.pawcare.model.Species;
import com.pawcare.model.StaffMember;
import com.pawcare.model.StaffRole;
import com.pawcare.model.SurgeryRecord;
import com.pawcare.model.TreatmentRecord;
import com.pawcare.model.VaccinationRecord;
import com.pawcare.model.Visit;
import com.pawcare.repository.StaffMemberRepository;
import com.pawcare.repository.UserAccountRepository;
import com.pawcare.repository.VisitRepository;
import com.pawcare.service.AppointmentService;
import com.pawcare.service.AuthService;
import com.pawcare.service.BillingService;
import com.pawcare.service.PetService;
import com.pawcare.service.VaccinationService;
import com.pawcare.service.VisitService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fills an empty database with demo data the first time the application starts, so the website is
 * not empty during the demo. If the database already has users, nothing happens.
 * Switched off in the tests (pawcare.demo-data=false).
 *
 * <p>Demo logins: admin / admin123 (practice manager), drbrown / vet12345 (vet),
 * sam / groom123 (groomer), laura / laura123 and marco / marco123 (clients).
 */
@Component
@ConditionalOnProperty(name = "pawcare.demo-data", havingValue = "true", matchIfMissing = true)
public class DemoDataLoader implements CommandLineRunner {

    private final UserAccountRepository users;
    private final StaffMemberRepository staffRepository;
    private final VisitRepository visitRepository;
    private final AuthService authService;
    private final PetService petService;
    private final AppointmentService appointmentService;
    private final VisitService visitService;
    private final BillingService billingService;
    private final VaccinationService vaccinationService;

    public DemoDataLoader(UserAccountRepository users, StaffMemberRepository staffRepository,
                          VisitRepository visitRepository, AuthService authService, PetService petService,
                          AppointmentService appointmentService, VisitService visitService,
                          BillingService billingService, VaccinationService vaccinationService) {
        this.users = users;
        this.staffRepository = staffRepository;
        this.visitRepository = visitRepository;
        this.authService = authService;
        this.petService = petService;
        this.appointmentService = appointmentService;
        this.visitService = visitService;
        this.billingService = billingService;
        this.vaccinationService = vaccinationService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) {
            System.out.println("PawCare: database already has data, demo data not loaded again.");
            return;
        }

        // ----- staff and their logins -----
        StaffMember manager = staffRepository.save(new StaffMember("Clara Weber", StaffRole.ADMIN));
        StaffMember drBrown = staffRepository.save(new StaffMember("Dr. Emma Brown", StaffRole.VETERINARIAN));
        StaffMember drMeyer = staffRepository.save(new StaffMember("Dr. Lucas Meyer", StaffRole.VETERINARIAN));
        StaffMember sam = staffRepository.save(new StaffMember("Sam Taylor", StaffRole.GROOMER));
        staffRepository.save(new StaffMember("Nora Fischer", StaffRole.RECEPTIONIST));
        staffRepository.save(new StaffMember("Felix Huber", StaffRole.FINANCE));

        authService.registerStaff("admin", "admin123", manager);
        authService.registerStaff("drbrown", "vet12345", drBrown);
        authService.registerStaff("sam", "groom123", sam);

        // ----- clients and pets -----
        Owner laura = authService.registerClient(new RegisterForm("laura", "laura123", "Laura García",
                "laura@example.com", "+43 660 1234567", new BigDecimal("450"))).getOwner();
        Owner marco = authService.registerClient(new RegisterForm("marco", "marco123", "Marco Rossi",
                "marco@example.com", "+43 664 7654321", new BigDecimal("300"))).getOwner();

        Pet bruno = petService.registerPet(laura.getId(), new PetForm(null, "Bruno", Species.DOG, "Labrador",
                LocalDate.of(2020, 3, 14), new BigDecimal("28.5"), "985112000111222"));
        Pet mia = petService.registerPet(laura.getId(), new PetForm(null, "Mia", Species.CAT, "British Shorthair",
                LocalDate.of(2022, 6, 1), new BigDecimal("4.2"), "985112000333444"));
        Pet luna = petService.registerPet(marco.getId(), new PetForm(null, "Luna", Species.RABBIT, "Mini Lop",
                LocalDate.of(2023, 2, 10), new BigDecimal("1.8"), null));

        // ----- upcoming appointments -----
        LocalDateTime tomorrowAtTen = LocalDate.now().plusDays(1).atTime(10, 0);
        appointmentService.book(new AppointmentForm(bruno.getId(), drBrown.getId(), tomorrowAtTen, 30,
                "Consultation", "Consultation Room 1"), null);
        appointmentService.book(new AppointmentForm(mia.getId(), sam.getId(), tomorrowAtTen.plusDays(1).withHour(14),
                60, "Grooming", "Grooming Room"), null);
        appointmentService.book(new AppointmentForm(luna.getId(), drMeyer.getId(), tomorrowAtTen.withHour(11),
                30, "Vaccination", "Consultation Room 2"), null);

        // ----- a finished, invoiced and partly paid visit (Bruno, 10 days ago) -----
        Visit brunoVisit = new Visit(bruno, LocalDate.now().minusDays(10), new BigDecimal("120"));
        completed(new ConsultationRecord(brunoVisit, "General check-up", drBrown, new BigDecimal("45"),
                "Limping on the left front paw", "Sprained paw", "Rest and anti-inflammatory for 5 days"));
        completed(new VaccinationRecord(brunoVisit, "Rabies booster", drBrown, new BigDecimal("40"), "Rabies",
                "RB-2026-114", 2));
        completed(new GroomingRecord(brunoVisit, "Bath and nail trim", sam, new BigDecimal("30"), "Bath + nails",
                "Slightly matted", "Oat shampoo"));
        visitRepository.save(brunoVisit);
        visitService.finishVisit(brunoVisit.getId());
        Invoice brunoInvoice = billingService.createInvoice(brunoVisit.getId());
        billingService.pay(brunoInvoice.getId(), new PaymentForm(new BigDecimal("50"), "CASH"), null);

        // ----- a visit that cost much more than estimated: Laura must approve it (Mia, 2 days ago) -----
        Visit miaVisit = new Visit(mia, LocalDate.now().minusDays(2), new BigDecimal("150"));
        completed(new ConsultationRecord(miaVisit, "Dental check", drMeyer, new BigDecimal("50"),
                "Bad breath, not eating well", "Broken molar", null));
        completed(new SurgeryRecord(miaVisit, "Tooth extraction", drMeyer, new BigDecimal("180"), "Molar extraction",
                "General", "Soft food for one week"));
        visitRepository.save(miaVisit);
        visitService.finishVisit(miaVisit.getId()); // 230 EUR > 150 EUR + 10% -> PENDING_APPROVAL

        // ----- vaccination schedules -----
        vaccinationService.createSchedule(new ScheduleForm(bruno.getId(), "Rabies", 365, LocalDate.now().plusDays(5)));
        vaccinationService.createSchedule(new ScheduleForm(mia.getId(), "FVRCP", 365, LocalDate.now().plusDays(40)));
        vaccinationService.createSchedule(new ScheduleForm(luna.getId(), "RHDV2", 180, LocalDate.now().plusDays(3)));

        System.out.println("PawCare: demo data loaded. Open http://localhost:8080");
    }

    private void completed(TreatmentRecord record) {
        record.complete();
    }
}
