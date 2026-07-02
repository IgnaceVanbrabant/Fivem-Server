import Image from "next/image";
import Link from "next/link";
import { Badge } from "@/components/ui/badge";
import { Card, CardContent, CardFooter } from "@/components/ui/card";
import type { StoreItem } from "@/lib/types";
import { formatPrice } from "@/lib/utils";

const typeLabels: Record<StoreItem["itemType"], string> = {
  CAR: "Vehicle",
  BUSINESS: "Business",
  MELEE: "Melee",
  SUBSCRIPTION: "Subscription",
};

export function ItemCard({ item }: { item: StoreItem }) {
  return (
    <Card className="overflow-hidden transition-transform hover:-translate-y-0.5">
      <Link href={`/store/item/${item.id}`} className="block focus-visible:outline-primary">
        <div className="relative aspect-[16/9] bg-muted">
          {item.imageUrl ? (
            <Image
              src={item.imageUrl}
              alt={`${item.name} — ${typeLabels[item.itemType]}`}
              fill
              sizes="(max-width: 768px) 100vw, 33vw"
              className="object-cover"
            />
          ) : (
            <div className="flex h-full items-center justify-center text-muted-foreground">
              No image
            </div>
          )}
        </div>
        <CardContent className="space-y-2 p-4">
          <div className="flex items-center justify-between gap-2">
            <h3 className="font-semibold">{item.name}</h3>
            <Badge variant="secondary">{typeLabels[item.itemType]}</Badge>
          </div>
          {item.description && (
            <p className="line-clamp-2 text-sm text-muted-foreground">{item.description}</p>
          )}
        </CardContent>
        <CardFooter className="flex items-center justify-between p-4 pt-0">
          <span className="text-lg font-bold text-primary" data-testid="item-price">
            {formatPrice(item.priceCents)}
            {item.billingPeriodDays ? (
              <span className="text-sm font-normal text-muted-foreground"> / {item.billingPeriodDays} days</span>
            ) : null}
          </span>
          <span className="text-sm text-accent">View →</span>
        </CardFooter>
      </Link>
    </Card>
  );
}
