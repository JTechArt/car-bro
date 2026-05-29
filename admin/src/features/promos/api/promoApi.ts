import { apiClient } from '@/lib/axios';
import type { Promo } from '@/types';

export async function getPromos(): Promise<Promo[]> {
  const { data } = await apiClient.get<Promo[]>('/promos');
  return data;
}

export async function createPromo(payload: Omit<Promo, 'id' | 'usedCount' | 'status'>): Promise<Promo> {
  const { data } = await apiClient.post<Promo>('/admin/promos', payload);
  return data;
}

export async function deactivatePromo(id: string): Promise<Promo> {
  const { data } = await apiClient.delete<Promo>(`/admin/promos/${id}`);
  return data;
}
