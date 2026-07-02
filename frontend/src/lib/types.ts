// Shared API types mirroring the backend DTOs.

export type Role = "ROLE_USER" | "ROLE_STAFF" | "ROLE_ADMIN";

export interface UserSelf {
  id: number;
  username: string;
  email: string;
  displayName: string | null;
  discordId: string | null;
  fivemId: string | null;
  roles: Role[];
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: UserSelf;
}

export interface Category {
  id: number;
  slug: string;
  name: string;
  description: string | null;
  sortOrder: number;
}

export type ItemKind = "car" | "business" | "melee" | "subscription";

export interface StoreItem {
  id: number;
  slug: string;
  kind: ItemKind;
  categorySlug: string;
  name: string;
  description: string | null;
  priceCents: number;
  currency: string;
  imageUrl: string | null;
  subscriptionPeriodDays: number | null;
}

export type OrderStatus = "PENDING" | "PAID" | "CANCELLED" | "REFUNDED";

export interface OrderItem {
  id: number;
  storeItemId: number | null;
  name: string;
  unitPriceCents: number;
  quantity: number;
}

export interface Order {
  id: number;
  status: OrderStatus;
  totalCents: number;
  currency: string;
  paymentReference: string | null;
  items: OrderItem[];
  createdAt: string;
}

export type TicketStatus = "OPEN" | "PENDING" | "CLOSED";

export interface TicketSummary {
  id: number;
  subject: string;
  status: TicketStatus;
  ownerId: number;
  ownerName: string;
  messageCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface TicketMessage {
  id: number;
  senderId: number;
  senderName: string;
  fromStaff: boolean;
  body: string;
  createdAt: string;
}

export interface TicketDetail {
  id: number;
  subject: string;
  status: TicketStatus;
  ownerId: number;
  ownerName: string;
  messages: TicketMessage[];
  createdAt: string;
  updatedAt: string;
}

export interface ServerStatus {
  online: boolean;
  players: number;
  maxPlayers: number;
  queue: string;
  checkedAt: string;
}

export interface ApiErrorBody {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors: { field: string; message: string }[];
}
