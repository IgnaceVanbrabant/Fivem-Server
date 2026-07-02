"use client";

import { useRouter } from "next/navigation";
import { useEffect, type ReactNode } from "react";
import { useAuth } from "@/lib/auth-context";
import { Skeleton } from "@/components/ui/skeleton";

/**
 * Client-side route guards. IMPORTANT: these are a UX nicety only — real
 * authorization is enforced server-side on every API endpoint (route rules,
 * @PreAuthorize, and ownership-scoped queries). Hiding a page here is never
 * treated as a security boundary.
 */

function GuardSkeleton() {
  return (
    <div className="mx-auto max-w-4xl space-y-4 px-4 py-12">
      <Skeleton className="h-8 w-64" />
      <Skeleton className="h-40 w-full" />
    </div>
  );
}

export function RequireAuth({ children }: { children: ReactNode }) {
  const { user, loading } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (!loading && !user) router.replace("/login");
  }, [loading, user, router]);

  if (loading || !user) return <GuardSkeleton />;
  return <>{children}</>;
}

export function RequireStaff({ children }: { children: ReactNode }) {
  const { user, staff, loading } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (loading) return;
    if (!user) router.replace("/login");
    else if (!staff) router.replace("/dashboard");
  }, [loading, user, staff, router]);

  if (loading || !user || !staff) return <GuardSkeleton />;
  return <>{children}</>;
}
