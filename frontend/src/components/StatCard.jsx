import React from "react";
import { Link } from "react-router-dom";

export default function StatCard({ label, value, helper, to }) {
  const content = (
    <>
      <span className="stat-label">{label}</span>
      <h3>{value}</h3>
      {helper && <p className="muted">{helper}</p>}
    </>
  );

  if (to) {
    return (
      <Link className="stat-card link-card" to={to}>
        {content}
      </Link>
    );
  }

  return <div className="stat-card">{content}</div>;
}
