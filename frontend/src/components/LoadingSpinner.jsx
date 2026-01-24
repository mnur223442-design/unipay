import React from "react";

export default function LoadingSpinner({ label = "Loading" }) {
  return (
    <div className="spinner">
      <div className="spinner-ring" />
      <span>{label}</span>
    </div>
  );
}
