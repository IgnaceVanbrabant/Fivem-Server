"use client";

import Link from "next/link";
import { usePathname, useRouter, useSearchParams } from "next/navigation";
import { useRef, useState, type ReactNode } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  Building2,
  Car,
  Crown,
  LayoutGrid,
  PanelLeft,
  Search,
  ShoppingCart,
  Swords,
  X,
  type LucideIcon,
} from "lucide-react";
import { apiFetch } from "@/lib/api";
import { useCart } from "@/lib/cart-context";
import type { StoreCategory, StoreItem } from "@/lib/types";
import { cn } from "@/lib/utils";
import { Skeleton } from "@/components/ui/skeleton";
import { CartSheet } from "@/components/store/cart-sheet";

export const categoryIcons: Record<string, LucideIcon> = {
  vehicles: Car,
  businesses: Building2,
  "melee-weapons": Swords,
  subscriptions: Crown,
};

export function useStoreCategories() {
  return useQuery({
    queryKey: ["store", "categories"],
    queryFn: () => apiFetch<StoreCategory[]>("/api/store/categories"),
  });
}

export function useStoreItems() {
  return useQuery({
    queryKey: ["store", "items"],
    queryFn: () => apiFetch<StoreItem[]>("/api/store/items"),
  });
}

function CategoryNav({ onNavigate }: { onNavigate?: () => void }) {
  const pathname = usePathname();
  const categories = useStoreCategories();
  const items = useStoreItems();

  const countBySlug = new Map<string, number>();
  for (const item of items.data ?? []) {
    countBySlug.set(item.categorySlug, (countBySlug.get(item.categorySlug) ?? 0) + 1);
  }

  const linkClass = (active: boolean) =>
    cn(
      "group flex items-center gap-3 rounded-md px-3 py-2.5 text-sm font-medium transition-colors duration-150",
      active
        ? "bg-primary/10 text-primary shadow-[inset_2px_0_0_var(--primary)]"
        : "text-muted-foreground hover:bg-secondary/50 hover:text-foreground",
    );

  return (
    <nav aria-label="Store categories" className="flex flex-col gap-1">
      <Link
        href="/store"
        onClick={onNavigate}
        className={linkClass(pathname === "/store")}
        aria-current={pathname === "/store" ? "page" : undefined}
      >
        <LayoutGrid aria-hidden className="h-4 w-4 shrink-0" />
        All categories
      </Link>

      {categories.isPending &&
        Array.from({ length: 4 }).map((_, i) => <Skeleton key={i} className="h-10 w-full" />)}

      {categories.data?.map((c) => {
        const Icon = categoryIcons[c.slug] ?? LayoutGrid;
        const active = pathname === `/store/${c.slug}`;
        const count = countBySlug.get(c.slug);
        return (
          <Link
            key={c.slug}
            href={`/store/${c.slug}`}
            onClick={onNavigate}
            className={linkClass(active)}
            aria-current={active ? "page" : undefined}
          >
            <Icon aria-hidden className="h-4 w-4 shrink-0" />
            <span className="flex-1 truncate">{c.name}</span>
            {count !== undefined && (
              <span
                className={cn(
                  "tnum rounded-full px-2 py-0.5 text-xs",
                  active ? "bg-primary/15 text-primary" : "bg-secondary text-muted-foreground",
                )}
              >
                {count}
              </span>
            )}
          </Link>
        );
      })}
    </nav>
  );
}

