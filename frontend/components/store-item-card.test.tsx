import { render, screen } from "@testing-library/react";
import { StoreItemCard } from "@/components/store-item-card";
import { storeItems } from "@/lib/mock-data";

it("renders store item details and detail link", () => {
  render(<StoreItemCard item={storeItems[0]} />);

  expect(screen.getByRole("heading", { name: /sentinel classic import/i })).toBeInTheDocument();
  expect(screen.getByText("$24.99")).toBeInTheDocument();
  expect(screen.getByRole("link", { name: /view/i })).toHaveAttribute("href", "/store/item/sentinel-classic");
});
