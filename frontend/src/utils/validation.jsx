export function isEmpty(value) {
  return value === undefined || value === null || String(value).trim() === "";
}

export function validateEmail(email) {
  if (isEmpty(email)) {
    return "Email is required.";
  }
  const pattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return pattern.test(email) ? "" : "Enter a valid email address.";
}

export function validatePassword(password) {
  if (isEmpty(password)) {
    return "Password is required.";
  }
  if (String(password).length < 6) {
    return "Password must be at least 6 characters.";
  }
  return "";
}

export function validateRequired(label, value) {
  return isEmpty(value) ? `${label} is required.` : "";
}

export function validatePositive(label, value) {
  if (isEmpty(value)) {
    return `${label} is required.`;
  }
  return Number(value) > 0 ? "" : `${label} must be greater than zero.`;
}
