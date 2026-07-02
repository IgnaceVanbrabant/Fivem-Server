import { TicketThread } from "@/components/ticket-thread";
import { tickets } from "@/lib/mock-data";

export default async function StaffTicketDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const ticket = tickets.find((candidate) => candidate.id === id) ?? tickets[0];

  return (
    <div className="mx-auto max-w-4xl px-6 py-12">
      <TicketThread ticket={ticket} staffView />
    </div>
  );
}
