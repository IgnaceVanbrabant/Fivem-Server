import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { StoreItemCard } from "@/components/store-item-card";
import type { StoreItem } from "@/lib/types";

const item: StoreItem = {
  id: 1,
  slug: "coastline-gt",
  kind: "car",
  categorySlug: "vehicles",
  name: "Coastline GT",
  description: "A track-focused coupe.",
  priceCents: 2499,
  currency: "USD",
  imageUrl: "https://images.unsplash.com/photo-1503376780353-7e6692767b70",
  subscriptionPeriodDays: null,
};

describe("StoreItemCard", () => {
  it("renders the item name, formatted price, and kind", () => {
    render(<StoreItemCard item={item} />);
    expect(screen.getByText("Coastline GT")).toBeInTheDocument();
    expect(screen.getByText("$24.99")).toBeInTheDocument();
    expect(screen.getByText("Vehicle")).toBeInTheDocument();
  });

  it("links to the item detail page", () => {
    render(<StoreItemCard item={item} />);
    expect(screen.getByRole("link", { name: /details/i })).toHaveAttribute("href", "/store/item/1");
  });

  it("calls onAddToCart when provided", async () => {
    const onAdd = jest.fn();
    render(<StoreItemCard item={item} onAddToCart={onAdd} />);
    await userEvent.click(screen.getByRole("button", { name: /add to cart/i }));
    expect(onAdd).toHaveBeenCalledWith(item);
  });

  it("provides descriptive alt text on the image (accessibility)", () => {
    render(<StoreItemCard item={item} />);
    expect(screen.getByAltText("Coastline GT — Vehicle")).toBeInTheDocument();
  });
});
