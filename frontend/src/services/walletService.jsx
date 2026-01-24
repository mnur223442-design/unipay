import { apiGet, apiPost } from "./api";

export function getWallet() {
  return apiGet("/api/wallet");
}

export function getWalletTransactions(limit = 6) {
  return apiGet(`/api/wallet/transactions?limit=${limit}`);
}

export function addFunds(payload) {
  return apiPost("/api/wallet/add", payload);
}

export function getWalletQr() {
  return apiGet("/api/wallet/qr");
}
