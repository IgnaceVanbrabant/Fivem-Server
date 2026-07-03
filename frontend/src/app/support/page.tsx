"use client";

import Link from "next/link";
import { useState, type FormEvent } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { apiFetch, ApiError } from "@/lib/api";
import { fieldErrors, newTicketSchema } from "@/lib/schemas";
import type { TicketDetail, TicketSummary } from "@/lib/types";
import { RequireAuth } from "@/components/require-auth";
import { TicketStatusBadge } from "@/components/tickets/ticket-thread";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Skeleton } from "@/components/ui/skeleton";
import { Textarea } from "@/components/ui/textarea";
import { formatDate } from "@/lib/utils";

function NewTicketForm() {
  const queryClient = useQueryClient();
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [formError, setFormError] = useState<string | null>(null);

  const create = useMutation({
    mutationFn: (input: { subject: string; message: string }) =>
      apiFetch<TicketDetail>("/api/tickets", { method: "POST", body: input }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["tickets"] }),
  });

  async function onSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setErrors({});
    setFormError(null);
    const form = e.currentTarget;
    const data = Object.fromEntries(new FormData(form));
    const parsed = newTicketSchema.safeParse(data);
    if (!parsed.success) {
      setErrors(fieldErrors(parsed.error));
      return;
    }
    try {
      await create.mutateAsync(parsed.data);
      form.reset();
    } catch (err) {
      setFormError(err instanceof ApiError ? err.message : "Could not create the ticket.");
    }
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle>Open a ticket</CardTitle>
        <CardDescription>Staff typically respond within 24 hours.</CardDescription>
      </CardHeader>
      <CardContent>
        <form onSubmit={onSubmit} className="space-y-4" noValidate aria-label="New ticket form">
          {formError && <Alert variant="destructive">{formError}</Alert>}
          <div className="space-y-1.5">
            <Label htmlFor="subject">Subject</Label>
            <Input
              id="subject"
              name="subject"
              placeholder="Short summary"
              aria-invalid={!!errors.subject}
              data-testid="ticket-subject"
            />
            {errors.subject && <p className="text-sm text-red-400">{errors.subject}</p>}
          </div>
          <div className="space-y-1.5">
            <Label htmlFor="message">Message</Label>
            <Textarea
              id="message"
              name="message"
              placeholder="Describe the issue…"
              aria-invalid={!!errors.message}
              data-testid="ticket-message-input"
            />
            {errors.message && <p className="text-sm text-red-400">{errors.message}</p>}
          </div>
          <Button type="submit" disabled={create.isPending} data-testid="ticket-submit">
            {create.isPending ? "Creating…" : "Create ticket"}
          </Button>
        </form>
      </CardContent>
    </Card>
  );
}

function TicketList() {
  const tickets = useQuery({
    queryKey: ["tickets"],
    queryFn: () => apiFetch<TicketSummary[]>("/api/tickets"),
    // Simple polling keeps the list fresh; a WebSocket (STOMP) upgrade is the
    // documented alternative for true real-time.
    refetchInterval: 15_000,
  });

  return (
    <Card>
      <CardHeader>
        <CardTitle>Your tickets</CardTitle>
        <CardDescription>You can only ever see your own tickets.</CardDescription>
      </CardHeader>
      <CardContent>
        {tickets.isPending && (
          <div className="space-y-3">
            <Skeleton className="h-14 w-full" />
            <Skeleton className="h-14 w-full" />
          </div>
        )}
        {tickets.isError && <Alert variant="destructive">Could not load your tickets.</Alert>}
        {tickets.data?.length === 0 && (
          <p className="text-sm text-muted-foreground">No tickets yet.</p>
        )}
        <ul className="space-y-2">
          {tickets.data?.map((t) => (
            <li key={t.id}>
              <Link
                href={`/support/${t.id}`}
                className="flex items-center justify-between gap-3 rounded-md border border-border p-3 text-sm hover:border-primary"
                data-testid="ticket-row"
              >
                <div>
                  <p className="font-medium">{t.subject}</p>
                  <p className="text-xs text-muted-foreground">Updated {formatDate(t.updatedAt)}</p>
                </div>
                <TicketStatusBadge status={t.status} />
              </Link>
            </li>
          ))}
        </ul>
      </CardContent>
    </Card>
  );
}

export default function SupportPage() {
  return (
    <RequireAuth>
      <div className="mx-auto max-w-6xl px-4 py-12">
        <p className="text-sm font-semibold uppercase tracking-[0.25em] text-primary">
          We&apos;ve got your back
        </p>
        <h1 className="mt-2 text-3xl font-black tracking-tight">Support</h1>
        <p className="mt-2 max-w-xl leading-relaxed text-muted-foreground">
          Chat with the staff team about refunds, reports, or anything else.
        </p>
        <div className="mt-8 grid gap-6 lg:grid-cols-2">
          <NewTicketForm />
          <TicketList />
        </div>
      </div>
    </RequireAuth>
  );
}
