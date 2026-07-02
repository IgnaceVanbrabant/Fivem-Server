"use client";

import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import {
  apiFetch,
  apiLogin,
  apiLogout,
  apiRegister,
  setSessionExpiredHandler,
  tryRefreshSession,
} from "./api";
import { isStaff, type UserSelf } from "./types";

interface AuthContextValue {
  user: UserSelf | null;
  /** True until the initial silent-refresh bootstrap completes. */
  loading: boolean;
  staff: boolean;
  login: (usernameOrEmail: string, password: string) => Promise<void>;
  register: (username: string, email: string, password: string) => Promise<void>;
  logout: () => Promise<void>;
  refreshUser: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserSelf | null>(null);
  const [loading, setLoading] = useState(true);

  // Bootstrap: if the browser holds a valid refresh cookie, restore the
  // session silently on first load.
  useEffect(() => {
    let cancelled = false;
    (async () => {
      const restored = await tryRefreshSession();
      if (restored && !cancelled) {
        try {
          const me = await apiFetch<UserSelf>("/api/users/me");
          if (!cancelled) setUser(me);
        } catch {
          // Session unusable; stay logged out.
        }
      }
      if (!cancelled) setLoading(false);
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    setSessionExpiredHandler(() => setUser(null));
    return () => setSessionExpiredHandler(null);
  }, []);

  const login = useCallback(async (usernameOrEmail: string, password: string) => {
    const res = await apiLogin(usernameOrEmail, password);
    setUser(res.user);
  }, []);

  const register = useCallback(async (username: string, email: string, password: string) => {
    const res = await apiRegister(username, email, password);
    setUser(res.user);
  }, []);

  const logout = useCallback(async () => {
    await apiLogout();
    setUser(null);
  }, []);

  const refreshUser = useCallback(async () => {
    const me = await apiFetch<UserSelf>("/api/users/me");
    setUser(me);
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({ user, loading, staff: isStaff(user), login, register, logout, refreshUser }),
    [user, loading, login, register, logout, refreshUser],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used inside <AuthProvider>");
  return ctx;
}
