import { getSession } from "../utils/storage";

const API_BASE = import.meta.env.VITE_API_BASE_URL || "";

function getAuthHeaders() {
  const { token } = getSession();
  if (!token) {
    return {};
  }
  return { "X-Auth-Token": token };
}

export function buildQuery(params = {}) {
  const searchParams = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value === undefined || value === null || String(value).trim() === "") {
      return;
    }
    searchParams.set(key, value);
  });
  const query = searchParams.toString();
  return query ? `?${query}` : "";
}

export async function apiGet(path) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      ...getAuthHeaders(),
    },
  });
  return response.json();
}

export async function apiPost(path, data = {}) {
  const body = new URLSearchParams();
  Object.entries(data).forEach(([key, value]) => {
    if (value === undefined || value === null) {
      return;
    }
    body.set(key, value);
  });
  const response = await fetch(`${API_BASE}${path}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      ...getAuthHeaders(),
    },
    body,
  });
  return response.json();
}

export async function apiPostJson(path, data = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      ...getAuthHeaders(),
    },
    body: JSON.stringify(data),
  });
  return response.json();
}

export async function apiGetBlob(path) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      ...getAuthHeaders(),
    },
  });
  if (!response.ok) {
    throw new Error("Request failed");
  }
  return response.blob();
}

export function openCsv(path, params = {}) {
  const { token } = getSession();
  const query = buildQuery({ ...params, format: "csv", token });
  window.open(`${API_BASE}${path}${query}`, "_blank", "noopener,noreferrer");
}
