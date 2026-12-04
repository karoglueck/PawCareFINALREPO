// Clinic portal: everything a logged-in staff member can do.

let currentUser = null;
let allStaff = [];
let allPets = [];
let recordVisitId = null;

function onShow(section) {
    if (section === "overview") { run(loadOverview); }
    if (section === "appointments") { run(loadAppointments); }
    if (section === "visits") { run(loadVisits); }
    if (section === "pets") { run(loadPetsAndOwners); }
    if (section === "vaccinations") { run(loadVaccinations); }
    if (section === "billing") { run(loadInvoices); }
    if (section === "payouts") { run(loadPayouts); }
    if (section === "audit") { run(loadAudit); }
}

/** Loads staff and pets once; many forms need them in their drop-down lists. */
async function loadLists() {
    allStaff = await api("GET", "/api/admin/staff");
    allPets = await api("GET", "/api/admin/pets");
    const petOptions = options(allPets, function (p) { return p.id; },
        function (p) { return p.name + " – " + p.ownerName + " (" + p.code + ")"; }, "Choose a pet");
    document.querySelectorAll(".pet-select").forEach(function (select) { select.innerHTML = petOptions; });
    const treating = allStaff.filter(function (s) { return s.role === "VETERINARIAN" || s.role === "GROOMER"; });
    const staffOptions = options(treating, function (s) { return s.id; },
        function (s) { return s.name + " (" + s.role.toLowerCase() + ")"; });
    document.getElementById("appt-staff").innerHTML = staffOptions;
    document.getElementById("record-staff").innerHTML = staffOptions;
}

// ---------------- OVERVIEW ----------------

async function loadOverview() {
    const d = await api("GET", "/api/admin/dashboard");
    document.getElementById("today-text").textContent = "Today is " +
        new Date().toLocaleDateString("en-GB", { weekday: "long", day: "numeric", month: "long", year: "numeric" }) + ".";
    document.getElementById("admin-stats").innerHTML =
        stat("Owners", d.owners) + stat("Pets", d.pets) + stat("Booked appointments", d.bookedAppointments) +
        stat("Open visits", d.openVisits) + stat("Waiting for owner approval", d.visitsWaitingForApproval) +
        stat("Open balance", money(d.openBalance));

    const appointments = await api("GET", "/api/admin/appointments");
    const booked = appointments.filter(function (a) { return a.status === "BOOKED"; }).slice(0, 6);
    let html = booked.length === 0 ? '<p class="empty">No upcoming appointments.</p>' :
        "<table><thead><tr><th>When</th><th>Pet</th><th>Type</th><th>With</th></tr></thead><tbody>";
    booked.forEach(function (a) {
        html += "<tr><td>" + formatDateTime(a.start) + "</td><td>" + escapeHtml(a.petName) + "</td><td>" +
            escapeHtml(a.type) + "</td><td>" + escapeHtml(a.staffName) + "</td></tr>";
    });
    document.getElementById("overview-appointments").innerHTML = html + (booked.length ? "</tbody></table>" : "");

    let staffHtml = "<table><thead><tr><th>Name</th><th>Role</th></tr></thead><tbody>";
    allStaff.forEach(function (s) {
        staffHtml += "<tr><td>" + escapeHtml(s.name) + '</td><td><span class="badge teal">' +
            escapeHtml(s.role.toLowerCase()) + "</span></td></tr>";
    });
    document.getElementById("staff-table").innerHTML = staffHtml + "</tbody></table>";
}

function stat(label, value) {
    return '<div class="stat"><div class="label">' + escapeHtml(label) + '</div><div class="value">' +
        escapeHtml(value) + "</div></div>";
}

// ---------------- APPOINTMENTS ----------------

