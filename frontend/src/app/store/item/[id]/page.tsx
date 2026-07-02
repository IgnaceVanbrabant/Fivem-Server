"use client";

import { use, useState } from "react";
import Image from "next/image";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useStoreItem, useCreateOrder } from "@/lib/hooks";
import { useAuth } from "@/lib/auth-context";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { LoadingState, ErrorState } from "@/components/states";
import { formatPrice } from "@/lib/utils";

export default function ItemDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = use(params);
  const { user } = useAuth();
  const router = useRouter();
  const { data: item, isLoading, isError } = useStoreItem(id);
  const createOrder = useCreateOrder();
  const [placed, setPlaced] = useState<string | null>(null);

  if (isLoading) return <LoadingState label="Loading item…" />;
  if (isError || !item) return <ErrorState message="This item could not be found." />;

  async function buyNow() {
    if (!user) {
      router.push("/login");
      return;
    }
    // Mock checkout: creates a PENDING order. A real Tebex webhook would flip
    // it to PAID (see backend TebexWebhookController).
    const order = await createOrder.mutateAsync([{ storeItemId: item!.id, quantity: 1 }]);
    setPlaced(order.paymentReference ?? `#${order.id}`);
  }

  return (
    <div className="mx-auto max-w-4xl">
      <Link href="/store" className="text-sm text-muted-foreground hover:text-foreground">
        ← Back to store
      </Link>

      <div className="mt-4 grid gap-8 md:grid-cols-2">
        <div className="relative aspect-video overflow-hidden rounded-lg border border-border bg-muted">
          {item.imageUrl && (
            <Image src={item.imageUrl} alt={item.name} fill sizes="(max-width: 768px) 100vw, 50vw" className="object-cover" />
          )}
        </div>

        <div className="space-y-4">
          <div className="flex items-center gap-2">
            <h1 className="text-3xl font-bold">{item.name}</h1>
            <Badge tone="neutral">{item.kind}</Badge>
          </div>
          <p className="text-2xl font-bold text-primary">{formatPrice(item.priceCents, item.currency)}</p>
          {item.description && <p className="text-muted-foreground">{item.description}</p>}

          {item.kind === "subscription" && (
            <p className="rounded-md border border-border bg-secondary/40 p-3 text-sm text-muted-foreground">
              Subscriptions are cosmetic / quality-of-life only (e.g. queue priority, name color).
              They provide no gameplay advantage.
            </p>
          )}

          {placed ? (
            <div className="rounded-md border border-emerald-500/40 bg-emerald-500/10 p-4 text-sm" role="status">
              <p className="font-medium text-emerald-400">Mock checkout complete!</p>
              <p className="mt-1 text-muted-foreground">
                Order reference <code>{placed}</code> created (status: PENDING). View it in your{" "}
                <Link href="/dashboard" className="text-primary underline">dashboard</Link>.
              </p>
            </div>
          ) : (
            <Button size="lg" onClick={buyNow} disabled={createOrder.isPending}>
              {createOrder.isPending ? "Processing…" : user ? "Buy now (mock checkout)" : "Log in to buy"}
            </Button>
          )}
          {createOrder.isError && <ErrorState message="Checkout failed. Please try again." />}
        </div>
      </div>
    </div>
  );
}
