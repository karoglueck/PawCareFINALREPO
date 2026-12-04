// Owner portal: everything a logged-in pet owner can do.

let myPets = [];
let bookableStaff = [];

/** Called every time a section of the sidebar is opened: loads fresh data from the back end. */
function onShow(section) {
    if (section === "overview") { run(loadOverview); }
    if (section === "pets") { run(loadPets); }
    if (section === "appointments") { run(loadAppointments); }
    if (section === "visits") { run(loadVisits); }
    if (section === "invoices") { run(loadInvoices); }
    if (section === "vaccinations") { run(loadVaccinations); }
    if (section === "profile") { run(loadProfile); }
}

// ---------------- OVERVIEW ----------------

async function loadOverview() {
    const profile = await api("GET", "/api/client/profile");
    const appointments = await api("GET", "/api/client/appointments");
    const visits = await api("GET", "/api/client/visits");
    const invoices = await api("GET", "/api/client/invoices");

    document.getElementById("welcome-title").textContent = "Welcome, " + profile.name;

    const upcoming = appointments.filter(function (a) { return a.status === "BOOKED"; });
    const pending = visits.filter(function (v) { return v.status === "PENDING_APPROVAL"; });
    let openBalance = 0;
    invoices.forEach(function (i) { openBalance += Number(i.balance); });

    document.getElementById("approval-alert").innerHTML = pending.length === 0 ? "" :
        '<div class="alert warn"><b>Action needed:</b> ' + pending.length +
        ' visit cost(s) are above the estimate or your budget and wait for your approval. ' +
        '<a href="#" onclick="showSection(\'visits\', onShow); return false;">Review now</a></div>';

    document.getElementById("client-stats").innerHTML =
        stat("Registered pets", profile.numberOfPets) +
        stat("Upcoming appointments", upcoming.length) +
        stat("Open balance", money(openBalance)) +
        stat("Budget limit", money(profile.budgetLimit));

    document.getElementById("overview-appointments").innerHTML = appointmentTable(upcoming, false);
}

function stat(label, value) {
    return '<div class="stat"><div class="label">' + escapeHtml(label) + '</div><div class="value">' +
        escapeHtml(value) + "</div></div>";
}

// ---------------- PETS ----------------

async function loadPets() {
    myPets = await api("GET", "/api/client/pets");
    const box = document.getElementById("pet-cards");
    if (myPets.length === 0) {
        box.innerHTML = '<div class="card empty">No pets yet. Register your first pet below.</div>';
        return;
    }
    let html = "";
    myPets.forEach(function (pet) {
        html += '<div class="card pet-card"><div class="pet-icon">' + escapeHtml(pet.name.charAt(0)) + "</div><div>" +
            "<h3>" + escapeHtml(pet.name) + ' <span class="badge teal">' + escapeHtml(pet.species.toLowerCase()) + "</span></h3>" +
            '<dl class="kv"><dt>Code</dt><dd>' + escapeHtml(pet.code) + "</dd>" +
            "<dt>Breed</dt><dd>" + escapeHtml(pet.breed || "–") + "</dd>" +
            "<dt>Born</dt><dd>" + formatDate(pet.birthDate) + "</dd>" +
            "<dt>Weight</dt><dd>" + escapeHtml(pet.weightKg) + " kg</dd>" +
            "<dt>Microchip</dt><dd>" + escapeHtml(pet.microchipNumber || "–") + "</dd></dl></div></div>";
    });
    box.innerHTML = html;
}

document.getElementById("pet-form").addEventListener("submit", function (event) {
    event.preventDefault();
    const form = event.target;
    run(async function () {
        await api("POST", "/api/client/pets", formToObject(form));
        form.reset();
        await loadPets();
    }, "Pet registered");
});

// ---------------- APPOINTMENTS ----------------

async function loadAppointments() {
    myPets = await api("GET", "/api/client/pets");
    bookableStaff = await api("GET", "/api/client/staff");
    document.getElementById("appt-pet").innerHTML =
        options(myPets, function (p) { return p.id; }, function (p) { return p.name + " (" + p.species.toLowerCase() + ")"; }, "Choose a pet");
    fillStaffForType();
    const appointments = await api("GET", "/api/client/appointments");
    document.getElementById("appointment-table").innerHTML = appointmentTable(appointments, true);
}

