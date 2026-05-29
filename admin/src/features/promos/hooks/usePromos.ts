import { useQuery } from '@tanstack/react-query';
import { getPromos } from '../api/promoApi';
import type { Promo } from '@/types';

export function usePromos() {
  return useQuery<Promo[]>({ queryKey: ['promos'], queryFn: getPromos });
}
