import { apiClient } from '@/lib/axios';
import type { SystemConfig } from '@/types';

export async function getConfigs(): Promise<SystemConfig[]> {
  const { data } = await apiClient.get<SystemConfig[]>('/config');
  return data;
}

export async function updateConfig(key: string, value: string): Promise<SystemConfig> {
  const { data } = await apiClient.put<SystemConfig>(`/admin/config/${key}`, { value });
  return data;
}
