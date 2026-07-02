"use client";

import { use } from "react";
import Link from "next/link";
import { RequireAuth } from "@/components/require-auth";
import { useStaffTicket, useStaffReply, useStaffUpdateStatus } from "@/lib/hooks";
import { TicketThread } from "@/components/ticket-thread";
import { Button } from "@/components/ui/button";
import { LoadingState, ErrorState } from "@/components/states";
import type { TicketStatus } from "@/lib/types";

const nextStatuses: TicketStatus[] = ["OPEN", "PENDING", "CLOSED"];

function StaffTicketView({ id }: { id: string }) {
  const { data: ticket, isLoading, isError } = useStaffTicket(id);
  const reply = useStaffReply(id);
  const updateStatus = useStaffUpdateStatus(id);

  if (isLoading) return <LoadingState label="Loading ticket…" />;
  if (isError || !ticket) return <ErrorState message="Ticket not found." />;

  const statusActions = (
    <div className="flex gap-1" role="group" aria-label="Set ticket status">
      {nextStatuses
        .filter((s) => s !== ticket.status)
        .map((s) => (
          <Button
            key={s}
            variant="outline"
            size="sm"
            disabled={updateStatus.isPending}
            onClick={() => updateStatus.mutate(s)}
          >
            Mark {s.toLowerCase()}
          </Button>
        ))}
    </div>
  );

  return (
    <div className="space-y-4">
      <Link href="/staff/tickets" className="text-sm text-muted-foreground hover:text-foreground">
        ← All tickets
      </Link>
      <TicketThread
        ticket={ticket}
        sending={reply.isPending}
        actions={statusActions}
        onSend={(body) => reply.mutateAsync(body).then(() => undefined)}
      />
    </div>
  );
}

export default function StaffTicketDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = use(params);
  return (
    <RequireAuth requireStaff>
      <StaffTicketView id={id} />
    </RequireAuth>
  );
}
