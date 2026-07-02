"use client";

import Link from "next/link";
import { useQuery } from "@tanstack/react-query";
import { apiFetch } from "@/lib/api";
import type { StoreCategory, StoreItem } from "@/lib/types";
import { ItemCard } from "@/components/store/item-card";
import { Alert } from "@/components/ui/alert";
import { Skeleton } from "@/components/ui/skeleton";

export default function StorePage() {
  const categories = useQuery({
    queryKey: ["store", "categories"],
    queryFn: () => apiFetch<StoreCategory[]>("/api/store/categories"),
  });
  const items = useQuery({
    queryKey: ["store", "items"],
    queryFn: () => apiFetch<StoreItem[]>("/api/store/items"),
  });

  return (
    <div className="mx-auto max-w-6xl px-4 py-12">
      <div className="relative overflow-hidden rounded-2xl border border-border bg-gradient-to-br from-secondary/60 to-background p-8 md:p-12">
        <div
          aria-hidden
          className="absolute inset-0 bg-[radial-gradient(ellipse_at_top_right,rgba(245,158,11,0.14),transparent_55%)]"
        />
        <div className="relative">
          <p className="text-sm font-semibold uppercase tracking-[0.25em] text-primary">
            Horizon store
          </p>
          <h1 className="mt-2 text-4xl font-black tracking-tight md:text-5xl">Store</h1>
          <p className="mt-3 max-w-2xl leading-relaxed text-muted-foreground">
            Support the server and personalise your story. Subscriptions grant queue priority and
            cosmetics only — gameplay stays fair for everyone.{" "}
            <span className="text-foreground/80">Demo store: checkout is simulated.</span>
          </p>
        </div>
      </div>

      {/* Category chips */}
      <nav aria-label="Store categories" className="mt-8 flex flex-wrap gap-2">
        {categories.isPending &&
          Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-9 w-32 rounded-full" />
          ))}
        {categories.data?.map((c) => (
          <Link
            key={c.slug}
            href={`/store/${c.slug}`}
            className="rounded-full border border-border bg-card px-4 py-1.5 text-sm font-medium transition-colors hover:border-primary/60 hover:bg-primary/10 hover:text-primary"
          >
            {c.name}
          </Link>
        ))}
      </nav>

      {items.isError && (
        <Alert variant="destructive" className="mt-8">
          Could not load the store right now. Please try again shortly.
        </Alert>
      )}

      <div className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
        {items.isPending &&
          Array.from({ length: 6 }).map((_, i) => <Skeleton key={i} className="h-72 w-full" />)}
        {items.data?.map((item) => (
          <ItemCard key={item.id} item={item} />
        ))}
      </div>

      {items.data?.length === 0 && (
        <p className="mt-12 text-center text-muted-foreground">The store is currently empty.</p>
      )}
    </div>
  );
}
