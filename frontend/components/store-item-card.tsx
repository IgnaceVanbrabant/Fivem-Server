import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import type { StoreItem } from "@/lib/types";

export function StoreItemCard({ item }: { item: StoreItem }) {
  return (
    <Card className="flex h-full flex-col overflow-hidden p-0">
      <img src={item.imageUrl} alt={`${item.name} preview`} className="h-48 w-full object-cover" />
      <div className="flex flex-1 flex-col gap-4 p-5">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.3em] text-sky-300">{item.category}</p>
          <h3 className="mt-2 text-xl font-bold text-white">{item.name}</h3>
          <p className="mt-2 text-sm leading-6 text-slate-300">{item.description}</p>
        </div>
        <div className="mt-auto flex items-center justify-between">
          <span className="text-lg font-black text-white">${item.price.toFixed(2)}</span>
          <Button href={`/store/item/${item.id}`} variant="secondary">
            View
          </Button>
        </div>
      </div>
    </Card>
  );
}
