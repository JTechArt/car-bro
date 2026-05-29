import { useQuery } from '@tanstack/react-query';
import { getOrderById } from '../api/orderApi';
import type { Order } from '@/types';

export function useOrderDetail(id: string) {
  return useQuery<Order>({
    queryKey: ['orders', id],
    queryFn: () => getOrderById(id),
    enabled: !!id,
  });
}
