import { useQuery } from '@tanstack/react-query';
import { getDashboardStats } from '../api/dashboardApi';
import type { DashboardStats } from '@/types';

export function useDashboardStats() {
  return useQuery<DashboardStats>({
    queryKey: ['dashboard', 'stats'],
    queryFn: getDashboardStats,
    refetchInterval: 30_000,
  });
}
