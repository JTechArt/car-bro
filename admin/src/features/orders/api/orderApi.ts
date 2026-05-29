import { apiClient } from '@/lib/axios';
import type { Order, PaginatedResponse } from '@/types';

export async function getOrders(params?: { status?: string; search?: string }): Promise<PaginatedResponse<Order>> {
  const { data } = await apiClient.get<PaginatedResponse<Order>>('/orders', { params });
  return data;
}

export async function getOrderById(id: string): Promise<Order> {
  const { data } = await apiClient.get<Order>(`/orders/${id}`);
  return data;
}

export async function reassignWorker(orderId: string, workerId: string): Promise<Order> {
  const { data } = await apiClient.patch<Order>(`/admin/orders/${orderId}/reassign`, { workerId });
  return data;
}

export async function forceCancelOrder(orderId: string, reason: string): Promise<Order> {
  const { data } = await apiClient.patch<Order>(`/admin/orders/${orderId}/force-cancel`, { reason });
  return data;
}

export async function issueRefund(orderId: string): Promise<Order> {
  const { data } = await apiClient.post<Order>(`/admin/orders/${orderId}/refund`);
  return data;
}
