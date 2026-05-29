import { useQuery } from '@tanstack/react-query';
import { getWorkers } from '../api/washerApi';
import type { PaginatedResponse, Worker } from '@/types';

export function useWashers(params?: { status?: string; search?: string }) {
  return useQuery<PaginatedResponse<Worker>>({
    queryKey: ['workers', params],
    queryFn: () => getWorkers(params),
  });
}
