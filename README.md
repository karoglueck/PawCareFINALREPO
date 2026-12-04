# PawCare – Veterinary Clinic Management System

Programming 2 final project (IE University, Fall 2026).
Team: Coralie, Karoline, Nathalie, Keira.

Java 21 · Maven · Spring Boot 3.5 · Spring Data JPA · H2 database · JUnit 5 · JaCoCo · plain HTML/CSS/JavaScript website.

PawCare has **two kinds of users**:

| User | What they do |
|---|---|
| **Client (pet owner)** | creates an account, registers pets, books appointments, sees visits and treatment records, approves costs that are higher than the estimate, pays invoices, sees vaccination dates |
| **Clinic staff (admin)** | sees all owners and pets, starts visits from appointments, adds treatment records, finishes visits, creates invoices, records payments, locks pet records while editing, manages vaccination reminders, sees staff payouts and the audit log |

---

## 1. How to run it and open the website

### What you need
- **Java 21** (JDK). Check in a terminal: `java -version` must show 21 or higher.
- Internet the **first time only** (Maven downloads the libraries). You do **not** need to install Maven or a database.

### Option A – from the terminal (works everywhere)

Open a terminal **in the `pawcare` folder** (the folder that contains `pom.xml`) and run:

**macOS / Linux**
```bash
./mvnw spring-boot:run
```
(If you get "permission denied", run `chmod +x mvnw` once and try again.)

**Windows (Command Prompt or PowerShell)**
```bat
mvnw.cmd spring-boot:run
```

Wait until the terminal shows `Started PawCareApplication` and `PawCare: demo data loaded`.
Then open your browser at:

### 👉 http://localhost:8080

To stop the application press `Ctrl + C` in the terminal.

### Option B – from IntelliJ IDEA
1. `File → Open…` and choose the `pawcare` folder (the one with `pom.xml`). Wait until Maven has finished loading.
2. Open `src/main/java/com/pawcare/PawCareApplication.java`.
3. Click the green ▶ next to `public static void main` and choose **Run**.
4. Open http://localhost:8080 in your browser.

### Option C – build a JAR and run it
```bash
./mvnw clean package          # Windows: mvnw.cmd clean package
java -jar target/PawCare.jar
```

### Demo accounts (created automatically the first time)

| Role | Username | Password |
|---|---|---|
| Practice manager (staff) | `admin` | `admin123` |
| Veterinarian (staff) | `drbrown` | `vet12345` |
| Groomer (staff) – sees no medical records | `sam` | `groom123` |
| Client (pet owner) | `laura` | `laura123` |
| Client (pet owner) | `marco` | `marco123` |

You can also click **Create account** on the start page to register a new client.

