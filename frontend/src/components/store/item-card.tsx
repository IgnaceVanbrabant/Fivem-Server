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
    <Card className="card-hover group overflow-hidden">
      <Link href={`/store/item/${item.id}`} className="block focus-visible:outline-primary">
        <div className="relative aspect-[16/9] overflow-hidden bg-muted">
          {item.imageUrl ? (
            <Image
              src={item.imageUrl}
              alt={`${item.name} — ${typeLabels[item.itemType]}`}
              fill
              sizes="(max-width: 768px) 100vw, 33vw"
              className="object-cover transition-transform duration-500 group-hover:scale-105"
            />
          ) : (
            <div className="flex h-full items-center justify-center text-muted-foreground">
              No image
            </div>
          )}
          <div
            aria-hidden
            className="absolute inset-0 bg-gradient-to-t from-black/50 via-transparent to-transparent"
          />
          <Badge
            variant="secondary"
            className="absolute left-3 top-3 border border-white/10 bg-black/60 backdrop-blur-sm"
          >
            {typeLabels[item.itemType]}
          </Badge>
        </div>
        <CardContent className="space-y-2 p-4">
          <h3 className="font-semibold transition-colors group-hover:text-primary">{item.name}</h3>
          {item.description && (
            <p className="line-clamp-2 text-sm leading-relaxed text-muted-foreground">
              {item.description}
            </p>
          )}
        </CardContent>
        <CardFooter className="flex items-center justify-between p-4 pt-0">
          <span className="text-lg font-bold text-primary" data-testid="item-price">
            {formatPrice(item.priceCents)}
            {item.billingPeriodDays ? (
              <span className="text-sm font-normal text-muted-foreground">
                {" "}
                / {item.billingPeriodDays} days
              </span>
            ) : null}
          </span>
          <span className="text-sm font-medium text-accent transition-transform duration-200 group-hover:translate-x-0.5">
            View →
          </span>
        </CardFooter>
      </Link>
    </Card>
  );
}
