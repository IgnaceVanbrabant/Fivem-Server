import type { Metadata } from "next";
import { StoreBrowser } from "@/components/store-browser";

export const metadata: Metadata = { title: "Store" };

export default function StorePage() {
  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-bold">Store</h1>
        <p className="text-muted-foreground">
          Cosmetic and quality-of-life items. Nothing here is pay-to-win.
        </p>
      </header>
      <StoreBrowser />
    </div>
  );
}
