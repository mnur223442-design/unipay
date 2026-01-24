import React from "react";

export default function Alert({ type = "info", title, message, children }) {
  return (
    <div className={`alert ${type}`}>
      {title && <strong>{title}</strong>}
      {message && <p>{message}</p>}
      {children}
    </div>
  );
}
