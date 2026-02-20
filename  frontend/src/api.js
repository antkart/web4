const BASE = "";

export async function api(path, options = {}) {
    const url = path.startsWith("http")
        ? path
        : `${BASE}${path.startsWith("/") ? "" : "/"}${path}`;

    let res;
    try {
        res = await fetch(url, {
            credentials: "include",
            headers: { "Content-Type": "application/json", ...(options.headers || {}) },
            ...options,
        });
    } catch {
        throw new Error("Не удалось подключиться к серверу (проверь, что backend запущен)");
    }

    if (!res.ok) {
        let msg = `HTTP ${res.status}`;
        const text = await res.text();
        try {
            const data = JSON.parse(text);
            msg = data.message || msg;
        } catch {
            if (text) msg = text;
        }
        throw new Error(msg);
    }

    const ct = res.headers.get("content-type") || "";
    if (ct.includes("application/json")) return res.json();
    return res.text();
}
