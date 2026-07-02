"use client";

import { useEffect, useState } from "react";
import { RequireAuth, roleLabel } from "@/components/require-auth";
import { useAuth } from "@/lib/auth-context";
import { useMyOrders, useUpdateProfile } from "@/lib/hooks";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { LoadingState, ErrorState, EmptyState } from "@/components/states";
import { formatDate, formatPrice } from "@/lib/utils";

function ProfileCard() {
  const { user } = useAuth();
  const updateProfile = useUpdateProfile();
  const [form, setForm] = useState({ displayName: "", discordId: "", fivemId: "" });
  const [saved, setSaved] = useState(false);

  useEffect(() => {
    if (user) {
      setForm({
        displayName: user.displayName ?? "",
        discordId: user.discordId ?? "",
        fivemId: user.fivemId ?? "",
      });
    }
  }, [user]);

  if (!user) return null;

  async function save(e: React.FormEvent) {
    e.preventDefault();
    setSaved(false);
    await updateProfile.mutateAsync(form);
    setSaved(true);
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle className="flex items-center gap-2">
          Profile <Badge>{roleLabel(user.roles)}</Badge>
        </CardTitle>
      </CardHeader>
      <CardContent>
        <form onSubmit={save} className="space-y-4">
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="space-y-1.5">
              <Label htmlFor="displayName">Display name</Label>
              <Input id="displayName" value={form.displayName} onChange={(e) => setForm((f) => ({ ...f, displayName: e.target.value }))} />
            </div>
            <div className="space-y-1.5">
              <Label>Username</Label>
              <Input value={user.username} disabled />
            </div>
            <div className="space-y-1.5">
              <Label htmlFor="discordId">Discord ID</Label>
              <Input id="discordId" value={form.discordId} placeholder="e.g. 123456789012345678" onChange={(e) => setForm((f) => ({ ...f, discordId: e.target.value }))} />
            </div>
            <div className="space-y-1.5">
              <Label htmlFor="fivemId">FiveM ID</Label>
              <Input id="fivemId" value={form.fivemId} placeholder="e.g. license:abcd1234" onChange={(e) => setForm((f) => ({ ...f, fivemId: e.target.value }))} />
            </div>
          </div>
          <div className="flex items-center gap-3">
            <Button type="submit" disabled={updateProfile.isPending}>
              {updateProfile.isPending ? "Saving…" : "Save changes"}
            </Button>
            {saved && <span className="text-sm text-emerald-400">Saved!</span>}
          </div>
        </form>
      </CardContent>
    </Card>
  );
}

function CharacterCard() {
  // Character data is mocked for the demo.
  return (
    <Card>
      <CardHeader>
        <CardTitle>Character (mocked)</CardTitle>
      </CardHeader>
      <CardContent className="grid grid-cols-2 gap-4 text-sm">
        <div>
          <p className="text-muted-foreground">Name</p>
          <p className="font-medium">Jordan Vance</p>
        </div>
        <div>
          <p className="text-muted-foreground">Cash</p>
          <p className="font-medium">$12,430</p>
        </div>
        <div>
          <p className="text-muted-foreground">Job</p>
          <p className="font-medium">Mechanic</p>
        </div>
        <div>
          <p className="text-muted-foreground">Playtime</p>
          <p className="font-medium">142 h</p>
        </div>
      </CardContent>
    </Card>
  );
}

function OrdersCard() {
  const orders = useMyOrders();
  return (
    <Card>
      <CardHeader>
        <CardTitle>Purchase history</CardTitle>
      </CardHeader>
      <CardContent>
        {orders.isLoading ? (
          <LoadingState label="Loading orders…" />
        ) : orders.isError ? (
          <ErrorState message="Could not load your orders." />
        ) : orders.data && orders.data.length > 0 ? (
          <ul className="divide-y divide-border">
            {orders.data.map((order) => (
              <li key={order.id} className="flex items-center justify-between py-3">
                <div>
                  <p className="font-medium">
                    {order.items.map((i) => `${i.name} ×${i.quantity}`).join(", ")}
                  </p>
                  <p className="text-xs text-muted-foreground">
                    {formatDate(order.createdAt)} · {order.paymentReference}
                  </p>
                </div>
                <div className="text-right">
                  <p className="font-semibold">{formatPrice(order.totalCents, order.currency)}</p>
                  <Badge tone={order.status === "PAID" ? "success" : "warning"}>{order.status}</Badge>
                </div>
              </li>
            ))}
          </ul>
        ) : (
          <EmptyState title="No purchases yet" description="Visit the store to grab some cosmetics." />
        )}
      </CardContent>
    </Card>
  );
}

export default function DashboardPage() {
  return (
    <RequireAuth>
      <div className="space-y-6">
        <h1 className="text-3xl font-bold">Dashboard</h1>
        <div className="grid gap-6 lg:grid-cols-2">
          <ProfileCard />
          <CharacterCard />
        </div>
        <OrdersCard />
      </div>
    </RequireAuth>
  );
}
