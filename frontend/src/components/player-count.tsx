"use client";

import { useQuery } from "@tanstack/react-query";
import { apiFetch } from "@/lib/api";
import type { ServerStatus } from "@/lib/types";

/**
 * Live player count widget. The backend endpoint is a stub that produces a
 * plausible day-cycle curve; a production build would proxy the real FiveM
 * server list API.
 */
export function PlayerCount() {
  const { data, isPending, isError } = useQuery({
    queryKey: ["server-status"],
    queryFn: () => apiFetch<ServerStatus>("/api/server/status"),
    refetchInterval: 30_000,
  });

  if (isPending) {
    return (
      <span className="text-sm text-muted-foreground" aria-live="polite">
        Checking server status…
      </span>
    );
  }
  if (isError || !data) {
    return (
      <span className="text-sm text-muted-foreground" aria-live="polite">
        Server status unavailable
      </span>
    );
  }

  return (
    <span className="inline-flex items-center gap-2 text-sm" aria-live="polite">
      <span
        aria-hidden
        className={`inline-block h-2 w-2 rounded-full ${data.online ? "bg-success-strong" : "bg-danger-strong"}`}
      />
      <strong>{data.players}</strong>
      <span className="text-muted-foreground">/ {data.maxPlayers} players in the city</span>
      {data.queue > 0 && <span className="text-muted-foreground">· {data.queue} in queue</span>}
    </span>
  );
}
