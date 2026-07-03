"use client";

import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import type { StoreItem } from "./types";

/**
 * Client-side cart. Purely a UX convenience: the cart itself never talks to
 * the backend — checkout submits the collected lines to the EXISTING
 * /api/orders/checkout endpoint (which already accepts multiple lines and
 * always re-prices every line server-side from the catalog).
 *
 * Persisted in sessionStorage so a page refresh keeps the basket but a new
 * browser session starts clean.
 */

export interface CartLine {
  itemId: number;
  name: string;
  priceCents: number;
  imageUrl: string | null;
  billingPeriodDays: number | null;
  quantity: number;
}

interface CartContextValue {
  lines: CartLine[];
  count: number;
  totalCents: number;
  isOpen: boolean;
  open: () => void;
  close: () => void;
  add: (item: StoreItem, quantity?: number) => void;
  remove: (itemId: number) => void;
  setQuantity: (itemId: number, quantity: number) => void;
  clear: () => void;
}

const CartContext = createContext<CartContextValue | null>(null);

const STORAGE_KEY = "horizon-cart-v1";

function readStoredLines(): CartLine[] {
  if (typeof window === "undefined") return [];
  try {
    const raw = window.sessionStorage.getItem(STORAGE_KEY);
    if (!raw) return [];
    const parsed: unknown = JSON.parse(raw);
    return Array.isArray(parsed) ? (parsed as CartLine[]) : [];
  } catch {
    return [];
  }
}

export function CartProvider({ children }: { children: ReactNode }) {
  const [lines, setLines] = useState<CartLine[]>([]);
  const [isOpen, setIsOpen] = useState(false);

  // Hydrate after mount (async, so server and client first paint match).
  useEffect(() => {
    const timer = setTimeout(() => setLines(readStoredLines()), 0);
    return () => clearTimeout(timer);
  }, []);

  useEffect(() => {
    try {
      window.sessionStorage.setItem(STORAGE_KEY, JSON.stringify(lines));
    } catch {
      // Storage unavailable (private mode etc.) — cart still works in memory.
    }
  }, [lines]);

  const add = useCallback((item: StoreItem, quantity = 1) => {
    setLines((prev) => {
      const existing = prev.find((l) => l.itemId === item.id);
      if (existing) {
        return prev.map((l) =>
          l.itemId === item.id ? { ...l, quantity: Math.min(l.quantity + quantity, 99) } : l,
        );
      }
      return [
        ...prev,
        {
          itemId: item.id,
          name: item.name,
          priceCents: item.priceCents,
          imageUrl: item.imageUrl,
          billingPeriodDays: item.billingPeriodDays,
          quantity,
        },
      ];
    });
    setIsOpen(true);
  }, []);

  const remove = useCallback((itemId: number) => {
    setLines((prev) => prev.filter((l) => l.itemId !== itemId));
  }, []);

  const setQuantity = useCallback((itemId: number, quantity: number) => {
    if (quantity < 1) {
      setLines((prev) => prev.filter((l) => l.itemId !== itemId));
      return;
    }
    setLines((prev) =>
      prev.map((l) => (l.itemId === itemId ? { ...l, quantity: Math.min(quantity, 99) } : l)),
    );
  }, []);

  const clear = useCallback(() => setLines([]), []);
  const open = useCallback(() => setIsOpen(true), []);
  const close = useCallback(() => setIsOpen(false), []);

  const value = useMemo<CartContextValue>(() => {
    const count = lines.reduce((sum, l) => sum + l.quantity, 0);
    const totalCents = lines.reduce((sum, l) => sum + l.priceCents * l.quantity, 0);
    return { lines, count, totalCents, isOpen, open, close, add, remove, setQuantity, clear };
  }, [lines, isOpen, open, close, add, remove, setQuantity, clear]);

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export function useCart(): CartContextValue {
  const ctx = useContext(CartContext);
  if (!ctx) throw new Error("useCart must be used inside <CartProvider>");
  return ctx;
}
