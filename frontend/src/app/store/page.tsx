"use client";

import Image from "next/image";
import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { Suspense } from "react";
import { LayoutGrid, SearchX, type LucideIcon } from "lucide-react";
import type { StoreCategory } from "@/lib/types";
import { ItemCard } from "@/components/store/item-card";
import {
  categoryIcons,
  StoreShell,
  useStoreCategories,
  useStoreItems,
} from "@/components/store/store-shell";
import { Alert } from "@/components/ui/alert";
import { Skeleton } from "@/components/ui/skeleton";

/* Representative imagery per category (royalty-free stock, no people). */
const categoryImages: Record<string, string> = {
  vehicles: "https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?w=1200&q=80",
  businesses: "https://images.unsplash.com/photo-1554118811-1e0d58224f24?w=1200&q=80",
  "melee-weapons": "https://images.unsplash.com/photo-1514316454349-750a7fd3da3a?w=1200&q=80",
  subscriptions: "https://images.unsplash.com/photo-1477959858617-67f85cf4f1df?w=1200&q=80",
};

function CategoryTile({ category, count }: { category: StoreCategory; count?: number }) {
  const Icon: LucideIcon = categoryIcons[category.slug] ?? LayoutGrid;
  const image = categoryImages[category.slug];

  return (
    <Link
      href={`/store/${category.slug}`}
      className="card-hover group block overflow-hidden rounded-lg border border-border bg-gradient-to-b from-card to-night-900 shadow-[var(--shadow-e1)] focus-visible:outline-primary"
    >
      <div className="relative aspect-[16/8] overflow-hidden bg-muted">
        {image ? (
          <Image
            src={image}
            alt=""
            aria-hidden
            fill
            sizes="(max-width: 768px) 100vw, 50vw"
            className="object-cover transition-transform duration-500 group-hover:scale-105"
          />
        ) : null}
        <div
          aria-hidden
          className="absolute inset-0 bg-gradient-to-t from-night-950/90 via-night-950/30 to-transparent"
        />
        <span className="absolute bottom-3 left-4 flex h-10 w-10 items-center justify-center rounded-lg border border-primary/25 bg-night-950/70 backdrop-blur-sm">
          <Icon aria-hidden className="h-5 w-5 text-primary" />
        </span>
        {count !== undefined && (
          <span className="tnum absolute right-3 top-3 rounded-full border border-white/10 bg-night-950/70 px-2.5 py-0.5 text-xs font-semibold backdrop-blur-sm">
            {count} item{count === 1 ? "" : "s"}
          </span>
        )}
      </div>
      <div className="p-5">
        <h2 className="type-h3 transition-colors group-hover:text-primary">{category.name}</h2>
        {category.description && (
          <p className="type-small mt-1.5 line-clamp-2 text-muted-foreground">
            {category.description}
          </p>
        )}
        <span className="mt-3 inline-block text-sm font-medium text-accent transition-transform duration-200 group-hover:translate-x-0.5">
          Browse {category.name.toLowerCase()} →
        </span>
      </div>
    </Link>
  );
}

function SearchResults({ query }: { query: string }) {
  const items = useStoreItems();
  const q = query.toLowerCase();
  const matches = (items.data ?? []).filter(
    (i) => i.name.toLowerCase().includes(q) || (i.description ?? "").toLowerCase().includes(q),
  );

  if (items.isPending) {
    return (
      <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
        {Array.from({ length: 6 }).map((_, i) => (
          <Skeleton key={i} className="h-72 w-full rounded-lg" />
        ))}
      </div>
    );
  }
  if (items.isError) {
    return <Alert variant="destructive">Search is unavailable right now — try again shortly.</Alert>;
  }
  if (matches.length === 0) {
    return (
      <div className="flex flex-col items-center gap-3 rounded-lg border border-dashed border-border py-16 text-center">
        <span className="flex h-14 w-14 items-center justify-center rounded-full border border-border bg-card">
          <SearchX aria-hidden className="h-6 w-6 text-muted-foreground" />
        </span>
        <p className="font-medium">Nothing matches “{query}”</p>
        <p className="type-small max-w-xs text-muted-foreground">
          Try a different name, or browse by category instead.
        </p>
        <Link href="/store" className="text-sm text-primary hover:underline">
          Clear search
        </Link>
      </div>
    );
  }
  return (
    <>
      <p className="type-small mb-5 text-muted-foreground" aria-live="polite">
        <span className="tnum font-semibold text-foreground">{matches.length}</span> result
        {matches.length === 1 ? "" : "s"} for “{query}” across all categories
      </p>
      <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
        {matches.map((item) => (
          <ItemCard key={item.id} item={item} />
        ))}
      </div>
    </>
  );
}

function StoreLanding() {
  const searchParams = useSearchParams();
  const query = (searchParams.get("q") ?? "").trim();
  const categories = useStoreCategories();
  const items = useStoreItems();

  const countBySlug = new Map<string, number>();
  for (const item of items.data ?? []) {
    countBySlug.set(item.categorySlug, (countBySlug.get(item.categorySlug) ?? 0) + 1);
  }

  return (
    <>
      <header className="mb-8">
        <p className="eyebrow">Horizon store</p>
        <h1 className="type-h1 mt-2">Store</h1>
        <p className="mt-3 max-w-2xl leading-relaxed text-muted-foreground">
          Support the server and personalise your story — pick a category to browse.
          Subscriptions grant queue priority and cosmetics only; gameplay stays fair.{" "}
          <span className="text-foreground/80">Demo store: checkout is simulated.</span>
        </p>
      </header>

      {query ? (
        <SearchResults query={query} />
      ) : (
        <>
          {categories.isError && (
            <Alert variant="destructive">
              Could not load the store right now. Please try again shortly.
            </Alert>
          )}
          <div className="grid gap-5 sm:grid-cols-2">
            {categories.isPending &&
              Array.from({ length: 4 }).map((_, i) => (
                <Skeleton key={i} className="h-64 w-full rounded-lg" />
              ))}
            {categories.data?.map((c) => (
              <CategoryTile key={c.slug} category={c} count={countBySlug.get(c.slug) ?? 0} />
            ))}
          </div>
          {categories.data?.length === 0 && (
            <div className="rounded-lg border border-dashed border-border py-16 text-center text-muted-foreground">
              The store is being restocked — check back soon.
            </div>
          )}
        </>
      )}
    </>
  );
}

export default function StorePage() {
  return (
    <Suspense fallback={null}>
      <StoreShell>
        <StoreLanding />
      </StoreShell>
    </Suspense>
  );
}
