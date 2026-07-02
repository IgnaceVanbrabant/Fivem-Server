"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { apiFetch } from "@/lib/api";
import type { TicketDetail, TicketMessage, TicketStatus } from "@/lib/types";
import { RequireStaff } from "@/components/require-auth";
import { ReplyForm } from "@/components/tickets/reply-form";
import { TicketStatusBadge, TicketThread } from "@/components/tickets/ticket-thread";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";

function StaffTicketView() {
  const { id } = useParams<{ id: string }>();
  const queryClient = useQueryClient();

  const ticket = useQuery({
    queryKey: ["staff", "tickets", "detail", id],
    queryFn: () => apiFetch<TicketDetail>(`/api/staff/tickets/${id}`),
    enabled: !!id,
    refetchInterval: 10_000,
  });

  const reply = useMutation({
    mutationFn: (body: string) =>
      apiFetch<TicketMessage>(`/api/staff/tickets/${id}/messages`, {
        method: "POST",
        body: { body },
      }),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: ["staff", "tickets", "detail", id] }),
  });

  const setStatus = useMutation({
    mutationFn: (status: TicketStatus) =>
      apiFetch<TicketDetail>(`/api/staff/tickets/${id}/status`, {
        method: "PATCH",
        body: { status },
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["staff", "tickets"] });
    },
  });

  if (ticket.isPending) {
    return (
      <div className="space-y-4">
        <Skeleton className="h-9 w-2/3" />
        <Skeleton className="h-32 w-full" />
      </div>
    );
  }

  if (ticket.isError || !ticket.data) {
    return <Alert variant="destructive">Ticket not found.</Alert>;
  }

  const data = ticket.data;

  return (
    <>
      <div className="flex flex-wrap items-center gap-3">
        <h1 className="text-2xl font-bold tracking-tight">{data.subject}</h1>
        <TicketStatusBadge status={data.status} />
      </div>
      <p className="mt-1 text-sm text-muted-foreground">
        Opened by <span className="text-foreground">{data.owner.username}</span> · ticket #{data.id}
      </p>

      <div className="mt-4 flex gap-2">
        {data.status !== "CLOSED" ? (
          <Button
            size="sm"
            variant="outline"
            onClick={() => setStatus.mutate("CLOSED")}
            disabled={setStatus.isPending}
          >
            Close ticket
          </Button>
        ) : (
          <Button
            size="sm"
            variant="outline"
            onClick={() => setStatus.mutate("OPEN")}
            disabled={setStatus.isPending}
          >
            Reopen ticket
          </Button>
        )}
      </div>

      <div className="mt-8">
        <TicketThread ticket={data} />
      </div>

      <div className="mt-8">
        <ReplyForm onSend={(body) => reply.mutateAsync(body)} label="Reply as staff" />
      </div>
    </>
  );
}

export default function StaffTicketDetailPage() {
  return (
    <RequireStaff>
      <div className="mx-auto max-w-3xl px-4 py-12">
        <Link href="/staff/tickets" className="text-sm text-muted-foreground hover:text-primary">
          ← Support queue
        </Link>
        <div className="mt-4">
          <StaffTicketView />
        </div>
      </div>
    </RequireStaff>
  );
}
