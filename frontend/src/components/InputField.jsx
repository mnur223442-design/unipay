import React from "react";

export default function InputField({ label, hint, error, ...props }) {
  return (
    <label className="field">
      <span className="field-label">{label}</span>
      <input className={error ? "has-error" : ""} {...props} />
      {hint && !error && <span className="field-hint">{hint}</span>}
      {error && <span className="field-error">{error}</span>}
    </label>
  );
}
