"use client";

import { useQuery } from "@tanstack/react-query";
import { TicketThread } from "@/components/ticket-thread";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { useAuth } from "@/lib/auth";
import { api } from "@/lib/api";

export function SupportView() {
  const { accessToken } = useAuth();
  const ticketQuery = useQuery({ queryKey: ["tickets", accessToken], queryFn: () => api.tickets(accessToken) });
  const firstTicket = ticketQuery.data?.[0];

  return (
    <div className="mx-auto grid max-w-7xl gap-8 px-6 py-12 lg:grid-cols-[0.85fr_1.15fr]">
      <Card>
        <h1 className="text-3xl font-black">Chat with staff</h1>
        <p className="mt-3 text-sm leading-6 text-slate-300">
          Users create and view only their own tickets. Staff all-ticket access is isolated under `/api/staff/**`.
          Polling via React Query is implemented here; STOMP/SockJS can be added for live updates.
        </p>
        <form className="mt-6 space-y-4" onSubmit={(event) => event.preventDefault()}>
          <input className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3 py-2" placeholder="Subject" />
          <textarea className="min-h-36 w-full rounded-xl border border-slate-700 bg-slate-950 px-3 py-2" placeholder="How can staff help?" />
          <Button type="submit">Create ticket</Button>
        </form>
      </Card>
      {ticketQuery.isLoading && <p>Loading tickets...</p>}
      {firstTicket ? <TicketThread ticket={firstTicket} /> : <Card>No support tickets yet.</Card>}
    </div>
  );
}
