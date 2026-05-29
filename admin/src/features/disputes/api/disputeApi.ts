import { apiClient } from '@/lib/axios';
import type { Dispute, PaginatedResponse } from '@/types';

export async function getDisputes(params?: { status?: string }): Promise<PaginatedResponse<Dispute>> {
  const { data } = await apiClient.get<PaginatedResponse<Dispute>>('/disputes', { params });
  return data;
}

export async function getDisputeById(id: string): Promise<Dispute> {
  const { data } = await apiClient.get<Dispute>(`/disputes/${id}`);
  return data;
}

export async function resolveDispute(id: string, resolution: string, adminNote: string): Promise<Dispute> {
  const { data } = await apiClient.patch<Dispute>(`/admin/disputes/${id}/resolve`, { resolution, adminNote });
  return data;
}
