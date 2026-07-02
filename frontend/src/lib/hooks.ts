"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "./api";
import type {
  Category,
  Order,
  StoreItem,
  TicketDetail,
  TicketStatus,
  TicketSummary,
  UserSelf,
} from "./types";

export function useCategories() {
  return useQuery({
    queryKey: ["categories"],
    queryFn: () => api.get<Category[]>("/store/categories"),
    staleTime: 5 * 60_000,
  });
}

export function useStoreItems(categorySlug?: string) {
  return useQuery({
    queryKey: ["store-items", categorySlug ?? "all"],
    queryFn: () =>
      api.get<StoreItem[]>(`/store/items${categorySlug ? `?category=${encodeURIComponent(categorySlug)}` : ""}`),
  });
}

export function useStoreItem(id: string | number) {
  return useQuery({
    queryKey: ["store-item", String(id)],
    queryFn: () => api.get<StoreItem>(`/store/items/${id}`),
  });
}

export function useMyOrders() {
  return useQuery({ queryKey: ["orders"], queryFn: () => api.get<Order[]>("/orders") });
}

export function useCreateOrder() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (items: { storeItemId: number; quantity: number }[]) =>
      api.post<Order>("/orders", { items }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["orders"] }),
  });
}

export function useMyTickets() {
  return useQuery({ queryKey: ["tickets"], queryFn: () => api.get<TicketSummary[]>("/tickets") });
}

export function useMyTicket(id: string | number) {
  return useQuery({
    queryKey: ["ticket", String(id)],
    queryFn: () => api.get<TicketDetail>(`/tickets/${id}`),
  });
}

export function useCreateTicket() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (input: { subject: string; body: string }) =>
      api.post<TicketDetail>("/tickets", input),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["tickets"] }),
  });
}

export function useAddMyMessage(ticketId: string | number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: string) => api.post<TicketDetail>(`/tickets/${ticketId}/messages`, { body }),
    onSuccess: (data) => qc.setQueryData(["ticket", String(ticketId)], data),
  });
}

export function useUpdateProfile() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (input: { displayName?: string; discordId?: string; fivemId?: string }) =>
      api.put<UserSelf>("/users/me", input),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["me"] }),
  });
}

// ---- Staff ----
export function useStaffTickets(status?: TicketStatus) {
  return useQuery({
    queryKey: ["staff-tickets", status ?? "all"],
    queryFn: () =>
      api.get<TicketSummary[]>(`/staff/tickets${status ? `?status=${status}` : ""}`),
  });
}

export function useStaffTicket(id: string | number) {
  return useQuery({
    queryKey: ["staff-ticket", String(id)],
    queryFn: () => api.get<TicketDetail>(`/staff/tickets/${id}`),
  });
}

export function useStaffReply(ticketId: string | number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: string) => api.post<TicketDetail>(`/staff/tickets/${ticketId}/messages`, { body }),
    onSuccess: (data) => qc.setQueryData(["staff-ticket", String(ticketId)], data),
  });
}

export function useStaffUpdateStatus(ticketId: string | number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (status: TicketStatus) =>
      api.patch<TicketDetail>(`/staff/tickets/${ticketId}/status`, { status }),
    onSuccess: (data) => {
      qc.setQueryData(["staff-ticket", String(ticketId)], data);
      qc.invalidateQueries({ queryKey: ["staff-tickets"] });
    },
  });
}
