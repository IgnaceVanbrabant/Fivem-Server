import { Badge } from "@/components/ui/badge";
import type { TicketStatus } from "@/lib/types";

const tone: Record<TicketStatus, "success" | "warning" | "muted"> = {
  OPEN: "success",
  PENDING: "warning",
  CLOSED: "muted",
};

export function TicketStatusBadge({ status }: { status: TicketStatus }) {
  return <Badge tone={tone[status]}>{status}</Badge>;
}
