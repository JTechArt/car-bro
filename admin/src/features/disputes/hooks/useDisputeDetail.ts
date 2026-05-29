import { useQuery } from '@tanstack/react-query';
import { getDisputeById } from '../api/disputeApi';
import type { Dispute } from '@/types';

export function useDisputeDetail(id: string) {
  return useQuery<Dispute>({
    queryKey: ['disputes', id],
    queryFn: () => getDisputeById(id),
    enabled: !!id,
  });
}