### Where the data is saved
- The H2 database is a file in the folder **`data/`** (next to `pom.xml`). Data **stays** after you stop and restart the app.
- To start again with fresh demo data: stop the app, delete the `data` folder, start again.
- To look inside the database while the app runs: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:file:./data/pawcare` · User: `sa` · Password: *(empty)* → **Connect**
  - Try for example: `SELECT * FROM AUDIT_ENTRIES;` or `SELECT * FROM INVOICES;`
- Notifications (booking confirmations, vaccination reminders) are printed in the terminal **and** written to the file `notifications.txt`.

### Common problems
| Problem | Fix |
|---|---|
| `Port 8080 was already in use` | Another program uses 8080 (maybe PawCare is already running). Close it, or add `server.port=8081` to `src/main/resources/application.properties` and open http://localhost:8081 |
| `release version 21 not supported` | Your Java is too old. Install JDK 21 and make sure `java -version` shows it |
| Strange database error after changing an entity | Stop the app, delete the `data` folder, start again |

---

## 2. Run the tests

```bash
./mvnw test                   # Windows: mvnw.cmd test
```
- Coverage report afterwards: open `target/site/jacoco/index.html` in the browser.
- The tests use their own empty in-memory database (`src/test/resources/application.properties`), so they never touch your demo data.

---

## 3. Demo script for the video (what the professor asked for)

### Use case 1 – the client (someone from outside)
1. Open http://localhost:8080 → **Create account** → fill in the form → you land in the owner portal.
2. **Error handling:** log out, try **Create account** again with the **same username** → red message *"The username '…' is already registered. Please log in instead."* (no second account is created).
3. **Error handling:** log in with a **wrong password** → *"Wrong username or password"*.
4. Log in as `laura` / `laura123`.
5. **My pets** → register a new pet. Try the microchip `985112000111222` → *"A pet with microchip number … is already registered"*.
6. **Appointments** → book a consultation. Book the **same vet at the same time** again → *"… already has an appointment …"*. Try a date in the past → rejected.
7. **Visits & records** → Mia's visit cost 230 € but the estimate was 150 € (more than +10 %) → press **Approve**.
8. **Invoices** → pay part of Bruno's invoice. Try to pay **more than the open balance** → rejected.

### Use case 2 – the clinic (administrator)
1. Log in as `admin` / `admin123` → **Overview** shows the numbers of the clinic.
2. **Appointments** → **Start visit** for Bruno (enter an estimated cost).
3. **Visits & treatments** → **+ Add treatment record** (choose consultation / vaccination / surgery / grooming) → **Complete** → **Finish visit** → **Create invoice**.
   - Try **Create invoice** on a visit that waits for the owner's approval → rejected.
4. **Invoices & payments** → record a cash payment at the desk.
5. **Owners & pets** → **Lock** Bruno's record, change his **weight**. Log in as `drbrown` in a second (private) browser window → changing Bruno's weight is refused because the record is locked.
6. **Audit log** → shows the weight change: old value, new value, who and when (**"all changes are recorded in the data"**). Also open the H2 console and run `SELECT * FROM AUDIT_ENTRIES;`.
7. **Vaccinations** → **Send reminders now** → see the messages in the terminal and in `notifications.txt`.
8. **Staff payouts** → vets earn 30 % of each service, groomers 15 € per service.
9. Log in as `sam` (groomer) → **Visits & treatments** hides the medical records.

### Show the tests (3+ examples of exception handling)
Run them in IntelliJ (right-click the `src/test/java` folder → *Run 'All Tests'*) or with `./mvnw test`. Good examples to show:

| Test | What it proves |
|---|---|
| `AuthServiceTest.registeringTheSameUsernameTwice_isRejected` | a registered user cannot register again (`DuplicateEntryException`) |
| `AuthServiceTest.login_withAWrongPassword_isRejected` | wrong password is refused (`LoginFailedException`) |
| `AuthControllerTest.registeringTwice_returns409WithAClearMessage` | the website gets status 409 and a readable message, not a crash |
| `AppointmentServiceTest.bookingTheSameVetTwiceAtTheSameTime_isRejected` | no double booking (`BookingConflictException`) |
| `VisitAndBillingFlowTest.costMoreThanTenPercentAboveEstimate_needsTheOwnersApproval` | the +10 % approval rule |
| `InvoiceTest.payingMoreThanTheBalance_isRejected` | overpayment is refused |
| `PetServiceTest.aLockedRecord_cannotBeChangedByAnotherStaffMember` | record lock (`RecordLockedException`) |

---

## 4. Where the object-oriented principles are

| Principle | Where to show it |
|---|---|
| **Encapsulation** | every entity in `model/` has `private` fields; they only change through methods that check the data (`Pet.updateWeight`, `Invoice.addPayment`, `Appointment.cancel`). Lists are returned read-only (`Collections.unmodifiableList`) |
| **Inheritance (`extends`)** | `ConsultationRecord`, `VaccinationRecord`, `SurgeryRecord`, `GroomingRecord` **extend** the abstract class `TreatmentRecord`. All our exceptions **extend** `PawCareException` |
| **Abstraction** | `TreatmentRecord` is `abstract` with abstract methods `getRecordType()` and `isMedical()`; it can never be created on its own |
| **Interfaces (`implements`)** | `PayoutRule` ← `PercentageRule`, `FixedFeePerServiceRule`; `NotificationSender` ← `ConsoleSender`, `FileSender`; repositories extend Spring's `JpaRepository` |
| **Polymorphism** | `PayoutService.calculate` calls `rule.calculate(record)` without knowing which rule it has; `NotificationService` loops over all senders and calls `send(...)`; `VisitService.visibleRecords` asks `record.isMedical()` and each subclass answers for itself |
| **Composition** | an `Invoice` owns its `InvoiceLine`s and `Payment`s (they are only created through `invoice.addLine` / `invoice.addPayment`); a `Visit` contains its `TreatmentRecord`s |

---

## 5. Architecture

```
browser (HTML + CSS + JavaScript in src/main/resources/static)
   │  fetch("/api/...")  JSON
   ▼