async function loadAppointments() {
    const list = await api("GET", "/api/admin/appointments");
    const box = document.getElementById("appointment-table");
    if (list.length === 0) {
        box.innerHTML = '<p class="empty">No appointments.</p>';
        return;
    }
    let html = "<table><thead><tr><th>When</th><th>Pet</th><th>Owner</th><th>Type</th><th>With</th><th>Room</th>" +
        "<th>Status</th><th></th></tr></thead><tbody>";
    list.forEach(function (a) {
        let buttons = "";
        if (a.status === "BOOKED") {
            buttons = '<div class="actions"><button class="btn btn-primary btn-sm" onclick="startVisit(' + a.id + ", '" +
                escapeHtml(a.petName) + "')\">Start visit</button>" +
                '<button class="btn btn-danger btn-sm" onclick="cancelAppointment(' + a.id + ')">Cancel</button></div>';
        } else if (a.visitId) {
            buttons = '<span class="muted small">Visit #' + a.visitId + "</span>";
        }
        html += "<tr><td>" + formatDateTime(a.start) + '<br><span class="muted small">' + a.durationMinutes + " min</span></td>" +
            "<td>" + escapeHtml(a.petName) + "</td><td>" + escapeHtml(a.ownerName) + "</td><td>" + escapeHtml(a.type) +
            "</td><td>" + escapeHtml(a.staffName) + "</td><td>" + escapeHtml(a.room) + "</td><td>" + statusBadge(a.status) +
            "</td><td>" + buttons + "</td></tr>";
    });
    box.innerHTML = html + "</tbody></table>";
}

function startVisit(appointmentId, petName) {
    askValue("Start visit for " + petName, "Enter the estimated cost you told the owner. If the final cost is more " +
        "than 10% higher, the owner must approve it.", "Estimated cost (€)", 100, function (value) {
        run(async function () {
            await api("POST", "/api/admin/appointments/" + appointmentId + "/start", { value: value });
            showSection("visits", onShow);
        }, "Visit opened");
    });
}

function cancelAppointment(id) {
    run(async function () {
        await api("POST", "/api/admin/appointments/" + id + "/cancel");
        await loadAppointments();
    }, "Appointment cancelled and owner notified");
}

document.getElementById("appointment-form").addEventListener("submit", function (event) {
    event.preventDefault();
    const form = event.target;
    run(async function () {
        await api("POST", "/api/admin/appointments", formToObject(form));
        await loadAppointments();
    }, "Appointment booked");
});

// ---------------- VISITS ----------------

async function loadVisits() {
    const visits = await api("GET", "/api/admin/visits");
    document.getElementById("groomer-note").innerHTML = currentUser.staffRole === "GROOMER"
        ? '<div class="alert info">You are logged in as a groomer: medical records (consultations, vaccinations, ' +
          "surgeries) are hidden from you.</div>" : "";
    const box = document.getElementById("visit-list");
    if (visits.length === 0) {
        box.innerHTML = '<div class="card empty">No visits yet. Start one from the Appointments page.</div>';
        return;
    }
    let html = "";
    visits.forEach(function (v) {
        const css = v.status === "PENDING_APPROVAL" ? "pending" : (v.status === "APPROVED" ? "approved" : "");
        html += '<div class="card visit ' + css + '"><div class="card-head"><h2>Visit #' + v.id + " · " +
            escapeHtml(v.petName) + ' <span class="muted small">(' + escapeHtml(v.ownerName) + ", " +
            formatDate(v.visitDate) + ")</span></h2>" + statusBadge(v.status) + "</div>" +
            '<div class="money-row"><span>Estimate: <b>' + money(v.estimatedCost) + "</b></span>" +
            "<span>Final cost: <b>" + money(v.finalCost) + "</b></span>" +
            "<span>Owner budget: <b>" + money(v.ownerBudget) + "</b></span></div>" +
            recordTable(v) + '<div class="actions" style="margin-top: .9rem">' + visitButtons(v) + "</div></div>";
    });
    box.innerHTML = html;
}

function visitButtons(v) {
    if (v.status === "OPEN") {
        return '<button class="btn btn-outline" onclick="openRecordDialog(' + v.id + ", '" + escapeHtml(v.petName) +
            "')\">+ Add treatment record</button>" +
            '<button class="btn btn-blue" onclick="finishVisit(' + v.id + ')">Finish visit</button>';
    }
    if (v.status === "PENDING_APPROVAL") {
        return '<span class="badge warn">Waiting for the owner to approve the final cost online</span>' +
            '<button class="btn btn-outline btn-sm" onclick="createInvoice(' + v.id + ')">Try to create invoice</button>';
    }
    if (v.invoiceId) {
        return '<span class="badge ok">Invoice #' + v.invoiceId + " created</span>";
    }
    return '<button class="btn btn-primary" onclick="createInvoice(' + v.id + ')">Create invoice</button>';
}

