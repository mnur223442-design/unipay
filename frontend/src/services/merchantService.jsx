import { apiGet } from "./api";

export function getMerchants() {
  return apiGet("/api/merchants");
}

export function getMerchantQr() {
  return apiGet("/api/merchant/qr");
}
