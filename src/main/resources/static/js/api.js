const API_URL = "/api/reports";

async function request(url, options) {
    const response = await fetch(url, options);
    const text = await response.text();
    let data = null;
    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            data = null;
        }
    }
    if (!response.ok) {
        const errorMessage = (data && data.message) || response.statusText || "Something went wrong";
        throw new Error(errorMessage);
    }
    return data;
}

function jsonOptions(method, body) {
    return {
        method: method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
    };
}

function getReports(filters) {
    const params = new URLSearchParams();
    for (const [name, rawValue] of Object.entries(filters || {})) {
        const value = typeof rawValue === "string" ? rawValue.trim() : rawValue;
        if (value) {
            params.append(name, value);
        }
    }
    return request(API_URL + "?" + params);
}

function getReport(id) {
    return request(API_URL + "/" + id);
}

function createReport(report) {
    return request(API_URL, jsonOptions("POST", report));
}

function upvoteReport(id, voterEmail) {
    return request(API_URL + "/" + id + "/upvotes", jsonOptions("POST", { voterEmail: voterEmail }));
}

function updateStatus(id, status) {
    return request(API_URL + "/" + id + "/status", jsonOptions("PATCH", { status: status }));
}

function getStats() {
    return request(API_URL + "/stats");
}

function formatLabel(value) {
    if (!value) {
        return "";
    }
    const text = value.replace(/_/g, " ").toLowerCase();
    return text.charAt(0).toUpperCase() + text.slice(1);
}

function badgeClass(status) {
    if (!status) {
        return "badge";
    }
    return "badge badge-" + status.toLowerCase().replace(/_/g, "-");
}

function formatVotes(count) {
    return count + (count === 1 ? " vote" : " votes");
}

function formatDate(isoDate) {
    return new Date(isoDate).toLocaleDateString();
}