function recordTable(v) {
    if (v.records.length === 0) {
        return '<p class="empty">No treatment records yet.</p>';
    }
    let html = '<div class="table-wrap"><table><thead><tr><th>Type</th><th>Service</th><th>Details</th><th>By</th>' +
        '<th class="num">Cost</th><th>Status</th><th></th></tr></thead><tbody>';
    v.records.forEach(function (r) {
        let buttons = "";
        if (v.status === "OPEN" && r.status === "PLANNED") {
            buttons = '<div class="actions"><button class="btn btn-primary btn-sm" onclick="recordAction(' + r.id +
                ", 'complete')\">Complete</button>" +
                '<button class="btn btn-danger btn-sm" onclick="recordAction(' + r.id + ", 'cancel')\">Cancel</button></div>";
        }
        html += '<tr><td><span class="badge ' + (r.medical ? "" : "teal") + '">' + escapeHtml(r.type.toLowerCase()) +
            "</span></td><td>" + escapeHtml(r.service) + '</td><td class="small">' + escapeHtml(r.details) + "</td><td>" +
            escapeHtml(r.performedBy) + '</td><td class="num">' + money(r.cost) + "</td><td>" + statusBadge(r.status) +
            "</td><td>" + buttons + "</td></tr>";
    });
    return html + "</tbody></table></div>";
}

function recordAction(recordId, action) {
    run(async function () {
        await api("POST", "/api/admin/records/" + recordId + "/" + action);
        await loadVisits();
    }, action === "complete" ? "Record completed" : "Record cancelled");
}

function finishVisit(visitId) {
    run(async function () {
        const visit = await api("POST", "/api/admin/visits/" + visitId + "/finish");
        await loadVisits();
        if (visit.status === "PENDING_APPROVAL") {
            toast("Final cost " + money(visit.finalCost) + " is above the estimate + 10% or the owner's budget. " +
                "The owner was notified and must approve it.", "ok");
        }
    }, "Visit finished");
}

function createInvoice(visitId) {
    run(async function () {
        await api("POST", "/api/admin/visits/" + visitId + "/invoice");
        await loadVisits();
    }, "Invoice created");
}

// ----- the "add record" dialog -----

function openRecordDialog(visitId, petName) {
    recordVisitId = visitId;
    document.getElementById("record-dialog-visit").textContent = "Visit #" + visitId + " · " + petName;
    document.getElementById("record-form").reset();
    showTypeFields();
    document.getElementById("record-dialog").showModal();
}

/** Shows only the input fields of the chosen record type. */
function showTypeFields() {
    const type = document.getElementById("record-type").value;
    document.querySelectorAll("#record-form .type-fields").forEach(function (box) {
        box.classList.toggle("hidden", box.dataset.type !== type);
    });
}

document.getElementById("record-type").addEventListener("change", showTypeFields);

document.getElementById("record-dialog").addEventListener("close", function () {
    const dialog = document.getElementById("record-dialog");
    if (dialog.returnValue !== "ok") {
        return;
    }
    const data = formToObject(document.getElementById("record-form"));
    run(async function () {
        await api("POST", "/api/admin/visits/" + recordVisitId + "/records", data);
        await loadVisits();
    }, "Treatment record added");
});

// ---------------- OWNERS & PETS ----------------

