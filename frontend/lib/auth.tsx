"use client";

import { createContext, useContext, useMemo, useState } from "react";
import type { UserSelf } from "@/lib/types";

type AuthContextValue = {
  accessToken: string | null;
  user: UserSelf | null;
  setSession: (accessToken: string, user: UserSelf) => void;
  logout: () => void;
};

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [accessToken, setAccessToken] = useState<string | null>(() =>
    typeof window === "undefined" ? null : window.localStorage.getItem("redwood_access_token"),
  );
  const [user, setUser] = useState<UserSelf | null>(() => {
    if (typeof window === "undefined") {
      return null;
    }
    const rawUser = window.localStorage.getItem("redwood_user");
    return rawUser ? (JSON.parse(rawUser) as UserSelf) : null;
  });

  const value = useMemo<AuthContextValue>(
    () => ({
      accessToken,
      user,
      setSession: (nextToken, nextUser) => {
        setAccessToken(nextToken);
        setUser(nextUser);
        window.localStorage.setItem("redwood_access_token", nextToken);
        window.localStorage.setItem("redwood_user", JSON.stringify(nextUser));
      },
      logout: () => {
        setAccessToken(null);
        setUser(null);
        window.localStorage.removeItem("redwood_access_token");
        window.localStorage.removeItem("redwood_user");
      },
    }),
    [accessToken, user],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) {
    throw new Error("useAuth must be used inside AuthProvider");
  }
  return value;
}
