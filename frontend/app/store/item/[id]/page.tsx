import { notFound } from "next/navigation";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { storeItems } from "@/lib/mock-data";

export default async function StoreItemPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const item = storeItems.find((candidate) => candidate.id === id);
  if (!item) {
    notFound();
  }

  return (
    <div className="mx-auto grid max-w-6xl gap-8 px-6 py-12 lg:grid-cols-2">
      <img src={item.imageUrl} alt={`${item.name} preview`} className="h-full min-h-96 rounded-3xl object-cover" />
      <Card>
        <p className="text-sm font-bold uppercase tracking-[0.35em] text-sky-300">{item.category}</p>
        <h1 className="mt-4 text-4xl font-black">{item.name}</h1>
        <p className="mt-4 text-lg leading-8 text-slate-300">{item.description}</p>
        <p className="mt-6 text-3xl font-black">${item.price.toFixed(2)}</p>
        <div className="mt-8 rounded-2xl border border-amber-400/30 bg-amber-400/10 p-4 text-sm text-amber-100">
          Demo checkout only. A production Tebex flow would wait for `/api/webhooks/tebex` signature verification before fulfillment.
        </div>
        <div className="mt-8 flex gap-3">
          <Button href="/login">Mock checkout</Button>
          <Button href="/store" variant="secondary">
            Back to store
          </Button>
        </div>
      </Card>
    </div>
  );
}
