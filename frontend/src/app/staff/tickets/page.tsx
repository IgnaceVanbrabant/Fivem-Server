"use client";

import { useState } from "react";
import Link from "next/link";
import { RequireAuth } from "@/components/require-auth";
import { useStaffTickets } from "@/lib/hooks";
import { TicketStatusBadge } from "@/components/ticket-status-badge";
import { LoadingState, ErrorState, EmptyState } from "@/components/states";
import { cn, formatDate } from "@/lib/utils";
import type { TicketStatus } from "@/lib/types";

const filters: { label: string; value?: TicketStatus }[] = [
  { label: "All" },
  { label: "Open", value: "OPEN" },
  { label: "Pending", value: "PENDING" },
  { label: "Closed", value: "CLOSED" },
];

function StaffTicketList() {
  const [status, setStatus] = useState<TicketStatus | undefined>(undefined);
  const tickets = useStaffTickets(status);

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap gap-2" role="tablist" aria-label="Filter tickets by status">
        {filters.map((f) => (
          <button
            key={f.label}
            role="tab"
            aria-selected={status === f.value}
            onClick={() => setStatus(f.value)}
            className={cn(
              "rounded-full border px-4 py-1.5 text-sm",
              status === f.value
                ? "border-primary bg-primary/10 text-primary"
                : "border-border text-muted-foreground hover:text-foreground",
            )}
          >
            {f.label}
          </button>
        ))}
      </div>

      {tickets.isLoading ? (
        <LoadingState label="Loading tickets…" />
      ) : tickets.isError ? (
        <ErrorState message="Could not load tickets." />
      ) : tickets.data && tickets.data.length > 0 ? (
        <ul className="space-y-2">
          {tickets.data.map((t) => (
            <li key={t.id}>
              <Link
                href={`/staff/tickets/${t.id}`}
                className="flex items-center justify-between rounded-lg border border-border bg-card p-4 hover:border-primary/50"
              >
                <div>
                  <p className="font-medium">{t.subject}</p>
                  <p className="text-xs text-muted-foreground">
                    {t.ownerName} · {t.messageCount} message(s) · updated {formatDate(t.updatedAt)}
                  </p>
                </div>
                <TicketStatusBadge status={t.status} />
              </Link>
            </li>
          ))}
        </ul>
      ) : (
        <EmptyState title="No tickets match this filter" />
      )}
    </div>
  );
}

export default function StaffTicketsPage() {
  return (
    <RequireAuth requireStaff>
      <div className="space-y-6">
        <h1 className="text-3xl font-bold">Staff · All tickets</h1>
        <p className="text-sm text-muted-foreground">
          Every ticket across all users. Viewing and replying here is audit-logged server-side.
        </p>
        <StaffTicketList />
      </div>
    </RequireAuth>
  );
}
