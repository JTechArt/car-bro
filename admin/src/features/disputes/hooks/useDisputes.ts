import { useQuery } from '@tanstack/react-query';
import { getDisputes } from '../api/disputeApi';
import type { PaginatedResponse, Dispute } from '@/types';

export function useDisputes(params?: { status?: string }) {
  return useQuery<PaginatedResponse<Dispute>>({
    queryKey: ['disputes', params],
    queryFn: () => getDisputes(params),
  });
}
