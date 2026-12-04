// Login and registration page.

const loginForm = document.getElementById("login-form");
const registerForm = document.getElementById("register-form");
const tabLogin = document.getElementById("tab-login");
const tabRegister = document.getElementById("tab-register");

function showTab(register) {
    tabLogin.classList.toggle("active", !register);
    tabRegister.classList.toggle("active", register);
    loginForm.classList.toggle("hidden", register);
    registerForm.classList.toggle("hidden", !register);
}

tabLogin.addEventListener("click", function () { showTab(false); });
tabRegister.addEventListener("click", function () { showTab(true); });

/** After login, staff go to the clinic portal and clients to their own portal. */
function goToPortal(user) {
    window.location.href = user.role === "ADMIN" ? "/admin.html" : "/client.html";
}

loginForm.addEventListener("submit", function (event) {
    event.preventDefault(); // do not reload the page
    run(async function () {
        const user = await api("POST", "/api/auth/login", formToObject(loginForm));
        goToPortal(user);
    });
});

registerForm.addEventListener("submit", function (event) {
    event.preventDefault();
    run(async function () {
        const user = await api("POST", "/api/auth/register", formToObject(registerForm));
        goToPortal(user);
    });
});

// Someone who is still logged in goes straight to their portal.
api("GET", "/api/auth/me").then(goToPortal).catch(function () { /* not logged in: stay here */ });
