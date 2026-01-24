import { apiGet, apiPost } from "./api";

export function login(payload) {
  return apiPost("/api/auth/login", payload);
}

export function logout() {
  return apiPost("/api/auth/logout", {});
}

export function registerStudent(payload) {
  return apiPost("/api/auth/register-student", payload);
}

export function registerMerchant(payload) {
  return apiPost("/api/auth/register-merchant", payload);
}

export function resendVerification(payload) {
  return apiPost("/api/auth/resend-verification", payload);
}

export function verifyEmail(token) {
  return apiGet(`/api/auth/verify?token=${encodeURIComponent(token)}`);
}

export function verifyCode(payload) {
  return apiPost("/api/auth/verify-code", payload);
}