function SearchBox() {
  const router = useRouter();
  const pathname = usePathname();
  const searchParams = useSearchParams();
  const urlQuery = pathname === "/store" ? (searchParams.get("q") ?? "") : "";
  const [value, setValue] = useState(urlQuery);
  const [prevUrlQuery, setPrevUrlQuery] = useState(urlQuery);
  const debounceRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  // Keep the input in sync when the URL changes via back/forward navigation
  // (derived-state-during-render pattern, avoids an extra effect pass).
  if (urlQuery !== prevUrlQuery) {
    setPrevUrlQuery(urlQuery);
    setValue(urlQuery);
  }

  function onChange(next: string) {
    setValue(next);
    if (debounceRef.current) clearTimeout(debounceRef.current);
    debounceRef.current = setTimeout(() => {
      const target = next.trim() ? `/store?q=${encodeURIComponent(next.trim())}` : "/store";
      // Searching always happens across ALL categories, so it lives on /store.
      if (pathname === "/store") {
        router.replace(target, { scroll: false });
      } else if (next.trim()) {
        router.push(target);
      }
    }, 250);
  }

  return (
    <div className="relative w-full max-w-md">
      <Search
        aria-hidden
        className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground"
      />
      <input
        type="search"
        role="searchbox"
        aria-label="Search all items"
        placeholder="Search across all categories…"
        value={value}
        onChange={(e) => onChange(e.target.value)}
        className={cn(
          "h-10 w-full rounded-md border border-input bg-night-900/60 pl-9 pr-3 text-sm transition-colors duration-150",
          "placeholder:text-muted-foreground/70 hover:border-night-400",
          "focus-visible:border-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring/40",
        )}
      />
    </div>
  );
}

function CartButton() {
  const { count, open } = useCart();
  return (
    <button
      type="button"
      onClick={open}
      data-testid="cart-button"
      aria-label={`Open cart, ${count} item${count === 1 ? "" : "s"}`}
      className="relative inline-flex h-10 w-10 items-center justify-center rounded-md border border-border bg-card transition-colors duration-150 hover:border-primary/50 hover:text-primary"
    >
      <ShoppingCart aria-hidden className="h-4.5 w-4.5" />
      {count > 0 && (
        <span
          aria-hidden
          className="tnum absolute -right-1.5 -top-1.5 flex h-5 min-w-5 items-center justify-center rounded-full bg-gradient-to-b from-brand-400 to-brand-500 px-1 text-xs font-bold text-primary-foreground"
        >
          {count > 9 ? "9+" : count}
        </span>
      )}
    </button>
  );
}

/**
 * Shared layout for every store view: persistent category side nav on
 * desktop, hamburger-triggered panel on mobile, search + cart in the top
 * bar. Pages render their content (tiles / item grid / item detail) into
 * the main area.
 */
export function StoreShell({ children }: { children: ReactNode }) {
  const [mobileNavOpen, setMobileNavOpen] = useState(false);

  return (
    <div className="mx-auto max-w-6xl px-4 py-8">
      {/* Top bar: search + cart, visible in every store state */}
      <div className="flex items-center gap-3">
        <button
          type="button"
          className="inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-md border border-border bg-card lg:hidden"
          aria-expanded={mobileNavOpen}
          aria-label="Toggle category navigation"
          onClick={() => setMobileNavOpen((v) => !v)}
        >
          {mobileNavOpen ? (
            <X aria-hidden className="h-4.5 w-4.5" />
          ) : (
            <PanelLeft aria-hidden className="h-4.5 w-4.5" />
          )}
        </button>
        <SearchBox />
        <div className="ml-auto">
          <CartButton />
        </div>
      </div>

      {/* Mobile: category panel drops in under the top bar */}
      {mobileNavOpen && (
        <div className="mt-4 rounded-lg border border-border bg-card p-3 lg:hidden">
          <CategoryNav onNavigate={() => setMobileNavOpen(false)} />
        </div>
      )}

      <div className="mt-6 flex gap-8">
        {/* Desktop: persistent, sticky side nav */}
        <aside className="hidden w-56 shrink-0 lg:block">
          <div className="sticky top-24">
            <h2 className="eyebrow mb-3 px-3">Categories</h2>
            <CategoryNav />
          </div>
        </aside>

        <div className="min-w-0 flex-1">{children}</div>
      </div>

      <CartSheet />
    </div>
  );
}
