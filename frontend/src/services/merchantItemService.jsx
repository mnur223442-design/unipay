import { apiGet, apiPost, buildQuery } from "./api";

export function getMerchantItems(merchantId, filters = {}) {
  const query = buildQuery(filters);
  return apiGet(`/api/merchants/${merchantId}/items${query}`);
}

export function createMerchantItem(merchantId, payload) {
  return apiPost(`/api/merchants/${merchantId}/items`, payload);
}
