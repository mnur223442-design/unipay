import React from "react";
import { Link, NavLink, useLocation } from "react-router-dom";

export default function PublicLayout({ children, showFooter = true }) {
  const location = useLocation();
  const isLanding = location.pathname === "/";

  return (
    <div className="public-shell">
      <header className="public-header">
        <Link to="/" className="brand">
          <span className="brand-mark">UP</span>
          <span className="brand-text">UniPay</span>
        </Link>
        <nav className="public-nav">
          <NavLink to="/" end>
            Home
          </NavLink>
          {isLanding && (
            <>
              <a href="#features">Features</a>
              <a href="#security">Security</a>
              <a href="#about">About</a>
              <a href="#guide">User guide</a>
              <a href="#contact">Contact</a>
            </>
          )}
        </nav>
        <div className="public-actions">
          <NavLink to="/login" className="nav-button">
            Log in
          </NavLink>
          <NavLink to="/register" className="nav-button primary">
            Sign up
          </NavLink>
        </div>
      </header>
      <main className="public-main">{children}</main>
      {showFooter && <footer className="public-footer">UniPay digital wallet for campus payments.</footer>}
    </div>
  );
}
