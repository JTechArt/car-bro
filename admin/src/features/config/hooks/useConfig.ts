import { useQuery, useQueryClient } from '@tanstack/react-query';
import { getConfigs, updateConfig } from '../api/configApi';
import { useToast } from '@/hooks/useToast';
import type { SystemConfig } from '@/types';

export function useConfig() {
  return useQuery<SystemConfig[]>({ queryKey: ['config'], queryFn: getConfigs });
}

export function useUpdateConfig() {
  const qc = useQueryClient();
  const toast = useToast();
  return async (key: string, value: string) => {
    await updateConfig(key, value);
    qc.invalidateQueries({ queryKey: ['config'] });
    toast.success('Config updated');
  };
}
