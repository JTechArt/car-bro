import { useQuery } from '@tanstack/react-query';
import { getRevenue, getOrderStats, getAssignmentModeStats, getTopWorkers } from '../api/analyticsApi';
import type { RevenueData, OrderStats, AssignmentModeStats, TopWorker } from '@/types';

export function useRevenue(period: string) {
  return useQuery<RevenueData[]>({ queryKey: ['analytics', 'revenue', period], queryFn: () => getRevenue(period) });
}
export function useOrderStats() {
  return useQuery<OrderStats>({ queryKey: ['analytics', 'order-stats'], queryFn: getOrderStats });
}
export function useAssignmentModeStats() {
  return useQuery<AssignmentModeStats>({ queryKey: ['analytics', 'assignment-modes'], queryFn: getAssignmentModeStats });
}
export function useTopWorkers() {
  return useQuery<TopWorker[]>({ queryKey: ['analytics', 'top-workers'], queryFn: getTopWorkers });
}
