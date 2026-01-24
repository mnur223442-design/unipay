import { apiGet, apiPost, buildQuery } from "./api";

export function getStudentLimitRequests(studentId) {
  return apiGet(`/api/students/${studentId}/limit-requests`);
}

export function createLimitRequest(studentId, payload) {
  return apiPost(`/api/students/${studentId}/limit-requests`, payload);
}

export function getLimitRequests(filters = {}) {
  const query = buildQuery(filters);
  return apiGet(`/api/admin/limit-requests${query}`);
}

export function decideLimitRequest(payload) {
  return apiPost("/api/admin/limit-requests/decision", payload);
}
