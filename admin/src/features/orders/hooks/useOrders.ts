import { useQuery } from '@tanstack/react-query';
import { getOrders } from '../api/orderApi';
import type { PaginatedResponse, Order } from '@/types';

export function useOrders(params?: { status?: string; search?: string }) {
  return useQuery<PaginatedResponse<Order>>({
    queryKey: ['orders', params],
    queryFn: () => getOrders(params),
  });
}