controller  →  service  →  repository  →  H2 database (file in ./data)
   │              │
   │              └── model (entities = the class diagram)
   └── exception (GlobalExceptionHandler turns every exception into a JSON error)
```

| Package | What is inside |
|---|---|
| `model` | the classes of the class diagram (entities, enums, `PayoutRule` and its two rules) + `UserAccount` for the login |
| `repository` | one interface per entity; Spring writes the database code from the method names |
| `service` | all business rules (booking, +10 % approval, invoices, locks, payouts, reminders) |
| `controller` | the URLs the website calls: `AuthController`, `ClientController`, `Admin…Controller`s; `SessionHelper` remembers who is logged in |
| `dto` | small `record` classes: what a form sends (`…Form`) and what a page shows (`…View`) |
| `exception` | `PawCareException` and its subclasses, each with its HTTP status |
| `notification` | `NotificationSender` interface + `ConsoleSender` + `FileSender` |
| `config` | `DemoDataLoader` fills an empty database with demo data |

Class diagram: `docs/diagrams/class-diagram-domain.png` (source `.mmd`).

### Error format
Every error returns `{ "timestamp", "status", "error", "message", "path" }` and never a stack trace. The website shows `message` in a red box.

| Exception | Status | Example |
|---|---|---|
| `InvalidInputException` | 400 | blank name, negative amount, appointment in the past, paying too much |
| `LoginFailedException` | 401 | wrong password, not logged in |
| `UnauthorizedActionException` | 403 | client opens a staff page, groomer opens a medical record |
| `NotFoundException`, `OwnerNotFoundException`, `PetNotFoundException` | 404 | unknown id |
| `DuplicateEntryException` | 409 | username / email / microchip already registered, second invoice |
| `BookingConflictException` | 409 | vet or room already booked |
| `RecordLockedException` | 423 | pet record locked by another staff member |

To add a new business error: extend `PawCareException` and pass the HTTP status; the handler needs no change.

### Main business rules
- A visit's final cost = sum of its completed records. If it is **more than 10 % above the estimate** or **above the owner's budget limit**, the visit becomes `PENDING_APPROVAL` and cannot be invoiced until the owner approves it in the portal.
- A visit is invoiced only once; one invoice line per completed record. Payments can never be more than the open balance.
- No overlapping appointments for the same staff member or the same room; grooming only with a groomer, everything else only with a vet.
- Groomers never see or create medical records (consultation, vaccination, surgery).
- A locked pet record can only be changed by the staff member holding the lock (lock lasts 15 minutes). Every weight change and vaccination dose is written to the audit log.
- Staff payouts count only completed records of approved visits.

---

## 6. Who built what

| Area | Owner | Main classes |
|---|---|---|
| Core data | Karoline | Owner, Pet, StaffMember, Visit, TreatmentRecord + 4 subtypes, exceptions; OwnerService, StaffService |
| Daily operations | Coralie | Appointment, VaccinationSchedule, RecordLock, AuditEntry, NotificationSender + 2 senders; PetService, AppointmentService, VisitService, VaccinationService, LockService, AuditService |
| Finance | Nathalie | Invoice, InvoiceLine, Payment, PayoutRule + 2 rules; BillingService, PayoutService |
| Login, website, integration | Keira | UserAccount, AuthService, controllers, SessionHelper, DemoDataLoader, the whole website (`static/`), README |

## 7. AI usage
See `AI_USAGE_LOG.md`. Every AI-assisted piece is logged there.
