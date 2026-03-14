const SESSION_KEY = "banking_demo_session";

export function loadSession() {
    try {
        const raw = localStorage.getItem(SESSION_KEY);
        if (!raw) {
            return {};
        }
        return JSON.parse(raw);
    } catch (_) {
        return {};
    }
}

export function saveSession(nextSession) {
    const current = loadSession();
    const merged = {...current, ...nextSession};
    localStorage.setItem(SESSION_KEY, JSON.stringify(merged));
    return merged;
}

export function clearSession() {
    localStorage.removeItem(SESSION_KEY);
}
