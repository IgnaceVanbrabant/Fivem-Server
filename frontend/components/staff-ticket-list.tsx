"use client";

import { useQuery } from "@tanstack/react-query";
import Link from "next/link";
import { Card } from "@/components/ui/card";
import { api } from "@/lib/api";
import { useAuth } from "@/lib/auth";

export function StaffTicketList() {
  const { accessToken, user } = useAuth();
  const tickets = useQuery({ queryKey: ["staff-tickets", accessToken], queryFn: () => api.staffTickets(accessToken) });
  const staffAllowed = user?.roles.some((role) => role === "ROLE_STAFF" || role === "ROLE_ADMIN") ?? true;

  return (
    <div className="mx-auto max-w-6xl px-6 py-12">
      <h1 className="text-4xl font-black">Staff ticket queue</h1>
      <p className="mt-4 text-slate-300">
        This UI is route-gated in the app and backed by `/api/staff/**`, which requires STAFF or ADMIN roles server-side.
      </p>
      {!staffAllowed && <Card className="mt-6 border-red-500/40 text-red-200">Your account is not authorized for staff tools.</Card>}
      <div className="mt-8 grid gap-4">
        {(tickets.data ?? []).map((ticket) => (
          <Link key={ticket.id} href={`/staff/tickets/${ticket.id}`}>
            <Card className="hover:border-sky-400">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <p className="text-sm text-slate-400">{ticket.userDisplayName}</p>
                  <h2 className="text-xl font-bold">{ticket.subject}</h2>
                </div>
                <span className="rounded-full bg-slate-800 px-3 py-1 text-xs uppercase tracking-wider">{ticket.status}</span>
              </div>
            </Card>
          </Link>
        ))}
      </div>
    </div>
  );
}
