"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { Suspense, useMemo, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { ArrowUpDown, PackageOpen } from "lucide-react";
import { apiFetch } from "@/lib/api";
import type { StoreItem } from "@/lib/types";
import { ItemCard } from "@/components/store/item-card";
import { StoreShell, useStoreCategories } from "@/components/store/store-shell";
import { Alert } from "@/components/ui/alert";
import { Skeleton } from "@/components/ui/skeleton";

type SortKey = "featured" | "price-asc" | "price-desc" | "name-asc";

const sortLabels: Record<SortKey, string> = {
  featured: "Featured",
  "price-asc": "Price: low to high",
  "price-desc": "Price: high to low",
  "name-asc": "Name: A to Z",
};

function sortItems(items: StoreItem[], sort: SortKey): StoreItem[] {
  const copy = [...items];
  switch (sort) {
    case "price-asc":
      return copy.sort((a, b) => a.priceCents - b.priceCents);
    case "price-desc":
      return copy.sort((a, b) => b.priceCents - a.priceCents);
    case "name-asc":
      return copy.sort((a, b) => a.name.localeCompare(b.name));
    default:
      return copy; // "featured" = catalog order from the API
  }
}

function CategoryView() {
  const { category } = useParams<{ category: string }>();
  const [sort, setSort] = useState<SortKey>("featured");

  const categories = useStoreCategories();
  const items = useQuery({
    queryKey: ["store", "category", category],
    queryFn: () => apiFetch<StoreItem[]>(`/api/store/categories/${category}/items`),
    enabled: !!category,
  });

  const current = categories.data?.find((c) => c.slug === category);
  const sorted = useMemo(() => sortItems(items.data ?? [], sort), [items.data, sort]);
  const showSort = (items.data?.length ?? 0) > 3;

  return (
    <>
      <nav aria-label="Breadcrumb" className="type-small text-muted-foreground">
        <Link href="/store" className="hover:text-primary">
          Store
        </Link>{" "}
        / <span className="text-foreground">{current?.name ?? category}</span>
      </nav>

      <div className="mt-2 flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="type-h1">{current?.name ?? "Category"}</h1>
          {current?.description && (
            <p className="mt-2 max-w-2xl leading-relaxed text-muted-foreground">
              {current.description}
            </p>
          )}
        </div>

        {showSort && (
          <label className="flex items-center gap-2 text-sm text-muted-foreground">
            <ArrowUpDown aria-hidden className="h-4 w-4" />
            <span className="sr-only sm:not-sr-only">Sort</span>
            <select
              value={sort}
              onChange={(e) => setSort(e.target.value as SortKey)}
              className="h-9 rounded-md border border-input bg-night-900/60 px-2.5 text-sm text-foreground transition-colors hover:border-night-400 focus-visible:border-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring/40"
            >
              {(Object.keys(sortLabels) as SortKey[]).map((key) => (
                <option key={key} value={key}>
                  {sortLabels[key]}
                </option>
              ))}
            </select>
          </label>
        )}
      </div>

      {items.isError && (
        <Alert variant="destructive" className="mt-8">
          This category could not be loaded — it may not exist.{" "}
          <Link href="/store" className="underline">
            Back to all categories
          </Link>
        </Alert>
      )}

      <div className="mt-8 grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
        {items.isPending &&
          Array.from({ length: 3 }).map((_, i) => (
            <Skeleton key={i} className="h-72 w-full rounded-lg" />
          ))}
        {sorted.map((item) => (
          <ItemCard key={item.id} item={item} />
        ))}
      </div>

      {items.data?.length === 0 && (
        <div className="mt-8 flex flex-col items-center gap-3 rounded-lg border border-dashed border-border py-16 text-center">
          <span className="flex h-14 w-14 items-center justify-center rounded-full border border-border bg-card">
            <PackageOpen aria-hidden className="h-6 w-6 text-muted-foreground" />
          </span>
          <p className="font-medium">Nothing in this category yet</p>
          <p className="type-small max-w-xs text-muted-foreground">
            New stock lands regularly — check another category in the meantime.
          </p>
          <Link href="/store" className="text-sm text-primary hover:underline">
            Back to all categories
          </Link>
        </div>
      )}
    </>
  );
}

export default function StoreCategoryPage() {
  return (
    <Suspense fallback={null}>
      <StoreShell>
        <CategoryView />
      </StoreShell>
    </Suspense>
  );
}
