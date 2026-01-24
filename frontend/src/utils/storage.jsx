const STORAGE_KEYS = {
  token: "unipayToken",
  role: "unipayRole",
  fullName: "unipayFullName",
  email: "unipayEmail",
  studentId: "unipayStudentId",
  merchantId: "unipayMerchantId",
};

export function getSession() {
  return {
    token: localStorage.getItem(STORAGE_KEYS.token) || "",
    role: localStorage.getItem(STORAGE_KEYS.role) || "",
    fullName: localStorage.getItem(STORAGE_KEYS.fullName) || "",
    email: localStorage.getItem(STORAGE_KEYS.email) || "",
    studentId: localStorage.getItem(STORAGE_KEYS.studentId) || "",
    merchantId: localStorage.getItem(STORAGE_KEYS.merchantId) || "",
  };
}

export function saveSession(data) {
  if (data?.token) {
    localStorage.setItem(STORAGE_KEYS.token, data.token);
  }
  if (data?.role) {
    localStorage.setItem(STORAGE_KEYS.role, data.role);
  }
  if (data?.fullName) {
    localStorage.setItem(STORAGE_KEYS.fullName, data.fullName);
  }
  if (data?.email) {
    localStorage.setItem(STORAGE_KEYS.email, data.email);
  }
  if (data?.studentId) {
    localStorage.setItem(STORAGE_KEYS.studentId, String(data.studentId));
  }
  if (data?.merchantId) {
    localStorage.setItem(STORAGE_KEYS.merchantId, String(data.merchantId));
  }
}

export function clearSession() {
  Object.values(STORAGE_KEYS).forEach((key) => localStorage.removeItem(key));
}

export function updateStoredProfile(updates) {
  if (updates?.fullName) {
    localStorage.setItem(STORAGE_KEYS.fullName, updates.fullName);
  }
}

export { STORAGE_KEYS };
