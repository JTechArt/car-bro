import { useQuery } from '@tanstack/react-query';
import { getPayouts } from '../api/payoutApi';
import type { Payout } from '@/types';

export function usePayouts(period?: string) {
  return useQuery<Payout[]>({ queryKey: ['payouts', period], queryFn: () => getPayouts(period) });
}
