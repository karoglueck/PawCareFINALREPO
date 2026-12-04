// =========================================================
// Helpers used by every page of the PawCare website.
// =========================================================

/**
 * Calls our Java back end and returns the JSON answer.
 * If the back end answers with an error (status 400, 401, 404, 409 ...), we read its
 * { message } and throw it, so the page can show it in a red message box.
 */
async function api(method, url, body) {
    const options = { method: method, headers: {} };
    if (body !== undefined) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(body);
    }
    const response = await fetch(url, options);
    if (response.status === 204) {
        return null;
    }
    const text = await response.text();
    const data = text ? JSON.parse(text) : null;
    if (!response.ok) {
        const message = data && data.message ? data.message : "Something went wrong (" + response.status + ")";
        const error = new Error(message);
        error.status = response.status;
        throw error;
    }
    return data;
}

/** Shows a small message in the bottom-right corner. type = "ok" or "error". */
function toast(message, type) {
    let area = document.getElementById("toast-area");
    if (!area) {
        area = document.createElement("div");
        area.id = "toast-area";
        document.body.appendChild(area);
    }
    const box = document.createElement("div");
    box.className = "toast" + (type === "error" ? " error" : "");
    box.innerHTML = "<b>" + (type === "error" ? "Could not complete action" : "Done") + "</b>" + escapeHtml(message);
    area.appendChild(box);
    setTimeout(function () { box.remove(); }, type === "error" ? 6000 : 3500);
}

/** Runs an action and shows its error as a toast. Use it for every button click. */
async function run(action, successMessage) {
    try {
        await action();
        if (successMessage) {
            toast(successMessage, "ok");
        }
    } catch (error) {
        toast(error.message, "error");
        if (error.status === 401) {
            setTimeout(function () { window.location.href = "/index.html"; }, 1500);
        }
    }
}

/** Makes text safe to put inside HTML (no one can inject their own HTML through a pet name). */
function escapeHtml(value) {
    if (value === null || value === undefined) {
        return "";
    }
    return String(value)
        .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;").replace(/'/g, "&#39;");
}

function money(value) {
    if (value === null || value === undefined) {
        return "–";
    }
    return Number(value).toFixed(2) + " €";
}

function formatDate(value) {
    if (!value) {
        return "–";
    }
    const parts = String(value).substring(0, 10).split("-");
    return parts[2] + "." + parts[1] + "." + parts[0];
}

function formatDateTime(value) {
    if (!value) {
        return "–";
    }
    return formatDate(value) + ", " + String(value).substring(11, 16);
}

/** Coloured label for a status such as BOOKED, PENDING_APPROVAL or COMPLETED. */
function statusBadge(status) {
    const colours = {
        BOOKED: "teal", DONE: "ok", CANCELLED: "grey",
        OPEN: "teal", PENDING_APPROVAL: "warn", APPROVED: "ok",
        PLANNED: "", COMPLETED: "ok", PAID: "ok", UNPAID: "warn"
    };
    const label = String(status).replace("_", " ").toLowerCase();
    return '<span class="badge ' + (colours[status] || "") + '">' + escapeHtml(label) + "</span>";
}

/** Reads all inputs of a form into an object: { name: value }. Empty fields become null. */
function formToObject(form) {
    const result = {};
    const data = new FormData(form);
    data.forEach(function (value, key) {
        result[key] = value === "" ? null : value;
    });
    return result;
}

/**
 * Checks that someone with the right role is logged in, otherwise goes back to the login page.
 * Fills in the name in the top bar. Returns the user.
 */
async function requireLogin(expectedRole) {
    try {
        const user = await api("GET", "/api/auth/me");
        if (user.role !== expectedRole) {
            window.location.href = user.role === "ADMIN" ? "/admin.html" : "/client.html";
            return null;
        }
        document.getElementById("user-name").textContent = user.displayName;
        document.getElementById("user-role").textContent =
            user.staffRole ? user.staffRole.charAt(0) + user.staffRole.substring(1).toLowerCase() : "Pet owner";
        document.getElementById("user-avatar").textContent = user.displayName.replace("Dr. ", "").charAt(0);
        return user;
    } catch (error) {
        window.location.href = "/index.html";
        return null;
    }
}

async function logout() {
    await api("POST", "/api/auth/logout");
    window.location.href = "/index.html";
}

/** Sidebar navigation: shows one <section> and hides the others. */
function setupNavigation(onShow) {
    const buttons = document.querySelectorAll(".sidebar nav button[data-section]");
    buttons.forEach(function (button) {
        button.addEventListener("click", function () {
            showSection(button.dataset.section, onShow);
        });
    });
}

function showSection(name, onShow) {
    document.querySelectorAll(".sidebar nav button[data-section]").forEach(function (b) {
        b.classList.toggle("active", b.dataset.section === name);
    });
    document.querySelectorAll("main section[data-section]").forEach(function (s) {
        s.classList.toggle("hidden", s.dataset.section !== name);
    });
    const active = document.querySelector('.sidebar nav button[data-section="' + name + '"]');
    document.getElementById("page-title").textContent = active ? active.textContent.trim() : "";
    if (onShow) {
        onShow(name);
    }
}

/** Builds <option> elements for a <select>. */
function options(list, valueOf, labelOf, placeholder) {
    let html = placeholder ? '<option value="">' + escapeHtml(placeholder) + "</option>" : "";
    list.forEach(function (item) {
        html += '<option value="' + escapeHtml(valueOf(item)) + '">' + escapeHtml(labelOf(item)) + "</option>";
    });
    return html;
}

/** Opens a small dialog that asks for one value. Calls onOk(value) when the user confirms. */
function askValue(title, text, label, defaultValue, onOk) {
    let dialog = document.getElementById("ask-dialog");
    if (!dialog) {
        dialog = document.createElement("dialog");
        dialog.id = "ask-dialog";
        dialog.innerHTML =
            '<form method="dialog">' +
            '<h2 id="ask-title"></h2><p class="muted" id="ask-text"></p>' +
            '<div class="field"><label id="ask-label" for="ask-input"></label>' +
            '<input id="ask-input" type="number" step="0.01" min="0" required></div>' +
            '<div class="dialog-actions"><button class="btn btn-outline" value="cancel" formnovalidate>Cancel</button>' +
            '<button class="btn btn-primary" value="ok">Confirm</button></div></form>';
        document.body.appendChild(dialog);
    }
    document.getElementById("ask-title").textContent = title;
    document.getElementById("ask-text").textContent = text;
    document.getElementById("ask-label").textContent = label;
    const input = document.getElementById("ask-input");
    input.value = defaultValue;
    dialog.onclose = function () {
        if (dialog.returnValue === "ok") {
            onOk(input.value);
        }
    };
    dialog.showModal();
}

const PAW_SVG =
    '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="5.5" cy="9.5" r="2.3"/><circle cx="9.5" cy="5.5" r="2.3"/>' +
    '<circle cx="14.5" cy="5.5" r="2.3"/><circle cx="18.5" cy="9.5" r="2.3"/>' +
    '<path d="M12 11c-3 0-6.5 4.2-6.5 6.6 0 1.6 1.2 2.4 2.7 2.4 1.4 0 2.4-.8 3.8-.8s2.4.8 3.8.8c1.5 0 2.7-.8 2.7-2.4C18.5 15.2 15 11 12 11z"/></svg>';

document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll(".logo-mark").forEach(function (el) { el.innerHTML = PAW_SVG; });
});
