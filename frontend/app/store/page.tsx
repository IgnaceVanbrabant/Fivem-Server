import { StoreBrowser } from "@/components/store-browser";

export default function StorePage() {
  return (
    <div className="mx-auto max-w-7xl px-6 py-12">
      <p className="text-sm font-bold uppercase tracking-[0.35em] text-sky-300">Tebex-style storefront</p>
      <h1 className="mt-4 text-4xl font-black text-white">Store</h1>
      <p className="mt-4 max-w-3xl text-slate-300">
        Demo checkout persists mock orders to PostgreSQL. Subscriptions are framed as cosmetic/QoL perks only.
      </p>
      <div className="mt-8">
        <StoreBrowser />
      </div>
    </div>
  );
}
