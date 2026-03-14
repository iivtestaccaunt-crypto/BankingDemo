function parseBody(rawText) {
    if (!rawText) {
        return null;
    }
    try {
        return JSON.parse(rawText);
    } catch (_) {
        return rawText;
    }
}

function buildUrl(path, query) {
    const safePath = path.startsWith("/") ? path : `/${path}`;
    const url = new URL(safePath, window.location.origin);

    if (query && typeof query === "object") {
        Object.entries(query).forEach(([k, v]) => {
            if (v !== undefined && v !== null && `${v}`.length > 0) {
                url.searchParams.set(k, v);
            }
        });
    }
    return url.toString();
}

export async function request(path, options = {}) {
    const {method = "GET", query, body, token} = options;
    const url = buildUrl(path, query);

    const headers = {
        Accept: "application/json",
    };

    if (body !== undefined && body !== null) {
        headers["Content-Type"] = "application/json";
    }
    if (token) {
        headers.Authorization = `Bearer ${token}`;
    }

    const res = await fetch(url, {
        method,
        headers,
        body: body !== undefined && body !== null ? JSON.stringify(body) : undefined,
    });

    const text = await res.text();
    const data = parseBody(text);

    if (!res.ok) {
        throw {
            status: res.status,
            data,
        };
    }

    return {
        status: res.status,
        data,
    };
}
