import { apiClient } from '@/lib/axios';
import type { DashboardStats, Order } from '@/types';

export async function getDashboardStats(): Promise<DashboardStats> {
  const { data } = await apiClient.get<DashboardStats>('/dashboard/stats');
  return data;
}

export async function getRecentOrders(): Promise<Order[]> {
  const { data } = await apiClient.get<Order[]>('/dashboard/recent-orders');
  return data;
}