async function loadPetsAndOwners() {
    await loadLists();
    let html = "<table><thead><tr><th>Code</th><th>Pet</th><th>Owner</th><th>Born</th><th class=\"num\">Weight</th>" +
        "<th>Microchip</th><th>Record</th><th></th></tr></thead><tbody>";
    allPets.forEach(function (p) {
        const mine = p.lockedBy === currentUser.displayName;
        let lockCell = '<span class="badge ok">free</span>';
        if (p.lockedBy) {
            lockCell = '<span class="badge ' + (mine ? "teal" : "danger") + '">locked by ' + escapeHtml(p.lockedBy) + "</span>";
        }
        const lockButton = p.lockedBy
            ? '<button class="btn btn-outline btn-sm" onclick="petAction(' + p.id + ", 'unlock')\">Unlock</button>"
            : '<button class="btn btn-outline btn-sm" onclick="petAction(' + p.id + ", 'lock')\">Lock</button>";
        html += "<tr><td>" + escapeHtml(p.code) + "</td><td><b>" + escapeHtml(p.name) + '</b><br><span class="muted small">' +
            escapeHtml(p.species.toLowerCase()) + (p.breed ? ", " + escapeHtml(p.breed) : "") + "</span></td><td>" +
            escapeHtml(p.ownerName) + "</td><td>" + formatDate(p.birthDate) + '</td><td class="num">' + p.weightKg +
            " kg</td><td>" + escapeHtml(p.microchipNumber || "–") + "</td><td>" + lockCell + '</td><td><div class="actions">' +
            lockButton + '<button class="btn btn-primary btn-sm" onclick="changeWeight(' + p.id + ", '" + escapeHtml(p.name) +
            "', " + p.weightKg + ')">Weight</button></div></td></tr>';
    });
    document.getElementById("pet-table").innerHTML = html + "</tbody></table>";

    const owners = await api("GET", "/api/admin/owners");
    let ownerHtml = "<table><thead><tr><th>Code</th><th>Name</th><th>Contact</th><th class=\"num\">Budget</th>" +
        "<th class=\"num\">Pets</th></tr></thead><tbody>";
    owners.forEach(function (o) {
        ownerHtml += "<tr><td>" + escapeHtml(o.code) + "</td><td>" + escapeHtml(o.name) + '</td><td class="small">' +
            escapeHtml(o.email) + "<br>" + escapeHtml(o.phone || "") + '</td><td class="num">' + money(o.budgetLimit) +
            '</td><td class="num">' + o.numberOfPets + "</td></tr>";
    });
    document.getElementById("owner-table").innerHTML = ownerHtml + "</tbody></table>";
    document.getElementById("pet-owner").innerHTML = options(owners, function (o) { return o.id; },
        function (o) { return o.name + " (" + o.code + ")"; }, "Choose an owner");
}

function petAction(petId, action) {
    run(async function () {
        await api("POST", "/api/admin/pets/" + petId + "/" + action);
        await loadPetsAndOwners();
    }, action === "lock" ? "Record locked for 15 minutes" : "Record unlocked");
}

function changeWeight(petId, petName, currentWeight) {
    askValue("Update weight of " + petName, "The change is written to the audit log.", "New weight (kg)",
        currentWeight, function (value) {
            run(async function () {
                await api("PUT", "/api/admin/pets/" + petId + "/weight", { value: value });
                await loadPetsAndOwners();
            }, "Weight updated");
        });
}

document.getElementById("pet-form").addEventListener("submit", function (event) {
    event.preventDefault();
    const form = event.target;
    run(async function () {
        await api("POST", "/api/admin/pets", formToObject(form));
        form.reset();
        await loadPetsAndOwners();
    }, "Pet registered");
});

// ---------------- VACCINATIONS ----------------

async function loadVaccinations() {
    const list = await api("GET", "/api/admin/vaccinations");
    let html = "<table><thead><tr><th>Pet</th><th>Owner</th><th>Vaccine</th><th>Doses given</th><th>Every</th>" +
        "<th>Next due</th><th></th></tr></thead><tbody>";
    if (list.length === 0) {
        html += '<tr><td colspan="7" class="empty">No schedules yet.</td></tr>';
    }
    list.forEach(function (s) {
        html += "<tr><td>" + escapeHtml(s.petName) + "</td><td>" + escapeHtml(s.ownerName) + "</td><td>" +
            escapeHtml(s.vaccineType) + "</td><td>" + s.dosesGiven + "</td><td>" + s.daysBetweenDoses + " days</td><td>" +
            formatDate(s.nextDueDate) + (s.dueSoon ? ' <span class="badge warn">due soon</span>' : "") + "</td>" +
            '<td><button class="btn btn-primary btn-sm" onclick="recordDose(' + s.id + ')">Dose given today</button></td></tr>';
    });
    document.getElementById("vaccination-table").innerHTML = html + "</tbody></table>";
}

function recordDose(scheduleId) {
    run(async function () {
        await api("POST", "/api/admin/vaccinations/" + scheduleId + "/dose");
        await loadVaccinations();
    }, "Dose recorded and next due date moved forward");
}

function sendReminders() {
    run(async function () {
        const answer = await api("POST", "/api/admin/vaccinations/reminders");
        toast(answer.sent + " reminder(s) sent. See the terminal and the file notifications.txt.", "ok");
    });
}

