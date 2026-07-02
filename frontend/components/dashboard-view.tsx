"use client";

import { useQuery } from "@tanstack/react-query";
import { Card } from "@/components/ui/card";
import { useAuth } from "@/lib/auth";
import { api } from "@/lib/api";

export function DashboardView() {
  const { accessToken, user } = useAuth();
  const orderQuery = useQuery({ queryKey: ["orders", accessToken], queryFn: () => api.orders(accessToken) });

  return (
    <div className="mx-auto max-w-6xl px-6 py-12">
      <h1 className="text-4xl font-black">Dashboard</h1>
      <div className="mt-8 grid gap-6 lg:grid-cols-[0.8fr_1.2fr]">
        <Card>
          <h2 className="text-xl font-bold">Character links</h2>
          <dl className="mt-5 space-y-3 text-sm">
            <div>
              <dt className="text-slate-400">Account</dt>
              <dd>{user?.email ?? "demo@redwood.local"}</dd>
            </div>
            <div>
              <dt className="text-slate-400">FiveM ID</dt>
              <dd>{user?.fivemId ?? "mock-license:demo"}</dd>
            </div>
            <div>
              <dt className="text-slate-400">Discord ID</dt>
              <dd>{user?.discordId ?? "mock-discord-1234"}</dd>
            </div>
          </dl>
        </Card>
        <Card>
          <h2 className="text-xl font-bold">Purchase history</h2>
          {orderQuery.isLoading && <p className="mt-4 text-slate-300">Loading orders...</p>}
          <div className="mt-4 space-y-4">
            {(orderQuery.data ?? []).map((order) => (
              <article key={order.id} className="rounded-2xl border border-slate-800 p-4">
                <div className="flex justify-between gap-3">
                  <p className="font-semibold">{order.id}</p>
                  <p className="text-sky-300">${order.totalAmount.toFixed(2)}</p>
                </div>
                <p className="mt-1 text-sm text-slate-400">{order.status}</p>
              </article>
            ))}
          </div>
        </Card>
      </div>
    </div>
  );
}
