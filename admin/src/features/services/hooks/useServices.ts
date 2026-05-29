import { useQuery, useQueryClient, useMutation } from '@tanstack/react-query';
import { getServices, toggleService } from '../api/serviceApi';
import { useToast } from '@/hooks/useToast';
import type { Service } from '@/types';

export function useServices() {
  return useQuery<Service[]>({ queryKey: ['services'], queryFn: getServices });
}

export function useToggleService() {
  const qc = useQueryClient();
  const toast = useToast();
  return useMutation({
    mutationFn: ({ id, active }: { id: string; active: boolean }) => toggleService(id, active),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['services'] }); toast.success('Service updated'); },
    onError: () => toast.error('Failed to update service'),
  });
}
