"use client";

import { useQuery } from "@tanstack/react-query";
import { apiFetch } from "@/lib/api";
import type { UserAdmin } from "@/lib/types";
import { RequireStaff } from "@/components/require-auth";
import { Alert } from "@/components/ui/alert";
import { Badge } from "@/components/ui/badge";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate } from "@/lib/utils";

function UsersTable() {
  const users = useQuery({
    queryKey: ["staff", "users"],
    queryFn: () => apiFetch<UserAdmin[]>("/api/staff/users"),
  });

  if (users.isPending) {
    return (
      <div className="mt-6 space-y-3">
        <Skeleton className="h-12 w-full" />
        <Skeleton className="h-12 w-full" />
      </div>
    );
  }
  if (users.isError) {
    return (
      <Alert variant="destructive" className="mt-6">
        Could not load users.
      </Alert>
    );
  }

  return (
    <div className="mt-6 overflow-x-auto rounded-lg border border-border">
      <table className="w-full text-left text-sm">
        <caption className="sr-only">All registered users</caption>
        <thead className="border-b border-border bg-card text-muted-foreground">
          <tr>
            <th scope="col" className="px-4 py-3 font-medium">User</th>
            <th scope="col" className="px-4 py-3 font-medium">Email</th>
            <th scope="col" className="px-4 py-3 font-medium">Roles</th>
            <th scope="col" className="px-4 py-3 font-medium">Status</th>
            <th scope="col" className="px-4 py-3 font-medium">Joined</th>
          </tr>
        </thead>
        <tbody>
          {users.data?.map((u) => (
            <tr key={u.id} className="border-b border-border last:border-0">
              <td className="px-4 py-3 font-medium">{u.username}</td>
              <td className="px-4 py-3 text-muted-foreground">{u.email}</td>
              <td className="px-4 py-3">
                <div className="flex flex-wrap gap-1">
                  {u.roles.map((r) => (
                    <Badge key={r} variant={r === "ROLE_USER" ? "secondary" : "default"}>
                      {r.replace("ROLE_", "")}
                    </Badge>
                  ))}
                </div>
              </td>
              <td className="px-4 py-3">
                {u.lockedUntil && new Date(u.lockedUntil) > new Date() ? (
                  <Badge variant="destructive">Locked</Badge>
                ) : u.enabled ? (
                  <Badge variant="success">Active</Badge>
                ) : (
                  <Badge variant="secondary">Disabled</Badge>
                )}
              </td>
              <td className="px-4 py-3 text-muted-foreground">{formatDate(u.createdAt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default function StaffUsersPage() {
  return (
    <RequireStaff>
      <div className="mx-auto max-w-5xl px-4 py-12">
        <h1 className="text-3xl font-bold tracking-tight">Users</h1>
        <p className="mt-2 text-muted-foreground">
          Management view. Access to this list is recorded in the audit log.
        </p>
        <UsersTable />
      </div>
    </RequireStaff>
  );
}
