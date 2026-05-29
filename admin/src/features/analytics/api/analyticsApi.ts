import { apiClient } from '@/lib/axios';
import type { RevenueData, OrderStats, AssignmentModeStats, TopWorker } from '@/types';

export async function getRevenue(period: string): Promise<RevenueData[]> {
  const { data } = await apiClient.get<RevenueData[]>('/analytics/revenue', { params: { period } });
  return data;
}

export async function getOrderStats(): Promise<OrderStats> {
  const { data } = await apiClient.get<OrderStats>('/analytics/order-stats');
  return data;
}

export async function getAssignmentModeStats(): Promise<AssignmentModeStats> {
  const { data } = await apiClient.get<AssignmentModeStats>('/analytics/assignment-modes');
  return data;
}

export async function getTopWorkers(): Promise<TopWorker[]> {
  const { data } = await apiClient.get<TopWorker[]>('/analytics/top-workers');
  return data;
}
