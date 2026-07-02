"use client";

import Image from "next/image";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { useState } from "react";
import { useMutation, useQuery } from "@tanstack/react-query";
import { apiFetch, ApiError } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";
import type { Order, StoreItem } from "@/lib/types";
import { Alert } from "@/components/ui/alert";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { formatPrice } from "@/lib/utils";

export default function StoreItemPage() {
  const { id } = useParams<{ id: string }>();
  const router = useRouter();
  const { user } = useAuth();
  const [purchaseError, setPurchaseError] = useState<string | null>(null);
  const [order, setOrder] = useState<Order | null>(null);

  const item = useQuery({
    queryKey: ["store", "item", id],
    queryFn: () => apiFetch<StoreItem>(`/api/store/items/${id}`),
    enabled: !!id,
  });

  // MOCK checkout: the demo backend simulates the payment and marks the
  // order PAID immediately. A real deployment would redirect to Tebex here.
  const checkout = useMutation({
    mutationFn: () =>
      apiFetch<Order>("/api/orders/checkout", {
        method: "POST",
        body: { lines: [{ itemId: Number(id), quantity: 1 }] },
      }),
    onSuccess: (created) => setOrder(created),
    onError: (err) =>
      setPurchaseError(err instanceof ApiError ? err.message : "Purchase failed. Try again."),
  });

  if (item.isPending) {
    return (
      <div className="mx-auto grid max-w-5xl gap-8 px-4 py-12 md:grid-cols-2">
        <Skeleton className="aspect-[16/10] w-full" />
        <div className="space-y-4">
          <Skeleton className="h-9 w-2/3" />
          <Skeleton className="h-24 w-full" />
          <Skeleton className="h-12 w-40" />
        </div>
      </div>
    );
  }

  if (item.isError || !item.data) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-24 text-center">
        <h1 className="text-2xl font-bold">Item not found</h1>
        <p className="mt-2 text-muted-foreground">It may have been removed from the catalog.</p>
        <Link href="/store" className="mt-6 inline-block text-primary hover:underline">
          ← Back to the store
        </Link>
      </div>
    );
  }

  const data = item.data;

  return (
    <div className="mx-auto max-w-5xl px-4 py-12">
      <nav aria-label="Breadcrumb" className="mb-6 text-sm text-muted-foreground">
        <Link href="/store" className="hover:text-primary">
          Store
        </Link>{" "}
        /{" "}
        <Link href={`/store/${data.categorySlug}`} className="hover:text-primary">
          {data.categoryName}
        </Link>{" "}
        / <span className="text-foreground">{data.name}</span>
      </nav>

      <div className="grid gap-10 md:grid-cols-2">
        <div className="relative aspect-[16/10] overflow-hidden rounded-xl border border-border bg-muted shadow-[0_16px_48px_rgba(0,0,0,0.45)]">
          {data.imageUrl && (
            <Image
              src={data.imageUrl}
              alt={data.name}
              fill
              sizes="(max-width: 768px) 100vw, 50vw"
              className="object-cover"
              priority
            />
          )}
          <div
            aria-hidden
            className="absolute inset-0 bg-gradient-to-t from-black/40 via-transparent to-transparent"
          />
        </div>

        <div>
          <div className="flex items-center gap-3">
            <h1 className="text-3xl font-black tracking-tight md:text-4xl">{data.name}</h1>
            <Badge variant="secondary">{data.itemType}</Badge>
          </div>
          <p className="mt-4 leading-relaxed text-muted-foreground">{data.description}</p>

          <div className="mt-6 rounded-lg border border-primary/25 bg-primary/5 px-5 py-4">
            <p className="text-3xl font-black text-primary">
              {formatPrice(data.priceCents)}
              {data.billingPeriodDays && (
                <span className="text-base font-normal text-muted-foreground">
                  {" "}
                  / {data.billingPeriodDays} days
                </span>
              )}
            </p>
            {data.itemType === "SUBSCRIPTION" && (
              <p className="mt-1 text-sm text-muted-foreground">
                Queue priority and cosmetic perks only — no gameplay advantages.
              </p>
            )}
          </div>

          {order ? (
            <Alert variant="success" className="mt-6" data-testid="purchase-success">
              Purchase complete (simulated). Order #{order.id} — view it in your{" "}
              <Link href="/dashboard" className="underline">
                dashboard
              </Link>
              .
            </Alert>
          ) : (
            <div className="mt-6 space-y-3">
              {purchaseError && <Alert variant="destructive">{purchaseError}</Alert>}
              {user ? (
                <Button
                  size="lg"
                  onClick={() => checkout.mutate()}
                  disabled={checkout.isPending}
                  data-testid="buy-button"
                >
                  {checkout.isPending ? "Processing…" : "Buy now (demo checkout)"}
                </Button>
              ) : (
                <Button size="lg" onClick={() => router.push("/login")}>
                  Sign in to purchase
                </Button>
              )}
              <p className="text-xs text-muted-foreground">
                This is a portfolio demo — no payment is collected. A production build would hand
                off to Tebex checkout here.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
