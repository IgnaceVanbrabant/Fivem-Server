"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import { apiFetch } from "@/lib/api";
import type { StoreCategory, StoreItem } from "@/lib/types";
import { ItemCard } from "@/components/store/item-card";
import { Alert } from "@/components/ui/alert";
import { Skeleton } from "@/components/ui/skeleton";

export default function StoreCategoryPage() {
  const { category } = useParams<{ category: string }>();

  const categories = useQuery({
    queryKey: ["store", "categories"],
    queryFn: () => apiFetch<StoreCategory[]>("/api/store/categories"),
  });
  const items = useQuery({
    queryKey: ["store", "category", category],
    queryFn: () => apiFetch<StoreItem[]>(`/api/store/categories/${category}/items`),
    enabled: !!category,
  });

  const current = categories.data?.find((c) => c.slug === category);

  return (
    <div className="mx-auto max-w-6xl px-4 py-12">
      <nav aria-label="Breadcrumb" className="text-sm text-muted-foreground">
        <Link href="/store" className="hover:text-primary">
          Store
        </Link>{" "}
        / <span className="text-foreground">{current?.name ?? category}</span>
      </nav>

      <h1 className="mt-2 text-4xl font-black tracking-tight">{current?.name ?? "Category"}</h1>
      {current?.description && (
        <p className="mt-2 max-w-2xl leading-relaxed text-muted-foreground">
          {current.description}
        </p>
      )}

      {items.isError && (
        <Alert variant="destructive" className="mt-8">
          This category could not be loaded — it may not exist.
        </Alert>
      )}

      <div className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
        {items.isPending &&
          Array.from({ length: 3 }).map((_, i) => <Skeleton key={i} className="h-72 w-full" />)}
        {items.data?.map((item) => (
          <ItemCard key={item.id} item={item} />
        ))}
      </div>

      {items.data?.length === 0 && (
        <p className="mt-12 text-center text-muted-foreground">No items in this category yet.</p>
      )}
    </div>
  );
}
