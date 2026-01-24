import { apiPost } from "./api";

export function verifyTuition(payload) {
  return apiPost("/api/tuition/verify", payload);
}

export function payTuition(payload) {
  return apiPost("/api/tuition/pay", payload);
}
