"use client";

import Link from "next/link";
import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { apiFetch } from "@/lib/api";
import type { TicketStatus, TicketSummary } from "@/lib/types";
import { RequireStaff } from "@/components/require-auth";
import { TicketStatusBadge } from "@/components/tickets/ticket-thread";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate } from "@/lib/utils";

const filters: Array<{ label: string; value: TicketStatus | "ALL" }> = [
  { label: "All", value: "ALL" },
  { label: "Open", value: "OPEN" },
  { label: "Pending", value: "PENDING" },
  { label: "Closed", value: "CLOSED" },
];

function StaffTicketList() {
  const [filter, setFilter] = useState<TicketStatus | "ALL">("ALL");

  const tickets = useQuery({
    queryKey: ["staff", "tickets", filter],
    queryFn: () =>
      apiFetch<TicketSummary[]>(
        filter === "ALL" ? "/api/staff/tickets" : `/api/staff/tickets?status=${filter}`,
      ),
    refetchInterval: 15_000,
  });

  return (
    <>
      <div role="group" aria-label="Filter tickets by status" className="mt-6 flex flex-wrap gap-2">
        {filters.map((f) => (
          <Button
            key={f.value}
            size="sm"
            variant={filter === f.value ? "default" : "outline"}
            aria-pressed={filter === f.value}
            onClick={() => setFilter(f.value)}
          >
            {f.label}
          </Button>
        ))}
      </div>

      {tickets.isPending && (
        <div className="mt-6 space-y-3">
          <Skeleton className="h-16 w-full" />
          <Skeleton className="h-16 w-full" />
          <Skeleton className="h-16 w-full" />
        </div>
      )}
      {tickets.isError && (
        <Alert variant="destructive" className="mt-6">
          Could not load tickets. Your session may lack staff permissions.
        </Alert>
      )}
      {tickets.data?.length === 0 && (
        <p className="mt-10 text-center text-muted-foreground">No tickets match this filter.</p>
      )}

      <ul className="mt-6 space-y-2">
        {tickets.data?.map((t) => (
          <li key={t.id}>
            <Link
              href={`/staff/tickets/${t.id}`}
              className="flex items-center justify-between gap-3 rounded-md border border-border p-4 text-sm hover:border-primary"
              data-testid="staff-ticket-row"
            >
              <div>
                <p className="font-medium">{t.subject}</p>
                <p className="text-xs text-muted-foreground">
                  #{t.id} · opened by <span className="text-foreground">{t.owner.username}</span> ·
                  updated {formatDate(t.updatedAt)}
                </p>
              </div>
              <TicketStatusBadge status={t.status} />
            </Link>
          </li>
        ))}
      </ul>
    </>
  );
}

export default function StaffTicketsPage() {
  return (
    <RequireStaff>
      <div className="mx-auto max-w-4xl px-4 py-12">
        <h1 className="text-3xl font-bold tracking-tight">Support queue</h1>
        <p className="mt-2 text-muted-foreground">
          All tickets across all users. Every view and reply here is written to the audit log.
        </p>
        <StaffTicketList />
      </div>
    </RequireStaff>
  );
}