/** Grooming is done by groomers, everything else by vets. */
function fillStaffForType() {
    const type = document.getElementById("appt-type").value;
    const wantedRole = type === "Grooming" ? "GROOMER" : "VETERINARIAN";
    const fitting = bookableStaff.filter(function (s) { return s.role === wantedRole; });
    document.getElementById("appt-staff").innerHTML =
        options(fitting, function (s) { return s.id; }, function (s) { return s.name; });
}

document.getElementById("appt-type").addEventListener("change", fillStaffForType);

document.getElementById("appointment-form").addEventListener("submit", function (event) {
    event.preventDefault();
    const form = event.target;
    run(async function () {
        await api("POST", "/api/client/appointments", formToObject(form));
        form.reset();
        await loadAppointments();
    }, "Appointment booked. A confirmation was sent to your email.");
});

function appointmentTable(list, withActions) {
    if (list.length === 0) {
        return '<p class="empty">No appointments.</p>';
    }
    let html = "<table><thead><tr><th>Date</th><th>Pet</th><th>Type</th><th>With</th><th>Room</th><th>Status</th>" +
        (withActions ? "<th></th>" : "") + "</tr></thead><tbody>";
    list.forEach(function (a) {
        html += "<tr><td>" + formatDateTime(a.start) + '<br><span class="muted small">' + a.durationMinutes + " min</span></td>" +
            "<td>" + escapeHtml(a.petName) + "</td><td>" + escapeHtml(a.type) + "</td><td>" + escapeHtml(a.staffName) + "</td>" +
            "<td>" + escapeHtml(a.room) + "</td><td>" + statusBadge(a.status) + "</td>";
        if (withActions) {
            html += "<td>" + (a.status === "BOOKED"
                ? '<button class="btn btn-danger btn-sm" onclick="cancelAppointment(' + a.id + ')">Cancel</button>' : "") + "</td>";
        }
        html += "</tr>";
    });
    return html + "</tbody></table>";
}

function cancelAppointment(id) {
    run(async function () {
        await api("POST", "/api/client/appointments/" + id + "/cancel");
        await loadAppointments();
    }, "Appointment cancelled");
}

// ---------------- VISITS ----------------

async function loadVisits() {
    const visits = await api("GET", "/api/client/visits");
    const box = document.getElementById("visit-list");
    if (visits.length === 0) {
        box.innerHTML = '<div class="card empty">No visits yet.</div>';
        return;
    }
    let html = "";
    visits.forEach(function (v) {
        const css = v.status === "PENDING_APPROVAL" ? "pending" : (v.status === "APPROVED" ? "approved" : "");
        html += '<div class="card visit ' + css + '"><div class="card-head"><h2>' + escapeHtml(v.petName) +
            ' <span class="muted small">· visit on ' + formatDate(v.visitDate) + "</span></h2>" + statusBadge(v.status) + "</div>" +
            '<div class="money-row"><span>Estimate: <b>' + money(v.estimatedCost) + "</b></span>" +
            "<span>Final cost: <b>" + money(v.finalCost) + "</b></span>" +
            "<span>Your budget: <b>" + money(v.ownerBudget) + "</b></span></div>";
        if (v.status === "PENDING_APPROVAL") {
            html += '<div class="alert warn">The final cost is more than 10% above the estimate or above your budget. ' +
                'The clinic needs your approval before it can send the invoice.<br><br>' +
                '<button class="btn btn-primary btn-sm" onclick="approveVisit(' + v.id + ')">Approve ' + money(v.finalCost) + "</button></div>";
        }
        html += recordTable(v.records) + "</div>";
    });
    box.innerHTML = html;
}

function recordTable(records) {
    if (records.length === 0) {
        return '<p class="empty">No treatments recorded yet.</p>';
    }
    let html = '<div class="table-wrap"><table><thead><tr><th>Type</th><th>Service</th><th>Details</th><th>By</th>' +
        '<th class="num">Cost</th><th>Status</th></tr></thead><tbody>';
    records.forEach(function (r) {
        html += '<tr><td><span class="badge ' + (r.medical ? "" : "teal") + '">' + escapeHtml(r.type.toLowerCase()) + "</span></td>" +
            "<td>" + escapeHtml(r.service) + '</td><td class="small">' + escapeHtml(r.details) + "</td>" +
            "<td>" + escapeHtml(r.performedBy) + '</td><td class="num">' + money(r.cost) + "</td><td>" + statusBadge(r.status) + "</td></tr>";
    });
    return html + "</tbody></table></div>";
}

