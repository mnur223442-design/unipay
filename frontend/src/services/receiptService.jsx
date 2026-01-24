import { apiGet, apiGetBlob, apiPost, apiPostJson } from "./api";

export function createReceipt(merchantId, payload) {
  return apiPostJson(`/api/merchants/${merchantId}/receipts`, payload);
}

export function getMerchantReceipts(merchantId) {
  return apiGet(`/api/merchants/${merchantId}/receipts`);
}

export function getStudentReceipts(studentId) {
  return apiGet(`/api/students/${studentId}/receipts`);
}

export function getReceiptDetails(code) {
  return apiGet(`/api/receipts/${encodeURIComponent(code)}`);
}

export function payReceipt(code, payload) {
  return apiPost(`/api/receipts/${encodeURIComponent(code)}/pay`, payload);
}

export function attachReceiptPayment(code, payload) {
  return apiPost(`/api/receipts/${encodeURIComponent(code)}/attach`, payload);
}

export function markReceiptCash(code, payload) {
  return apiPost(`/api/receipts/${encodeURIComponent(code)}/cash`, payload);
}

export function downloadReceiptPdf(code) {
  return apiGetBlob(`/api/receipts/${encodeURIComponent(code)}/pdf`);
}
