"use client";

import Link from "next/link";
import { useCategories, useStoreItems } from "@/lib/hooks";
import { StoreItemCard } from "@/components/store-item-card";
import { LoadingState, ErrorState, EmptyState } from "@/components/states";
import { cn } from "@/lib/utils";

export function StoreBrowser({ activeCategory }: { activeCategory?: string }) {
  const categories = useCategories();
  const items = useStoreItems(activeCategory);

  return (
    <div className="space-y-6">
      <nav className="flex flex-wrap gap-2" aria-label="Store categories">
        <Link
          href="/store"
          className={cn(
            "rounded-full border px-4 py-1.5 text-sm",
            !activeCategory ? "border-primary bg-primary/10 text-primary" : "border-border text-muted-foreground hover:text-foreground",
          )}
        >
          All
        </Link>
        {categories.data?.map((cat) => (
          <Link
            key={cat.slug}
            href={`/store/${cat.slug}`}
            className={cn(
              "rounded-full border px-4 py-1.5 text-sm",
              activeCategory === cat.slug
                ? "border-primary bg-primary/10 text-primary"
                : "border-border text-muted-foreground hover:text-foreground",
            )}
          >
            {cat.name}
          </Link>
        ))}
      </nav>

      {items.isLoading ? (
        <LoadingState label="Loading items…" />
      ) : items.isError ? (
        <ErrorState message="Could not load the store. Please try again." />
      ) : items.data && items.data.length > 0 ? (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {items.data.map((item) => (
            <StoreItemCard key={item.id} item={item} />
          ))}
        </div>
      ) : (
        <EmptyState title="No items here yet" description="Check back soon or pick another category." />
      )}
    </div>
  );
}
