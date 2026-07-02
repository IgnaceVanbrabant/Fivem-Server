"use client";

import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Textarea } from "@/components/ui/textarea";
import { TicketStatusBadge } from "@/components/ticket-status-badge";
import { formatDate } from "@/lib/utils";
import { cn } from "@/lib/utils";
import type { TicketDetail } from "@/lib/types";

export function TicketThread({
  ticket,
  onSend,
  sending,
  actions,
}: {
  ticket: TicketDetail;
  onSend: (body: string) => Promise<void> | void;
  sending?: boolean;
  actions?: React.ReactNode;
}) {
  const [body, setBody] = useState("");

  async function submit(e: React.FormEvent) {
    e.preventDefault();
    if (!body.trim()) return;
    await onSend(body.trim());
    setBody("");
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold">{ticket.subject}</h1>
          <p className="text-sm text-muted-foreground">
            Opened by {ticket.ownerName} · {formatDate(ticket.createdAt)}
          </p>
        </div>
        <div className="flex items-center gap-3">
          <TicketStatusBadge status={ticket.status} />
          {actions}
        </div>
      </div>

      <ul className="space-y-3" aria-label="Conversation">
        {ticket.messages.map((m) => (
          <li
            key={m.id}
            className={cn(
              "rounded-lg border p-4",
              m.fromStaff ? "border-primary/30 bg-primary/5" : "border-border bg-card",
            )}
          >
            <div className="mb-1 flex items-center justify-between text-xs text-muted-foreground">
              <span className="font-medium text-foreground">
                {m.senderName} {m.fromStaff && <span className="text-primary">(Staff)</span>}
              </span>
              <span>{formatDate(m.createdAt)}</span>
            </div>
            <p className="whitespace-pre-wrap text-sm">{m.body}</p>
          </li>
        ))}
      </ul>

      {ticket.status !== "CLOSED" ? (
        <form onSubmit={submit} className="space-y-2">
          <label htmlFor="reply" className="text-sm font-medium">
            Reply
          </label>
          <Textarea
            id="reply"
            value={body}
            onChange={(e) => setBody(e.target.value)}
            placeholder="Type your message…"
            required
          />
          <div className="flex justify-end">
            <Button type="submit" disabled={sending || !body.trim()}>
              {sending ? "Sending…" : "Send message"}
            </Button>
          </div>
        </form>
      ) : (
        <p className="rounded-md border border-border bg-secondary/40 p-3 text-sm text-muted-foreground">
          This ticket is closed. Sending a new message will re-open it.
        </p>
      )}
    </div>
  );
}
