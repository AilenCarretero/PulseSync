/**
 * Contexto de autenticación.
 *
 * Centraliza el estado de la sesión del usuario:
 *  - Hidrata la sesión desde `localStorage` al montar (para que un refresh
 *    de la página no requiera volver a loguearse).
 *  - Expone `login`, `register` y `logout` que coordinan llamadas al
 *    backend, persistencia local y actualización de los tokens del
 *    cliente HTTP.
 *  - Escucha el evento `auth:logout` que dispara el cliente HTTP cuando
 *    el refresh token también expira: ahí se vacía la sesión y la UI
 *    cae al login.
 *
 * Cualquier componente accede a la sesión con `useAuth()`.
 */
import { createContext, useContext, useEffect, useState, type ReactNode } from "react";
import { setAuthTokens, clearAuthTokens } from "@/shared/api";
import { authApi } from "../api/auth.api";
import type { LoginResponse, RegisterRequest } from "./types";

const STORAGE_KEY = "pulsesync.session";

interface AuthContextValue {
  user: LoginResponse | null;
  login: (email: string, password: string) => Promise<LoginResponse>;
  register: (datos: RegisterRequest) => Promise<LoginResponse>;
  logout: () => void;
  isAuthenticated: boolean;
}

const AuthContext = createContext<AuthContextValue | null>(null);

function loadSession(): LoginResponse | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as LoginResponse) : null;
  } catch {
    return null;
  }
}

// Guarda el par de tokens en el cliente HTTP (que los adjunta en cada request).
function guardarTokens(res: LoginResponse) {
  if (res.accessToken && res.refreshToken) {
    setAuthTokens(res.accessToken, res.refreshToken);
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<LoginResponse | null>(() => loadSession());

  useEffect(() => {
    if (user) localStorage.setItem(STORAGE_KEY, JSON.stringify(user));
    else localStorage.removeItem(STORAGE_KEY);
  }, [user]);

  // El cliente HTTP dispara este evento cuando el refresh token también falla:
  // la sesión expiró de forma irrecuperable y hay que volver al login.
  useEffect(() => {
    const onLogout = () => setUser(null);
    window.addEventListener("auth:logout", onLogout);
    return () => window.removeEventListener("auth:logout", onLogout);
  }, []);

  const login = async (email: string, password: string) => {
    const res = await authApi.login(email, password);
    guardarTokens(res);
    setUser(res);
    return res;
  };

  const register = async (datos: RegisterRequest) => {
    const res = await authApi.register(datos);
    guardarTokens(res);
    setUser(res);
    return res;
  };

  const logout = () => {
    clearAuthTokens();
    setUser(null);
  };

  return (
    <AuthContext.Provider
      value={{ user, login, register, logout, isAuthenticated: !!user }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth debe usarse dentro de <AuthProvider>");
  return ctx;
}
