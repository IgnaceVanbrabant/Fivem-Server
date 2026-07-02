"use client";

import { useState, type FormEvent } from "react";
import { useQuery } from "@tanstack/react-query";
import { apiFetch, ApiError } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";
import { fieldErrors, profileSchema } from "@/lib/schemas";
import type { Order, UserSelf } from "@/lib/types";
import { RequireAuth } from "@/components/require-auth";
import { Alert } from "@/components/ui/alert";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate, formatPrice } from "@/lib/utils";

// Character info is mocked — a real deployment would read this from the
// FiveM server's character database.
const mockCharacter = {
  name: "Riley 'Compass' Vega",
  job: "Mechanic at Harbor Garage",
  playtime: "214 hours",
  cash: "$8,420",
};

const statusVariant = { PAID: "success", PENDING: "warning", CANCELLED: "secondary", REFUNDED: "secondary" } as const;

function ProfileCard() {
  const { user, refreshUser } = useAuth();
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [saved, setSaved] = useState(false);
  const [saveError, setSaveError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  async function onSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setSaved(false);
    setSaveError(null);
    setErrors({});

    const data = Object.fromEntries(new FormData(e.currentTarget));
    const parsed = profileSchema.safeParse(data);
    if (!parsed.success) {
      setErrors(fieldErrors(parsed.error));
      return;
    }

    setSaving(true);
    try {
      // Note: the API only accepts these two fields on self-update; role,
      // email etc. are not bindable (mass-assignment protection).
      await apiFetch<UserSelf>("/api/users/me", { method: "PUT", body: parsed.data });
      await refreshUser();
      setSaved(true);
    } catch (err) {
      setSaveError(err instanceof ApiError ? err.message : "Could not save. Try again.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle>Linked accounts</CardTitle>
        <CardDescription>Connect your FiveM licence and Discord for in-game perks.</CardDescription>
      </CardHeader>
      <CardContent>
        <form onSubmit={onSubmit} className="space-y-4" noValidate>
          {saved && <Alert variant="success">Saved.</Alert>}
          {saveError && <Alert variant="destructive">{saveError}</Alert>}
          <div className="space-y-1.5">
            <Label htmlFor="fivemId">FiveM ID</Label>
            <Input
              id="fivemId"
              name="fivemId"
              defaultValue={user?.fivemId ?? ""}
              placeholder="license:abcd1234"
              aria-invalid={!!errors.fivemId}
            />
            {errors.fivemId && <p className="text-sm text-red-400">{errors.fivemId}</p>}
          </div>
          <div className="space-y-1.5">
            <Label htmlFor="discordId">Discord ID</Label>
            <Input
              id="discordId"
              name="discordId"
              defaultValue={user?.discordId ?? ""}
              placeholder="username or snowflake"
              aria-invalid={!!errors.discordId}
            />
            {errors.discordId && <p className="text-sm text-red-400">{errors.discordId}</p>}
          </div>
          <Button type="submit" disabled={saving}>
            {saving ? "Saving…" : "Save"}
          </Button>
        </form>
      </CardContent>
    </Card>
  );
}

function OrdersCard() {
  const orders = useQuery({
    queryKey: ["orders"],
    queryFn: () => apiFetch<Order[]>("/api/orders"),
  });

  return (
    <Card>
      <CardHeader>
        <CardTitle>Purchase history</CardTitle>
        <CardDescription>Only you (and staff, audited) can see these orders.</CardDescription>
      </CardHeader>
      <CardContent>
        {orders.isPending && (
          <div className="space-y-3">
            <Skeleton className="h-14 w-full" />
            <Skeleton className="h-14 w-full" />
          </div>
        )}
        {orders.isError && (
          <Alert variant="destructive">Could not load your orders right now.</Alert>
        )}
        {orders.data?.length === 0 && (
          <p className="text-sm text-muted-foreground">No purchases yet — browse the store.</p>
        )}
        <ul className="space-y-3">
          {orders.data?.map((order) => (
            <li
              key={order.id}
              className="flex flex-col gap-1 rounded-md border border-border p-3 text-sm"
              data-testid="order-row"
            >
              <div className="flex items-center justify-between">
                <span className="font-medium">Order #{order.id}</span>
                <Badge variant={statusVariant[order.status]}>{order.status}</Badge>
              </div>
              <span className="text-muted-foreground">
                {order.items.map((i) => `${i.itemName} ×${i.quantity}`).join(", ")}
              </span>
              <div className="flex items-center justify-between text-muted-foreground">
                <span>{formatDate(order.createdAt)}</span>
                <span className="font-semibold text-foreground">{formatPrice(order.totalCents)}</span>
              </div>
            </li>
          ))}
        </ul>
      </CardContent>
    </Card>
  );
}

export default function DashboardPage() {
  const { user } = useAuth();

  return (
    <RequireAuth>
      <div className="mx-auto max-w-6xl px-4 py-12">
        <div className="flex items-center gap-4">
          <span
            aria-hidden
            className="flex h-14 w-14 items-center justify-center rounded-2xl bg-gradient-to-br from-amber-400 to-orange-600 text-xl font-black text-black shadow-[0_0_24px_rgba(245,158,11,0.35)]"
          >
            {user?.username[0]?.toUpperCase() ?? "?"}
          </span>
          <div>
            <p className="text-sm font-semibold uppercase tracking-[0.25em] text-primary">
              Citizen dashboard
            </p>
            <h1 className="text-3xl font-black tracking-tight">
              Welcome back{user ? `, ${user.username}` : ""}
            </h1>
          </div>
        </div>
        <div className="mt-8 grid gap-6 lg:grid-cols-3">
          <div className="space-y-6 lg:col-span-2">
            <OrdersCard />
          </div>
          <div className="space-y-6">
            <Card>
              <CardHeader>
                <CardTitle>Character</CardTitle>
                <CardDescription>Demo data — synced from the game server in production.</CardDescription>
              </CardHeader>
              <CardContent>
                <dl className="space-y-2 text-sm">
                  <div className="flex justify-between">
                    <dt className="text-muted-foreground">Name</dt>
                    <dd>{mockCharacter.name}</dd>
                  </div>
                  <div className="flex justify-between">
                    <dt className="text-muted-foreground">Job</dt>
                    <dd>{mockCharacter.job}</dd>
                  </div>
                  <div className="flex justify-between">
                    <dt className="text-muted-foreground">Playtime</dt>
                    <dd>{mockCharacter.playtime}</dd>
                  </div>
                  <div className="flex justify-between">
                    <dt className="text-muted-foreground">Cash</dt>
                    <dd>{mockCharacter.cash}</dd>
                  </div>
                </dl>
              </CardContent>
            </Card>
            <ProfileCard />
          </div>
        </div>
      </div>
    </RequireAuth>
  );
}
