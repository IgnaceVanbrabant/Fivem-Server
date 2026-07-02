"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/lib/auth-context";
import { LoadingState } from "@/components/states";
import type { Role } from "@/lib/types";

/**
 * Client-side route guard. NOTE: this is a UX convenience only — the real
 * authorization boundary is enforced server-side by the API. A user who
 * navigates directly to a staff URL still cannot read staff data because the
 * backend gates every staff endpoint by role.
 */
export function RequireAuth({
  children,
  requireStaff = false,
}: {
  children: React.ReactNode;
  requireStaff?: boolean;
}) {
  const { user, loading, isStaff } = useAuth();
  const router = useRouter();

  const denied = !loading && (!user || (requireStaff && !isStaff));

  useEffect(() => {
    if (denied) {
      router.replace(user ? "/dashboard" : "/login");
    }
  }, [denied, user, router]);

  if (loading) return <LoadingState label="Checking your session…" />;
  if (denied) return <LoadingState label="Redirecting…" />;
  return <>{children}</>;
}

export function roleLabel(roles: Role[]): string {
  if (roles.includes("ROLE_ADMIN")) return "Admin";
  if (roles.includes("ROLE_STAFF")) return "Staff";
  return "Member";
}
