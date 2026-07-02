"use client";

import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import type { Ticket } from "@/lib/types";

export function TicketThread({ ticket, staffView = false }: { ticket: Ticket; staffView?: boolean }) {
  const [draft, setDraft] = useState("");
  const [messages, setMessages] = useState(ticket.messages);

  return (
    <Card>
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <p className="text-sm font-semibold uppercase tracking-[0.25em] text-sky-300">{ticket.status}</p>
          <h1 className="mt-2 text-2xl font-black">{ticket.subject}</h1>
          {staffView && <p className="mt-1 text-sm text-slate-400">Opened by {ticket.userDisplayName}</p>}
        </div>
        <span className="rounded-full bg-slate-800 px-3 py-1 text-xs text-slate-300">#{ticket.id.slice(0, 8)}</span>
      </div>

      <ol className="mt-8 space-y-4" aria-label="Ticket messages">
        {messages.map((message) => (
          <li
            key={message.id}
            className={`rounded-2xl border p-4 ${
              message.staffMessage ? "border-sky-400/40 bg-sky-400/10" : "border-slate-800 bg-slate-950"
            }`}
          >
            <div className="flex items-center justify-between gap-3">
              <p className="font-semibold">{message.senderDisplayName}</p>
              <p className="text-xs text-slate-400">{message.staffMessage ? "Staff reply" : "User message"}</p>
            </div>
            <p className="mt-3 text-sm leading-6 text-slate-200">{message.body}</p>
          </li>
        ))}
      </ol>

      <form
        className="mt-6 flex flex-col gap-3"
        onSubmit={(event) => {
          event.preventDefault();
          if (!draft.trim()) return;
          setMessages((current) => [
            ...current,
            {
              id: `local-${current.length + 1}`,
              senderId: staffView ? "staff-local" : "user-local",
              senderDisplayName: staffView ? "Staff" : "You",
              staffMessage: staffView,
              body: draft,
              createdAt: new Date().toISOString(),
            },
          ]);
          setDraft("");
        }}
      >
        <label className="text-sm font-medium text-slate-200" htmlFor="reply">
          Reply
        </label>
        <textarea
          id="reply"
          value={draft}
          onChange={(event) => setDraft(event.target.value)}
          className="min-h-28 rounded-2xl border border-slate-700 bg-slate-950 p-3"
          placeholder={staffView ? "Reply as staff..." : "Send a message to staff..."}
        />
        <Button type="submit">Send message</Button>
      </form>
    </Card>
  );
}
