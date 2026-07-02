"use client";

import { use } from "react";
import Link from "next/link";
import { RequireAuth } from "@/components/require-auth";
import { useMyTicket, useAddMyMessage } from "@/lib/hooks";
import { TicketThread } from "@/components/ticket-thread";
import { LoadingState, ErrorState } from "@/components/states";

function TicketView({ id }: { id: string }) {
  const { data: ticket, isLoading, isError, error } = useMyTicket(id);
  const addMessage = useAddMyMessage(id);

  if (isLoading) return <LoadingState label="Loading ticket…" />;
  if (isError || !ticket) {
    // A 404 here also covers the case where the id belongs to another user —
    // the backend never discloses another user's ticket.
    return (
      <div className="space-y-4">
        <ErrorState message={(error as Error)?.message || "Ticket not found."} />
        <Link href="/support" className="text-sm text-primary underline">
          ← Back to support
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-4">
      <Link href="/support" className="text-sm text-muted-foreground hover:text-foreground">
        ← Back to support
      </Link>
      <TicketThread
        ticket={ticket}
        sending={addMessage.isPending}
        onSend={(body) => addMessage.mutateAsync(body).then(() => undefined)}
      />
    </div>
  );
}

export default function SupportTicketPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = use(params);
  return (
    <RequireAuth>
      <TicketView id={id} />
    </RequireAuth>
  );
}
