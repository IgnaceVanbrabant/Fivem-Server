"use client";

import type { TicketDetail } from "@/lib/types";
import { Badge } from "@/components/ui/badge";
import { cn, formatDate } from "@/lib/utils";

const statusVariant = { OPEN: "success", PENDING: "warning", CLOSED: "secondary" } as const;

export function TicketStatusBadge({ status }: { status: TicketDetail["status"] }) {
  return <Badge variant={statusVariant[status]}>{status}</Badge>;
}

/**
 * Renders a ticket conversation. Used by both the user view (/support/[id])
 * and the staff view (/staff/tickets/[id]); the API decides what the caller
 * is allowed to see — this component just renders it.
 */
export function TicketThread({ ticket }: { ticket: TicketDetail }) {
  return (
    <ol className="space-y-4" aria-label="Ticket conversation">
      {ticket.messages.map((message) => (
        <li
          key={message.id}
          className={cn(
            "max-w-[85%] rounded-xl border p-4 shadow-[0_4px_16px_rgba(0,0,0,0.25)]",
            message.fromStaff
              ? "rounded-bl-sm border-primary/40 bg-gradient-to-br from-primary/10 to-primary/5"
              : "ml-auto rounded-br-sm border-border bg-card",
          )}
          data-testid="ticket-message"
        >
          <div className="mb-1 flex items-center gap-2 text-xs text-muted-foreground">
            <span className="font-semibold text-foreground">{message.sender.username}</span>
            {message.fromStaff && <Badge variant="default">Staff</Badge>}
            <time dateTime={message.createdAt}>{formatDate(message.createdAt)}</time>
          </div>
          <p className="whitespace-pre-wrap text-sm leading-relaxed">{message.body}</p>
        </li>
      ))}
    </ol>
  );
}
