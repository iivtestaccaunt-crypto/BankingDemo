import {request} from "./api.js";
import {clearSession, loadSession, saveSession} from "./storage.js";

const output = document.getElementById("output");
const tokenArea = document.getElementById("token");
const refreshTokenArea = document.getElementById("refreshToken");
const authStatus = document.getElementById("authStatus");
const authDot = document.getElementById("authDot");
const lastStatus = document.getElementById("lastStatus");
const toastHost = document.createElement("div");
toastHost.className = "toast-host";
document.body.appendChild(toastHost);

let session = loadSession();

function sanitizePayload(payload) {
    const cleaned = {};
    Object.entries(payload).forEach(([k, v]) => {
        cleaned[k] = typeof v === "string" && v.trim() === "" ? null : v;
    });
    return cleaned;
}

function stringify(data) {
    if (typeof data === "string") {
        return data;
    }
    return JSON.stringify(data, null, 2);
}

function render(title, data, status, isError = false) {
    const stamp = new Date().toLocaleTimeString();
    output.textContent = `[${stamp}] ${title}\n\n${stringify(data)}`;
    lastStatus.textContent = status ? `HTTP ${status}` : "Ready";
    lastStatus.classList.toggle("error", isError);
}

function toast(type, title, message) {
    const node = document.createElement("div");
    node.className = `toast ${type}`;
    node.innerHTML = `
    <div class="toast-title">${title}</div>
    <div class="toast-message">${message || ""}</div>
  `;
    toastHost.appendChild(node);
    setTimeout(() => {
        node.remove();
    }, 3200);
}

function updateSessionUi() {
    const isAuthed = Boolean(session.token);
    tokenArea.value = session.token || "";
    refreshTokenArea.value = session.refreshToken || "";
    authStatus.textContent = isAuthed
        ? `Authenticated${session.role ? ` as ${session.role}` : ""}`
        : "Not authenticated";
    authDot.classList.toggle("active", isAuthed);
}

function persistAuth(authData) {
    session = saveSession({
        token: authData.token || null,
        refreshToken: authData.refreshToken || session.refreshToken || null,
        userId: authData.userId || null,
        role: authData.role || null,
    });
    updateSessionUi();
}

function resetSessionUi() {
    clearSession();
    session = {};
    updateSessionUi();
}

async function execute(label, action) {
    try {
        const result = await action();
        render(`${label} success`, result.data, result.status, false);
        toast("success", `${label} success`, `HTTP ${result.status}`);
    } catch (err) {
        render(`${label} failed`, err.data || err, err.status, true);
        toast("error", `${label} failed`, err.status ? `HTTP ${err.status}` : "Request error");
    }
}

function getFormPayload(form) {
    const data = new FormData(form);
    return sanitizePayload(Object.fromEntries(data.entries()));
}

function attachSubmit(formId, handler) {
    const form = document.getElementById(formId);
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        await handler(form);
    });
}

function initPasswordToggles() {
    const buttons = document.querySelectorAll(".password-toggle");
    buttons.forEach((button) => {
        button.addEventListener("click", () => {
            const targetId = button.getAttribute("data-target");
            const input = document.getElementById(targetId);
            if (!input) {
                return;
            }
            const showing = input.type === "text";
            input.type = showing ? "password" : "text";
            button.classList.toggle("showing", !showing);
            const label = showing ? "Show password" : "Hide password";
            button.setAttribute("aria-label", label);
            button.setAttribute("title", label);
        });
    });
}

attachSubmit("registerForm", async (form) => {
    const payload = getFormPayload(form);
    await execute("Register", async () => request("/api/auth/register", {method: "POST", body: payload}));
});

attachSubmit("loginForm", async (form) => {
    const payload = getFormPayload(form);
    await execute("Login", async () => {
        const result = await request("/api/auth/login", {method: "POST", body: payload});
        persistAuth(result.data || {});
        return result;
    });
});

attachSubmit("refreshForm", async () => {
    if (!session.refreshToken) {
        render("Refresh failed", {message: "No refresh token found. Please login first."}, 0, true);
        toast("error", "Refresh failed", "No refresh token found.");
        return;
    }
    await execute("Token refresh", async () => {
        const result = await request("/api/auth/refresh-token", {
            method: "POST",
            body: {refreshToken: session.refreshToken},
        });
        persistAuth(result.data || {});
        return result;
    });
});

document.getElementById("logoutBtn").addEventListener("click", () => {
    resetSessionUi();
    render("Session cleared", {message: "Tokens removed from local storage."}, 200, false);
    toast("success", "Session cleared", "Tokens removed from local storage.");
});

attachSubmit("customerByIdForm", async (form) => {
    const payload = getFormPayload(form);
    await execute("Get customer by ID", async () =>
        request(`/api/customers/${payload.id}`, {token: session.token})
    );
});

attachSubmit("customersPageForm", async (form) => {
    const payload = getFormPayload(form);
    await execute("Get customers", async () =>
        request("/api/customers", {token: session.token, query: payload})
    );
});

attachSubmit("cardsByCustomerForm", async (form) => {
    const payload = getFormPayload(form);
    await execute("Get cards by customer", async () =>
        request(`/api/cards/customer/${payload.customerId}`, {token: session.token})
    );
});

attachSubmit("transactionsByCardForm", async (form) => {
    const payload = getFormPayload(form);
    await execute("Get transactions by card", async () =>
        request(`/api/transactions/card/${payload.cardId}`, {token: session.token})
    );
});

attachSubmit("organizationsForm", async (form) => {
    const payload = getFormPayload(form);
    await execute("Get organizations", async () =>
        request("/api/organizations", {token: session.token, query: payload})
    );
});

attachSubmit("categoriesForm", async (form) => {
    const payload = getFormPayload(form);
    await execute("Get organization categories", async () =>
        request("/api/org-categories", {token: session.token, query: payload})
    );
});

attachSubmit("playgroundForm", async (form) => {
    const payload = getFormPayload(form);
    const path = payload.path.startsWith("/") ? payload.path : `/${payload.path}`;
    const method = String(payload.method || "GET").toUpperCase();
    const withAuth = form.querySelector("input[name='withAuth']").checked;
    let body = undefined;

    if (payload.body && payload.body.trim() !== "" && method !== "GET" && method !== "DELETE") {
        try {
            body = JSON.parse(payload.body);
        } catch (_) {
            render("Playground failed", {message: "Body must be valid JSON."}, 0, true);
            toast("error", "Playground failed", "Body must be valid JSON.");
            return;
        }
    }

    await execute(`Playground ${method} ${path}`, async () =>
        request(path, {
            method,
            body,
            token: withAuth ? session.token : null,
        })
    );
});

initPasswordToggles();
updateSessionUi();
render("Frontend ready", {message: "Use the forms above to call your API."}, 200, false);
