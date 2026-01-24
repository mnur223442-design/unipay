import React, { createContext, useContext, useMemo, useState } from "react";
import * as authService from "../services/authService";
import { clearSession, getSession, saveSession } from "../utils/storage";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [session, setSession] = useState(() => getSession());

  const login = async (payload) => {
    const result = await authService.login(payload);
    if (result?.success) {
      saveSession({ ...result, email: payload.email });
      setSession(getSession());
    }
    return result;
  };

  const logout = async () => {
    try {
      await authService.logout();
    } finally {
      clearSession();
      setSession(getSession());
    }
  };

  const value = useMemo(
    () => ({
      session,
      isAuthenticated: Boolean(session?.token),
      login,
      logout,
    }),
    [session]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used inside AuthProvider");
  }
  return context;
}
