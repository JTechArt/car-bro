import { useQuery } from '@tanstack/react-query';
import { getWorkerById } from '../api/washerApi';
import type { Worker } from '@/types';

export function useWasherDetail(id: string) {
  return useQuery<Worker>({
    queryKey: ['workers', id],
    queryFn: () => getWorkerById(id),
    enabled: !!id,
  });
}
