import { useQuery } from '@tanstack/react-query';
import { getClients } from '../api/clientApi';
import type { PaginatedResponse, Client } from '@/types';

export function useClients(params?: { status?: string; search?: string }) {
  return useQuery<PaginatedResponse<Client>>({
    queryKey: ['clients', params],
    queryFn: () => getClients(params),
  });
}