document.getElementById("schedule-form").addEventListener("submit", function (event) {
    event.preventDefault();
    const form = event.target;
    run(async function () {
        await api("POST", "/api/admin/vaccinations", formToObject(form));
        form.reset();
        await loadVaccinations();
    }, "Schedule created");
});

// ---------------- BILLING ----------------

async function loadInvoices() {
    const list = await api("GET", "/api/admin/invoices");
    let html = "<table><thead><tr><th>#</th><th>Issued</th><th>Owner</th><th>Pet</th><th>Lines</th>" +
        '<th class="num">Total</th><th class="num">Paid</th><th class="num">Open</th><th>Status</th><th></th></tr></thead><tbody>';
    if (list.length === 0) {
        html += '<tr><td colspan="10" class="empty">No invoices yet. Create one from a finished visit.</td></tr>';
    }
    list.forEach(function (inv) {
        let lines = "";
        inv.lines.forEach(function (l) { lines += escapeHtml(l.description) + " – " + money(l.amount) + "<br>"; });
        html += "<tr><td>" + inv.id + "</td><td>" + formatDate(inv.issuedOn) + "</td><td>" + escapeHtml(inv.ownerName) +
            "</td><td>" + escapeHtml(inv.petName) + '</td><td class="small">' + lines + '</td><td class="num">' +
            money(inv.total) + '</td><td class="num">' + money(inv.amountPaid) + '</td><td class="num">' + money(inv.balance) +
            "</td><td>" + statusBadge(inv.paid ? "PAID" : "UNPAID") + "</td><td>" +
            (inv.paid ? "" : '<button class="btn btn-primary btn-sm" onclick="recordPayment(' + inv.id + ", " + inv.balance +
                ')">Record payment</button>') + "</td></tr>";
    });
    document.getElementById("invoice-table").innerHTML = html + "</tbody></table>";
}

function recordPayment(invoiceId, balance) {
    askValue("Payment for invoice #" + invoiceId, "Open balance: " + money(balance) + ". Paying more is not possible.",
        "Amount received at the desk (€)", balance, function (value) {
            run(async function () {
                await api("POST", "/api/admin/invoices/" + invoiceId + "/pay", { amount: value, method: "CASH" });
                await loadInvoices();
            }, "Payment recorded");
        });
}

// ---------------- PAYOUTS ----------------

async function loadPayouts() {
    const list = await api("GET", "/api/admin/payouts");
    let html = "<table><thead><tr><th>Staff member</th><th>Role</th><th>Rule</th>" +
        '<th class="num">Completed services</th><th class="num">Payout</th></tr></thead><tbody>';
    list.forEach(function (p) {
        html += "<tr><td>" + escapeHtml(p.staffName) + '</td><td><span class="badge teal">' + escapeHtml(p.role.toLowerCase()) +
            "</span></td><td>" + escapeHtml(p.rule) + '</td><td class="num">' + p.completedRecords + '</td><td class="num"><b>' +
            money(p.amount) + "</b></td></tr>";
    });
    document.getElementById("payout-table").innerHTML = html + "</tbody></table>";
}

// ---------------- AUDIT ----------------

async function loadAudit() {
    const list = await api("GET", "/api/admin/audit");
    let html = "<table><thead><tr><th>When</th><th>Pet</th><th>Field</th><th>Old value</th><th>New value</th>" +
        "<th>Changed by</th></tr></thead><tbody>";
    if (list.length === 0) {
        html += '<tr><td colspan="6" class="empty">No changes yet. Update a pet\'s weight or record a vaccination dose.</td></tr>';
    }
    list.forEach(function (e) {
        html += "<tr><td>" + formatDateTime(e.changedAt) + "</td><td>" + escapeHtml(e.petName) + "</td><td>" +
            escapeHtml(e.field) + "</td><td>" + escapeHtml(e.oldValue) + "</td><td><b>" + escapeHtml(e.newValue) +
            "</b></td><td>" + escapeHtml(e.changedBy) + "</td></tr>";
    });
    document.getElementById("audit-table").innerHTML = html + "</tbody></table>";
}

// ---------------- START ----------------

requireLogin("ADMIN").then(async function (user) {
    if (user) {
        currentUser = user;
        setupNavigation(onShow);
        await run(loadLists);
        showSection("overview", onShow);
    }
});