function approveVisit(id) {
    run(async function () {
        await api("POST", "/api/client/visits/" + id + "/approve");
        await loadVisits();
    }, "Thank you! The cost is approved and the clinic can send the invoice.");
}

// ---------------- INVOICES ----------------

async function loadInvoices() {
    const invoices = await api("GET", "/api/client/invoices");
    const box = document.getElementById("invoice-list");
    if (invoices.length === 0) {
        box.innerHTML = '<div class="card empty">No invoices yet.</div>';
        return;
    }
    let html = "";
    invoices.forEach(function (inv) {
        html += '<div class="card"><div class="card-head"><h2>Invoice #' + inv.id + ' <span class="muted small">· ' +
            escapeHtml(inv.petName) + ", " + formatDate(inv.issuedOn) + "</span></h2>" +
            statusBadge(inv.paid ? "PAID" : "UNPAID") + "</div>" + invoiceLines(inv) +
            '<div class="card-head" style="margin: .9rem 0 0"><div class="money-row" style="margin:0">' +
            "<span>Total: <b>" + money(inv.total) + "</b></span><span>Paid: <b>" + money(inv.amountPaid) + "</b></span>" +
            "<span>Open: <b>" + money(inv.balance) + "</b></span></div>" +
            (inv.paid ? "" : '<button class="btn btn-primary" onclick="payInvoice(' + inv.id + ", " + inv.balance + ')">Pay by card</button>') +
            "</div></div>";
    });
    box.innerHTML = html;
}

function invoiceLines(inv) {
    let html = '<table><thead><tr><th>Description</th><th class="num">Amount</th></tr></thead><tbody>';
    inv.lines.forEach(function (l) {
        html += "<tr><td>" + escapeHtml(l.description) + '</td><td class="num">' + money(l.amount) + "</td></tr>";
    });
    inv.payments.forEach(function (p) {
        html += '<tr><td class="muted">Payment ' + formatDate(p.paidOn) + " (" + escapeHtml(p.method.toLowerCase()) +
            ')</td><td class="num muted">− ' + money(p.amount) + "</td></tr>";
    });
    return html + "</tbody></table>";
}

function payInvoice(id, balance) {
    askValue("Pay invoice #" + id, "Open balance: " + money(balance) + ". You can also pay only a part now.",
        "Amount (€)", balance, function (amount) {
            run(async function () {
                await api("POST", "/api/client/invoices/" + id + "/pay", { amount: amount, method: "CARD" });
                await loadInvoices();
            }, "Payment received. Thank you!");
        });
}

// ---------------- VACCINATIONS ----------------

async function loadVaccinations() {
    const list = await api("GET", "/api/client/vaccinations");
    const box = document.getElementById("vaccination-table");
    if (list.length === 0) {
        box.innerHTML = '<p class="empty">No vaccination schedules.</p>';
        return;
    }
    let html = "<table><thead><tr><th>Pet</th><th>Vaccine</th><th>Doses given</th><th>Every</th><th>Next due</th></tr></thead><tbody>";
    list.forEach(function (s) {
        html += "<tr><td>" + escapeHtml(s.petName) + "</td><td>" + escapeHtml(s.vaccineType) + "</td><td>" + s.dosesGiven +
            "</td><td>" + s.daysBetweenDoses + " days</td><td>" + formatDate(s.nextDueDate) +
            (s.dueSoon ? ' <span class="badge warn">due soon</span>' : "") + "</td></tr>";
    });
    box.innerHTML = html + "</tbody></table>";
}

// ---------------- PROFILE ----------------

async function loadProfile() {
    const p = await api("GET", "/api/client/profile");
    const form = document.getElementById("profile-form");
    document.getElementById("profile-code").value = p.code;
    form.elements["name"].value = p.name;
    form.elements["email"].value = p.email;
    form.elements["phone"].value = p.phone || "";
    form.elements["budgetLimit"].value = p.budgetLimit;
}

document.getElementById("profile-form").addEventListener("submit", function (event) {
    event.preventDefault();
    const form = event.target;
    run(async function () {
        await api("PUT", "/api/client/profile", formToObject(form));
        await loadProfile();
    }, "Profile saved");
});

// ---------------- START ----------------

requireLogin("CLIENT").then(function (user) {
    if (user) {
        setupNavigation(onShow);
        showSection("overview", onShow);
    }
});
