import { useQuery } from '@tanstack/react-query';
import { getRecentOrders } from '../api/dashboardApi';
import type { Order } from '@/types';

export function useRecentOrders() {
  return useQuery<Order[]>({
    queryKey: ['dashboard', 'recent-orders'],
    queryFn: getRecentOrders,
    refetchInterval: 30_000,
  });
}
