export type StoreCategory = {
  id: string;
  slug: string;
  displayName: string;
  description: string;
};

export type StoreItem = {
  id: string;
  categorySlug: string;
  category: "car" | "business" | "melee" | "subscription";
  name: string;
  description: string;
  imageUrl: string;
  price: number;
};

export type Order = {
  id: string;
  status: string;
  totalAmount: number;
  items: { itemId: string; name: string; quantity: number; unitPrice: number }[];
};

export type TicketMessage = {
  id: string;
  senderId: string;
  senderDisplayName: string;
  staffMessage: boolean;
  body: string;
  createdAt?: string;
};

export type Ticket = {
  id: string;
  userId: string;
  userDisplayName: string;
  subject: string;
  status: "open" | "pending" | "closed";
  messages: TicketMessage[];
};

export type UserSelf = {
  id: string;
  email: string;
  displayName: string;
  discordId?: string;
  fivemId?: string;
  roles: string[];
};
