import type { Order, StoreCategory, StoreItem, Ticket } from "@/lib/types";

export const categories: StoreCategory[] = [
  {
    id: "vehicles",
    slug: "vehicles",
    displayName: "Vehicles",
    description: "Cosmetic vehicle packages for screenshots, cruises, and dealership roleplay.",
  },
  {
    id: "businesses",
    slug: "businesses",
    displayName: "Businesses",
    description: "Starter packs for restaurants, garages, and nightlife scenes.",
  },
  {
    id: "melee-weapons",
    slug: "melee-weapons",
    displayName: "Melee Weapons",
    description: "Decorative props balanced for roleplay scenes.",
  },
  {
    id: "subscriptions",
    slug: "subscriptions",
    displayName: "Subscriptions",
    description: "Cosmetic tags, queue priority, and QoL perks without pay-to-win framing.",
  },
];

export const storeItems: StoreItem[] = [
  {
    id: "sentinel-classic",
    categorySlug: "vehicles",
    category: "car",
    name: "Sentinel Classic Import",
    description: "A garage-ready coupe package with livery support and dealership copy.",
    imageUrl: "https://images.unsplash.com/photo-1542362567-b07e54358753?auto=format&fit=crop&w=1200&q=80",
    price: 24.99,
  },
  {
    id: "mirror-park-cafe",
    categorySlug: "businesses",
    category: "business",
    name: "Mirror Park Cafe Lease",
    description: "Mock lease bundle with menu, signage, and staff roleplay hooks.",
    imageUrl: "https://images.unsplash.com/photo-1554118811-1e0d58224f24?auto=format&fit=crop&w=1200&q=80",
    price: 39.99,
  },
  {
    id: "ceremonial-baton",
    categorySlug: "melee-weapons",
    category: "melee",
    name: "Ceremonial Baton Prop",
    description: "A decorative prop for ceremonies, screenshots, and event scenes.",
    imageUrl: "https://images.unsplash.com/photo-1519074069444-1ba4fff66d16?auto=format&fit=crop&w=1200&q=80",
    price: 7.99,
  },
  {
    id: "civic-supporter",
    categorySlug: "subscriptions",
    category: "subscription",
    name: "Civic Supporter",
    description: "Queue priority, cosmetic chat tag, and name color. No gameplay power.",
    imageUrl: "https://images.unsplash.com/photo-1519608487953-e999c86e7455?auto=format&fit=crop&w=1200&q=80",
    price: 9.99,
  },
];

export const orders: Order[] = [
  {
    id: "order-demo-1",
    status: "PAID_MOCK",
    totalAmount: 34.98,
    items: [
      { itemId: "sentinel-classic", name: "Sentinel Classic Import", quantity: 1, unitPrice: 24.99 },
      { itemId: "civic-supporter", name: "Civic Supporter", quantity: 1, unitPrice: 9.99 },
    ],
  },
];

export const tickets: Ticket[] = [
  {
    id: "ticket-demo-1",
    userId: "demo-user",
    userDisplayName: "Demo Citizen",
    subject: "Business whitelist question",
    status: "open",
    messages: [
      {
        id: "message-1",
        senderId: "demo-user",
        senderDisplayName: "Demo Citizen",
        staffMessage: false,
        body: "Can I preview the cafe lease before mock checkout?",
        createdAt: new Date().toISOString(),
      },
      {
        id: "message-2",
        senderId: "staff-1",
        senderDisplayName: "Staff",
        staffMessage: true,
        body: "Yes, the demo flow can show a preview screen before creating a mock paid order.",
        createdAt: new Date().toISOString(),
      },
    ],
  },
];
