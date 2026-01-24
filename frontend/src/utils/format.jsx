export function formatCurrency(amount, currency = "BDT") {
  if (amount === undefined || amount === null || Number.isNaN(Number(amount))) {
    return `${currency} 0.00`;
  }
  return `${currency} ${Number(amount).toFixed(2)}`;
}

export function formatBoolean(value) {
  return value ? "Yes" : "No";
}

export function formatDate(value) {
  if (!value) {
    return "-";
  }
  return value;
}
