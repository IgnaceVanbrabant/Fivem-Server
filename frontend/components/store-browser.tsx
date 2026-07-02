"use client";

import { useQuery } from "@tanstack/react-query";
import Link from "next/link";
import { StoreItemCard } from "@/components/store-item-card";
import { Card } from "@/components/ui/card";
import { api } from "@/lib/api";

export function StoreBrowser({ category }: { category?: string }) {
  const categories = useQuery({ queryKey: ["categories"], queryFn: api.categories });
  const items = useQuery({ queryKey: ["store-items", category], queryFn: () => api.storeItems(category) });

  return (
    <div className="space-y-8">
      <div className="grid gap-3 md:grid-cols-4">
        {(categories.data ?? []).map((item) => (
          <Link key={item.slug} href={`/store/${item.slug}`}>
            <Card className="h-full hover:border-sky-400">
              <h2 className="font-bold">{item.displayName}</h2>
              <p className="mt-2 text-sm text-slate-400">{item.description}</p>
            </Card>
          </Link>
        ))}
      </div>
      {items.isLoading && <p className="text-slate-300">Loading catalog...</p>}
      {items.isError && <p className="text-red-200">Could not load store items.</p>}
      <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-4">
        {(items.data ?? []).map((item) => (
          <StoreItemCard key={item.id} item={item} />
        ))}
      </div>
      {items.data?.length === 0 && <p className="rounded-2xl border border-slate-800 p-6 text-slate-300">No items found.</p>}
    </div>
  );
}
