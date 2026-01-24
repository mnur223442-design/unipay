import { apiGet, apiPost, buildQuery } from "./api";

export function getUsers(filters = {}) {
  const query = buildQuery(filters);
  return apiGet(`/api/admin/users${query}`);
}

export function updateUserStatus(payload) {
  return apiPost("/api/admin/users/status", payload);
}

export function getRegistrationRequests(filters = {}) {
  const query = buildQuery(filters);
  return apiGet(`/api/admin/registrations${query}`);
}

export function decideRegistrationRequest(payload) {
  return apiPost("/api/admin/registrations/decision", payload);
}

export function getStudentLimits() {
  return apiGet("/api/admin/students/limits");
}

export function updateStudentLimits(payload) {
  return apiPost("/api/admin/students/limits", payload);
}

export function getPayments(filters = {}) {
  const query = buildQuery(filters);
  return apiGet(`/api/admin/payments${query}`);
}

export function updatePaymentStatus(payload) {
  return apiPost("/api/admin/payments/status", payload);
}

export function getAuditLogs(filters = {}) {
  const query = buildQuery(filters);
  return apiGet(`/api/admin/audit${query}`);
}

export function getDailyReport(filters = {}) {
  const query = buildQuery(filters);
  return apiGet(`/api/admin/reports/daily${query}`);
}

export function getStudentSummary(studentId) {
  return apiGet(`/api/admin/students/${encodeURIComponent(studentId)}/summary`);
}

export function getMerchantSummary(merchantId) {
  return apiGet(`/api/admin/merchants/${merchantId}/summary`);
}
