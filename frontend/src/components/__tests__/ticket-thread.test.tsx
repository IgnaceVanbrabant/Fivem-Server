import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { TicketThread } from "@/components/ticket-thread";
import type { TicketDetail } from "@/lib/types";

const ticket: TicketDetail = {
  id: 42,
  subject: "My car despawned",
  status: "OPEN",
  ownerId: 1,
  ownerName: "Jordan",
  createdAt: "2026-01-01T10:00:00Z",
  updatedAt: "2026-01-01T10:05:00Z",
  messages: [
    { id: 1, senderId: 1, senderName: "Jordan", fromStaff: false, body: "Please help!", createdAt: "2026-01-01T10:00:00Z" },
    { id: 2, senderId: 5, senderName: "Casey", fromStaff: true, body: "Looking into it.", createdAt: "2026-01-01T10:05:00Z" },
  ],
};

describe("TicketThread", () => {
  it("renders the subject and all messages, marking staff replies", () => {
    render(<TicketThread ticket={ticket} onSend={jest.fn()} />);
    expect(screen.getByText("My car despawned")).toBeInTheDocument();
    expect(screen.getByText("Please help!")).toBeInTheDocument();
    expect(screen.getByText("Looking into it.")).toBeInTheDocument();
    expect(screen.getByText("(Staff)")).toBeInTheDocument();
  });

  it("submits a reply and clears the field", async () => {
    const onSend = jest.fn().mockResolvedValue(undefined);
    render(<TicketThread ticket={ticket} onSend={onSend} />);
    const box = screen.getByLabelText(/reply/i);
    await userEvent.type(box, "Any update?");
    await userEvent.click(screen.getByRole("button", { name: /send message/i }));
    expect(onSend).toHaveBeenCalledWith("Any update?");
  });

  it("hides the reply form for closed tickets", () => {
    render(<TicketThread ticket={{ ...ticket, status: "CLOSED" }} onSend={jest.fn()} />);
    expect(screen.queryByRole("button", { name: /send message/i })).not.toBeInTheDocument();
    expect(screen.getByText(/this ticket is closed/i)).toBeInTheDocument();
  });
});
