import Link from "next/link";
import Image from "next/image";
import { Badge } from "@/components/ui/badge";
import { Button, buttonVariants } from "@/components/ui/button";
import { Card, CardContent, CardFooter } from "@/components/ui/card";
import { cn } from "@/lib/utils";
import { formatPrice } from "@/lib/utils";
import type { StoreItem } from "@/lib/types";

const kindLabel: Record<StoreItem["kind"], string> = {
  car: "Vehicle",
  business: "Business",
  melee: "Melee",
  subscription: "Subscription",
};

export function StoreItemCard({
  item,
  onAddToCart,
}: {
  item: StoreItem;
  onAddToCart?: (item: StoreItem) => void;
}) {
  return (
    <Card className="flex flex-col overflow-hidden">
      <div className="relative aspect-video bg-muted">
        {item.imageUrl ? (
          <Image
            src={item.imageUrl}
            alt={`${item.name} — ${kindLabel[item.kind]}`}
            fill
            sizes="(max-width: 768px) 100vw, 33vw"
            className="object-cover"
          />
        ) : (
          <div className="flex h-full items-center justify-center text-muted-foreground" aria-hidden>
            No image
          </div>
        )}
      </div>
      <CardContent className="flex-1 space-y-2 p-4">
        <div className="flex items-center justify-between gap-2">
          <h3 className="font-semibold">{item.name}</h3>
          <Badge tone="neutral">{kindLabel[item.kind]}</Badge>
        </div>
        {item.description && (
          <p className="line-clamp-2 text-sm text-muted-foreground">{item.description}</p>
        )}
        <p className="text-lg font-bold text-primary">
          {formatPrice(item.priceCents, item.currency)}
          {item.kind === "subscription" && item.subscriptionPeriodDays && (
            <span className="ml-1 text-xs font-normal text-muted-foreground">
              / {item.subscriptionPeriodDays} days
            </span>
          )}
        </p>
      </CardContent>
      <CardFooter className="gap-2 p-4 pt-0">
        <Link
          href={`/store/item/${item.id}`}
          className={cn(buttonVariants({ variant: "outline", size: "sm" }), "flex-1")}
        >
          Details
        </Link>
        {onAddToCart && (
          <Button size="sm" className="flex-1" onClick={() => onAddToCart(item)}>
            Add to cart
          </Button>
        )}
      </CardFooter>
    </Card>
  );
}
