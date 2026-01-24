import React from "react";

export default function SelectField({ label, hint, error, options = [], ...props }) {
  return (
    <label className="field">
      <span className="field-label">{label}</span>
      <select className={error ? "has-error" : ""} {...props}>
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
      {hint && !error && <span className="field-hint">{hint}</span>}
      {error && <span className="field-error">{error}</span>}
    </label>
  );
}
