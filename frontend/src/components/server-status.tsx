"use client";

import { useQuery } from "@tanstack/react-query";
import { api } from "@/lib/api";
import type { ServerStatus } from "@/lib/types";
import { Badge } from "@/components/ui/badge";

export function ServerStatusPill() {
  const { data, isLoading, isError } = useQuery({
    queryKey: ["server-status"],
    queryFn: () => api.get<ServerStatus>("/public/server-status"),
    refetchInterval: 15_000,
  });

  if (isLoading) {
    return <Badge tone="muted">Checking server…</Badge>;
  }
  if (isError || !data) {
    return <Badge tone="muted">Status unavailable</Badge>;
  }
  return (
    <Badge tone={data.online ? "success" : "muted"}>
      {data.online ? "Online" : "Offline"} · {data.players}/{data.maxPlayers} players
    </Badge>
  );
}
