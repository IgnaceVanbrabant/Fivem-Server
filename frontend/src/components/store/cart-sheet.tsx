"use client";

import Image from "next/image";
import Link from "next/link";
import { useEffect, useRef, useState } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { Minus, Plus, ShoppingCart, Trash2 } from "lucide-react";
import { apiFetch, ApiError } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";
import { useCart } from "@/lib/cart-context";
import type { Order } from "@/lib/types";
import { formatPrice } from "@/lib/utils";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";

/**
 * Slide-over cart. Checkout posts every line to the EXISTING multi-line
 * /api/orders/checkout endpoint — prices are re-resolved server-side, so
 * nothing in this client-side cart is trusted by the backend.
 */
export function CartSheet() {
  const { lines, count, totalCents, isOpen, close, remove, setQuantity, clear } = useCart();
  const { user } = useAuth();
  const queryClient = useQueryClient();
  const [error, setError] = useState<string | null>(null);
  const [placedOrder, setPlacedOrder] = useState<Order | null>(null);
  const panelRef = useRef<HTMLDivElement>(null);

  const checkout = useMutation({
    mutationFn: () =>
      apiFetch<Order>("/api/orders/checkout", {
        method: "POST",
        body: { lines: lines.map((l) => ({ itemId: l.itemId, quantity: l.quantity })) },
      }),
    onSuccess: (order) => {
      setPlacedOrder(order);
      clear();
      queryClient.invalidateQueries({ queryKey: ["orders"] });
    },
    onError: (err) =>
      setError(err instanceof ApiError ? err.message : "Checkout failed. Please try again."),
  });

  // Close on Escape; move focus into the sheet when it opens.
  useEffect(() => {
    if (!isOpen) return;
    panelRef.current?.focus();
    const onKey = (e: KeyboardEvent) => {
      if (e.key === "Escape") close();
    };
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [isOpen, close]);

  // Reset transient state when the sheet closes (derived during render).
  const [prevOpen, setPrevOpen] = useState(isOpen);
  if (isOpen !== prevOpen) {
    setPrevOpen(isOpen);
    if (!isOpen) {
      setError(null);
      setPlacedOrder(null);
    }
  }

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50">
      {/* Backdrop */}
      <button
        type="button"
        aria-label="Close cart"
        onClick={close}
        className="absolute inset-0 bg-black/60 backdrop-blur-sm"
      />

      <div
        ref={panelRef}
        role="dialog"
        aria-modal="true"
        aria-label="Shopping cart"
        tabIndex={-1}
        className="animate-slide-in-right absolute inset-y-0 right-0 flex w-full max-w-md flex-col border-l border-border bg-night-900 shadow-[var(--shadow-e3)]"
      >
        <div className="flex items-center justify-between border-b border-border px-5 py-4">
          <h2 className="type-h3 flex items-center gap-2">
            <ShoppingCart aria-hidden className="h-5 w-5 text-primary" />
            Your cart
            {count > 0 && <span className="type-small text-muted-foreground">({count})</span>}
          </h2>
          <Button variant="ghost" size="sm" onClick={close}>
            Close
          </Button>
        </div>

        <div className="flex-1 overflow-y-auto px-5 py-4">
          {placedOrder ? (
            <Alert variant="success" data-testid="cart-success">
              Purchase complete (simulated) — order&nbsp;
              <span className="tnum font-semibold">#{placedOrder.id}</span>. See it in your{" "}
              <Link href="/dashboard" className="underline" onClick={close}>
                dashboard
              </Link>
              .
            </Alert>
          ) : lines.length === 0 ? (
            <div className="flex h-full flex-col items-center justify-center gap-3 text-center">
              <span className="flex h-14 w-14 items-center justify-center rounded-full border border-border bg-card">
                <ShoppingCart aria-hidden className="h-6 w-6 text-muted-foreground" />
              </span>
              <p className="font-medium">Your cart is empty</p>
              <p className="type-small max-w-[220px] text-muted-foreground">
                Browse the store and add items — checkout is simulated, no real payments.
              </p>
              <Link href="/store" className="text-sm text-primary hover:underline" onClick={close}>
                Browse the store
              </Link>
            </div>
          ) : (
            <ul className="space-y-4">
              {lines.map((line) => (
                <li key={line.itemId} className="flex gap-3" data-testid="cart-line">
                  <div className="relative h-16 w-24 shrink-0 overflow-hidden rounded-md border border-border bg-muted">
                    {line.imageUrl && (
                      <Image
                        src={line.imageUrl}
                        alt={line.name}
                        fill
                        sizes="96px"
                        className="object-cover"
                      />
                    )}
                  </div>
                  <div className="min-w-0 flex-1">
                    <p className="truncate text-sm font-medium">{line.name}</p>
                    <p className="tnum type-small text-primary">
                      {formatPrice(line.priceCents)}
                      {line.billingPeriodDays ? (
                        <span className="text-muted-foreground"> / {line.billingPeriodDays}d</span>
                      ) : null}
                    </p>
                    <div className="mt-1.5 flex items-center gap-1">
                      <button
                        type="button"
                        aria-label={`Decrease quantity of ${line.name}`}
                        onClick={() => setQuantity(line.itemId, line.quantity - 1)}
                        className="flex h-6 w-6 items-center justify-center rounded border border-border hover:border-primary/50 hover:text-primary"
                      >
                        <Minus aria-hidden className="h-3 w-3" />
                      </button>
                      <span className="tnum w-7 text-center text-sm">{line.quantity}</span>
                      <button
                        type="button"
                        aria-label={`Increase quantity of ${line.name}`}
                        onClick={() => setQuantity(line.itemId, line.quantity + 1)}
                        className="flex h-6 w-6 items-center justify-center rounded border border-border hover:border-primary/50 hover:text-primary"
                      >
                        <Plus aria-hidden className="h-3 w-3" />
                      </button>
                      <button
                        type="button"
                        aria-label={`Remove ${line.name} from cart`}
                        onClick={() => remove(line.itemId)}
                        className="ml-2 flex h-6 w-6 items-center justify-center rounded text-muted-foreground hover:text-danger"
                      >
                        <Trash2 aria-hidden className="h-3.5 w-3.5" />
                      </button>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </div>

        {!placedOrder && lines.length > 0 && (
          <div className="space-y-3 border-t border-border px-5 py-4">
            {error && <Alert variant="destructive">{error}</Alert>}
            <div className="flex items-center justify-between">
              <span className="text-sm text-muted-foreground">Total</span>
              <span className="tnum type-h3 text-primary">{formatPrice(totalCents)}</span>
            </div>
            {user ? (
              <Button
                className="w-full"
                size="lg"
                disabled={checkout.isPending}
                onClick={() => {
                  setError(null);
                  checkout.mutate();
                }}
                data-testid="cart-checkout"
              >
                {checkout.isPending ? "Processing…" : "Checkout (demo)"}
              </Button>
            ) : (
              <Link
                href="/login"
                onClick={close}
                className="inline-flex h-11 w-full items-center justify-center rounded-md bg-gradient-to-b from-brand-400 to-brand-500 text-sm font-semibold text-primary-foreground"
              >
                Sign in to check out
              </Link>
            )}
            <p className="type-caption text-center">
              Demo checkout — prices are verified server-side and no payment is collected.
            </p>
          </div>
        )}
      </div>
    </div>
  );
}
