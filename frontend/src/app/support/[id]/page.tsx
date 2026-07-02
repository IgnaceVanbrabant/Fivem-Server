"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { apiFetch } from "@/lib/api";
import type { TicketDetail, TicketMessage } from "@/lib/types";
import { RequireAuth } from "@/components/require-auth";
import { ReplyForm } from "@/components/tickets/reply-form";
import { TicketStatusBadge, TicketThread } from "@/components/tickets/ticket-thread";
import { Alert } from "@/components/ui/alert";
import { Skeleton } from "@/components/ui/skeleton";

function TicketView() {
  const { id } = useParams<{ id: string }>();
  const queryClient = useQueryClient();

  const ticket = useQuery({
    queryKey: ["tickets", id],
    // The API resolves this via an ownership-scoped query: someone else's
    // ticket ID returns 404 here no matter what the URL says.
    queryFn: () => apiFetch<TicketDetail>(`/api/tickets/${id}`),
    enabled: !!id,
    refetchInterval: 10_000, // polling fallback; STOMP WebSocket is the upgrade path
  });

  const reply = useMutation({
    mutationFn: (body: string) =>
      apiFetch<TicketMessage>(`/api/tickets/${id}/messages`, { method: "POST", body: { body } }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["tickets", id] }),
  });

  if (ticket.isPending) {
    return (
      <div className="space-y-4">
        <Skeleton className="h-9 w-2/3" />
        <Skeleton className="h-32 w-full" />
        <Skeleton className="h-32 w-full" />
      </div>
    );
  }

  if (ticket.isError || !ticket.data) {
    return (
      <Alert variant="destructive">
        This ticket does not exist or you do not have access to it.{" "}
        <Link href="/support" className="underline">
          Back to support
        </Link>
      </Alert>
    );
  }

  const data = ticket.data;

  return (
    <>
      <div className="flex flex-wrap items-center gap-3">
        <h1 className="text-2xl font-bold tracking-tight" data-testid="ticket-title">
          {data.subject}
        </h1>
        <TicketStatusBadge status={data.status} />
      </div>

      <div className="mt-8">
        <TicketThread ticket={data} />
      </div>

      <div className="mt-8">
        {data.status === "CLOSED" ? (
          <Alert>This ticket is closed. Open a new one if you need more help.</Alert>
        ) : (
          <ReplyForm onSend={(body) => reply.mutateAsync(body)} />
        )}
      </div>
    </>
  );
}

export default function SupportTicketPage() {
  return (
    <RequireAuth>
      <div className="mx-auto max-w-3xl px-4 py-12">
        <Link href="/support" className="text-sm text-muted-foreground hover:text-primary">
          ← All tickets
        </Link>
        <div className="mt-4">
          <TicketView />
        </div>
      </div>
    </RequireAuth>
  );
}
