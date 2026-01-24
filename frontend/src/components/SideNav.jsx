import React from "react";
import { NavLink } from "react-router-dom";

export default function SideNav({ items = [] }) {
  return (
    <aside className="side-nav">
      <div className="side-brand">
        <div className="brand-mark">UP</div>
        <div>
          <p className="brand-text">UniPay</p>
          <span className="brand-subtitle">Campus suite</span>
        </div>
      </div>
      <nav className="side-links">
        {items.map((item) => (
          <NavLink key={item.to} to={item.to} className={({ isActive }) => (isActive ? "active" : "") }>
            <span className="icon">{item.icon}</span>
            <span>{item.label}</span>
          </NavLink>
        ))}
      </nav>
    </aside>
  );
}
