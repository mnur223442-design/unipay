import { apiGet, apiPost } from "./api";

export function createPayment(payload) {
  return apiPost("/api/payments", payload);
}

export function searchPayment(reference) {
  return apiGet(`/api/payments/search?reference=${encodeURIComponent(reference)}`);
}

export function getStudentPayments(studentId) {
  return apiGet(`/api/students/${studentId}/payments`);
}

export function getMerchantPayments(merchantId) {
  return apiGet(`/api/merchants/${merchantId}/payments`);
}
