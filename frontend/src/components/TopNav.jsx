import React from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "./AuthProvider";

export default function TopNav() {
  const navigate = useNavigate();
  const { session, logout } = useAuth();

  const handleLogout = async () => {
    await logout();
    navigate("/login");
  };

  return (
    <header className="top-nav">
      <div>
        <p className="eyebrow">Secure campus wallet</p>
        <h1 className="top-title">Welcome back, {session.fullName || "User"}</h1>
      </div>
      <div className="top-actions">
        <div className="user-chip">
          <span>{session.role || "USER"}</span>
        </div>
        <button className="button ghost" onClick={handleLogout} type="button">
          Logout
        </button>
      </div>
    </header>
  );
}
