import { categories, orders, storeItems, tickets } from "@/lib/mock-data";
import type { Order, StoreCategory, StoreItem, Ticket } from "@/lib/types";

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";
const categoryApiValues: Record<string, string> = {
  vehicles: "car",
  businesses: "business",
  "melee-weapons": "melee",
  subscriptions: "subscription",
};

async function getJson<T>(path: string, fallback: T, token?: string | null): Promise<T> {
  const controller = new AbortController();
  const timeout = window.setTimeout(() => controller.abort(), 800);
  try {
    const response = await fetch(`${API_URL}${path}`, {
      headers: token ? { Authorization: `Bearer ${token}` } : undefined,
      credentials: "include",
      cache: "no-store",
      signal: controller.signal,
    });
    if (!response.ok) {
      throw new Error(`API returned ${response.status}`);
    }
    return (await response.json()) as T;
  } catch {
    return fallback;
  } finally {
    window.clearTimeout(timeout);
  }
}

export const api = {
  categories: () => getJson<StoreCategory[]>("/api/store/categories", categories),
  storeItems: (category?: string) =>
    getJson<StoreItem[]>(
      category ? `/api/store/items?category=${encodeURIComponent(categoryApiValues[category] ?? category)}` : "/api/store/items",
      category ? storeItems.filter((item) => item.categorySlug === category || item.category === category) : storeItems,
    ),
  storeItem: (id: string) =>
    getJson<StoreItem | undefined>(
      `/api/store/items/${id}`,
      storeItems.find((item) => item.id === id),
    ),
  orders: (token?: string | null) => getJson<Order[]>("/api/orders", orders, token),
  tickets: (token?: string | null) => getJson<Ticket[]>("/api/tickets", tickets, token),
  staffTickets: (token?: string | null) => getJson<Ticket[]>("/api/staff/tickets", tickets, token),
};
