/**
 * API response types, mirroring the backend's role-scoped DTOs.
 * Note: these deliberately match the *allow-list* DTOs the API returns —
 * fields like passwordHash or lockout state simply do not exist here.
 */

export interface UserSelf {
  id: number;
  username: string;
  email: string;
  fivemId: string | null;
  discordId: string | null;
  roles: string[];
  createdAt: string;
}

export interface UserPublic {
  id: number;
  username: string;
}

export interface UserAdmin {
  id: number;
  username: string;
  email: string;
  roles: string[];
  enabled: boolean;
  failedLoginAttempts: number;
  lockedUntil: string | null;
  createdAt: string;
}

export interface AuthResponse {
  accessToken: string;
  expiresInSeconds: number;
  user: UserSelf;
}

export interface StoreCategory {
  id: number;
  slug: string;
  name: string;
  description: string | null;
  sortOrder: number;
}

export type ItemType = "CAR" | "BUSINESS" | "MELEE" | "SUBSCRIPTION";

export interface StoreItem {
  id: number;
  slug: string;
  name: string;
  description: string | null;
  itemType: ItemType;
  priceCents: number;
  imageUrl: string | null;
  billingPeriodDays: number | null;
  categorySlug: string;
  categoryName: string;
}

export type OrderStatus = "PENDING" | "PAID" | "CANCELLED" | "REFUNDED";

export interface OrderItem {
  itemName: string;
  unitPriceCents: number;
  quantity: number;
}

export interface Order {
  id: number;
  status: OrderStatus;
  totalCents: number;
  paymentRef: string | null;
  createdAt: string;
  items: OrderItem[];
}

export type TicketStatus = "OPEN" | "PENDING" | "CLOSED";

export interface TicketSummary {
  id: number;
  subject: string;
  status: TicketStatus;
  owner: UserPublic;
  createdAt: string;
  updatedAt: string;
}

export interface TicketMessage {
  id: number;
  sender: UserPublic;
  fromStaff: boolean;
  body: string;
  createdAt: string;
}

export interface TicketDetail extends TicketSummary {
  messages: TicketMessage[];
}

export interface ServerStatus {
  online: boolean;
  players: number;
  maxPlayers: number;
  queue: number;
  timestamp: string;
}

export interface ApiErrorBody {
  status: number;
  error: string;
  message: string;
  fieldErrors?: Record<string, string>;
}

export function isStaff(user: UserSelf | null): boolean {
  return !!user && (user.roles.includes("ROLE_STAFF") || user.roles.includes("ROLE_ADMIN"));
}
