import { apiClient } from '@/lib/axios';
import type { Service } from '@/types';

export async function getServices(): Promise<Service[]> {
  const { data } = await apiClient.get<Service[]>('/services');
  return data;
}

export async function createService(payload: Omit<Service, 'id'>): Promise<Service> {
  const { data } = await apiClient.post<Service>('/admin/services', payload);
  return data;
}

export async function toggleService(id: string, active: boolean): Promise<Service> {
  const { data } = await apiClient.patch<Service>(`/admin/services/${id}`, { active });
  return data;
}
