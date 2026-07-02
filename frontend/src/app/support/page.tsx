"use client";

import { useState } from "react";
import Link from "next/link";
import { RequireAuth } from "@/components/require-auth";
import { useMyTickets, useCreateTicket } from "@/lib/hooks";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { TicketStatusBadge } from "@/components/ticket-status-badge";
import { LoadingState, ErrorState, EmptyState } from "@/components/states";
import { formatDate } from "@/lib/utils";

function NewTicketForm() {
  const createTicket = useCreateTicket();
  const [subject, setSubject] = useState("");
  const [body, setBody] = useState("");
  const [error, setError] = useState<string | null>(null);

  async function submit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    if (!subject.trim() || !body.trim()) {
      setError("Subject and message are required.");
      return;
    }
    try {
      await createTicket.mutateAsync({ subject: subject.trim(), body: body.trim() });
      setSubject("");
      setBody("");
    } catch {
      setError("Could not create the ticket. Please try again.");
    }
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle>Open a support ticket</CardTitle>
      </CardHeader>
      <CardContent>
        <form onSubmit={submit} className="space-y-3">
          {error && <ErrorState message={error} />}
          <div className="space-y-1.5">
            <Label htmlFor="subject">Subject</Label>
            <Input id="subject" value={subject} onChange={(e) => setSubject(e.target.value)} maxLength={160} />
          </div>
          <div className="space-y-1.5">
            <Label htmlFor="body">How can we help?</Label>
            <Textarea id="body" value={body} onChange={(e) => setBody(e.target.value)} maxLength={5000} />
          </div>
          <Button type="submit" disabled={createTicket.isPending}>
            {createTicket.isPending ? "Submitting…" : "Submit ticket"}
          </Button>
        </form>
      </CardContent>
    </Card>
  );
}

function MyTicketList() {
  const tickets = useMyTickets();
  if (tickets.isLoading) return <LoadingState label="Loading your tickets…" />;
  if (tickets.isError) return <ErrorState message="Could not load your tickets." />;
  if (!tickets.data || tickets.data.length === 0) {
    return <EmptyState title="No tickets yet" description="Open one above if you need help." />;
  }
  return (
    <ul className="space-y-2">
      {tickets.data.map((t) => (
        <li key={t.id}>
          <Link
            href={`/support/${t.id}`}
            className="flex items-center justify-between rounded-lg border border-border bg-card p-4 hover:border-primary/50"
          >
            <div>
              <p className="font-medium">{t.subject}</p>
              <p className="text-xs text-muted-foreground">
                {t.messageCount} message(s) · updated {formatDate(t.updatedAt)}
              </p>
            </div>
            <TicketStatusBadge status={t.status} />
          </Link>
        </li>
      ))}
    </ul>
  );
}

export default function SupportPage() {
  return (
    <RequireAuth>
      <div className="space-y-6">
        <h1 className="text-3xl font-bold">Support</h1>
        <NewTicketForm />
        <section className="space-y-3">
          <h2 className="text-xl font-semibold">Your tickets</h2>
          <MyTicketList />
        </section>
      </div>
    </RequireAuth>
  );
}
