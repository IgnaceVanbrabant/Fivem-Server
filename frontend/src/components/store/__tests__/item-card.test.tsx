import { render, screen } from "@testing-library/react";
import { ItemCard } from "../item-card";
import type { StoreItem } from "@/lib/types";

const baseItem: StoreItem = {
  id: 1,
  slug: "sultan-classic",
  name: "Sultan Classic",
  description: "A tuner icon.",
  itemType: "CAR",
  priceCents: 2499,
  imageUrl: "https://images.unsplash.com/photo-123?w=1200",
  billingPeriodDays: null,
  categorySlug: "vehicles",
  categoryName: "Vehicles",
};

describe("ItemCard", () => {
  it("renders name, description, formatted price and type badge", () => {
    render(<ItemCard item={baseItem} />);

    expect(screen.getByRole("heading", { name: "Sultan Classic" })).toBeInTheDocument();
    expect(screen.getByText("A tuner icon.")).toBeInTheDocument();
    expect(screen.getByTestId("item-price")).toHaveTextContent("$24.99");
    expect(screen.getByText("Vehicle")).toBeInTheDocument();
  });

  it("links to the item detail page", () => {
    render(<ItemCard item={baseItem} />);
    expect(screen.getByRole("link")).toHaveAttribute("href", "/store/item/1");
  });

  it("shows the billing period for subscriptions", () => {
    render(
      <ItemCard
        item={{ ...baseItem, itemType: "SUBSCRIPTION", billingPeriodDays: 30, priceCents: 999 }}
      />,
    );
    expect(screen.getByTestId("item-price")).toHaveTextContent("$9.99");
    expect(screen.getByTestId("item-price")).toHaveTextContent("/ 30 days");
  });

  it("has meaningful alt text on the image (accessibility)", () => {
    render(<ItemCard item={baseItem} />);
    expect(screen.getByAltText(/Sultan Classic/)).toBeInTheDocument();
  });

  it("renders a fallback when there is no image", () => {
    render(<ItemCard item={{ ...baseItem, imageUrl: null }} />);
    expect(screen.getByText("No image")).toBeInTheDocument();
  });
});
