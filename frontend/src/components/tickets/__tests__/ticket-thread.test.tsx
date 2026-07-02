import { render, screen, within } from "@testing-library/react";
import { TicketThread, TicketStatusBadge } from "../ticket-thread";
import type { TicketDetail } from "@/lib/types";

const ticket: TicketDetail = {
  id: 7,
  subject: "My car vanished",
  status: "PENDING",
  owner: { id: 1, username: "alice" },
  createdAt: "2026-07-01T10:00:00Z",
  updatedAt: "2026-07-01T12:00:00Z",
  messages: [
    {
      id: 1,
      sender: { id: 1, username: "alice" },
      fromStaff: false,
      body: "Garage slot 3 is empty.",
      createdAt: "2026-07-01T10:00:00Z",
    },
    {
      id: 2,
      sender: { id: 2, username: "mod_marrow" },
      fromStaff: true,
      body: "We restored it — check again.",
      createdAt: "2026-07-01T11:00:00Z",
    },
  ],
};

describe("TicketThread", () => {
  it("renders every message with its sender", () => {
    render(<TicketThread ticket={ticket} />);

    const messages = screen.getAllByTestId("ticket-message");
    expect(messages).toHaveLength(2);
    expect(within(messages[0]).getByText("alice")).toBeInTheDocument();
    expect(within(messages[0]).getByText("Garage slot 3 is empty.")).toBeInTheDocument();
    expect(within(messages[1]).getByText("mod_marrow")).toBeInTheDocument();
  });

  it("marks staff replies with a Staff badge", () => {
    render(<TicketThread ticket={ticket} />);

    const messages = screen.getAllByTestId("ticket-message");
    expect(within(messages[0]).queryByText("Staff")).not.toBeInTheDocument();
    expect(within(messages[1]).getByText("Staff")).toBeInTheDocument();
  });
});

describe("TicketStatusBadge", () => {
  it.each(["OPEN", "PENDING", "CLOSED"] as const)("renders the %s status", (status) => {
    render(<TicketStatusBadge status={status} />);
    expect(screen.getByText(status)).toBeInTheDocument();
  });
});
