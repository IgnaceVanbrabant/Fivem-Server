import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { TicketThread } from "@/components/ticket-thread";
import { tickets } from "@/lib/mock-data";

it("adds a local reply to the ticket thread", async () => {
  render(<TicketThread ticket={tickets[0]} />);

  await userEvent.type(screen.getByLabelText(/reply/i), "Thanks for the update.");
  await userEvent.click(screen.getByRole("button", { name: /send message/i }));

  expect(screen.getByText("Thanks for the update.")).toBeInTheDocument();
});
