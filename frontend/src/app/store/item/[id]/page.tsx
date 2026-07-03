"use client";

import Image from "next/image";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { Suspense, useState } from "react";
import { useMutation, useQuery } from "@tanstack/react-query";
import { ShoppingCart } from "lucide-react";
import { apiFetch, ApiError } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";
import { useCart } from "@/lib/cart-context";
import type { Order, StoreItem } from "@/lib/types";
import { StoreShell } from "@/components/store/store-shell";
import { Alert } from "@/components/ui/alert";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { formatPrice } from "@/lib/utils";

function ItemDetail() {
  const { id } = useParams<{ id: string }>();
  const router = useRouter();
  const { user } = useAuth();
  const cart = useCart();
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
      <div className="grid gap-8 md:grid-cols-2">
        <Skeleton className="aspect-[16/10] w-full rounded-xl" />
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
      <div className="py-16 text-center">
        <h1 className="type-h2">Item not found</h1>
        <p className="mt-2 text-muted-foreground">It may have been removed from the catalog.</p>
        <Link href="/store" className="mt-6 inline-block text-primary hover:underline">
          ← Back to the store
        </Link>
      </div>
    );
  }

  const data = item.data;

  return (
    <>
      <nav aria-label="Breadcrumb" className="type-small mb-6 text-muted-foreground">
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
        <div className="relative aspect-[16/10] overflow-hidden rounded-xl border border-border bg-muted shadow-[var(--shadow-e2)]">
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
            <h1 className="type-h1">{data.name}</h1>
            <Badge variant="secondary">{data.itemType}</Badge>
          </div>
          <p className="mt-4 leading-relaxed text-muted-foreground">{data.description}</p>

          <div className="mt-6 rounded-lg border border-primary/25 bg-primary/5 px-5 py-4">
            <p className="tnum type-h2 text-primary">
              {formatPrice(data.priceCents)}
              {data.billingPeriodDays && (
                <span className="text-base font-normal text-muted-foreground">
                  {" "}
                  / {data.billingPeriodDays} days
                </span>
              )}
            </p>
            {data.itemType === "SUBSCRIPTION" && (
              <p className="type-small mt-1 text-muted-foreground">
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
              <div className="flex flex-wrap gap-3">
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
                <Button
                  size="lg"
                  variant="outline"
                  onClick={() => cart.add(data)}
                  data-testid="add-to-cart"
                >
                  <ShoppingCart aria-hidden className="h-4 w-4" />
                  Add to cart
                </Button>
              </div>
              <p className="type-caption">
                This is a portfolio demo — no payment is collected. A production build would hand
                off to Tebex checkout here.
              </p>
            </div>
          )}
        </div>
      </div>
    </>
  );
}

export default function StoreItemPage() {
  return (
    <Suspense fallback={null}>
      <StoreShell>
        <ItemDetail />
      </StoreShell>
    </Suspense>
  );
}
