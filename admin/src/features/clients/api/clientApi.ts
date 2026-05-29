import { apiClient } from '@/lib/axios';
import type { Client, PaginatedResponse } from '@/types';

export async function getClients(params?: { status?: string; search?: string }): Promise<PaginatedResponse<Client>> {
  const { data } = await apiClient.get<PaginatedResponse<Client>>('/clients', { params });
  return data;
}

export async function getClientById(id: string): Promise<Client> {
  const { data } = await apiClient.get<Client>(`/clients/${id}`);
  return data;
}

export async function suspendClient(id: string): Promise<Client> {
  const { data } = await apiClient.patch<Client>(`/admin/clients/${id}/suspend`);
  return data;
}

export async function reactivateClient(id: string): Promise<Client> {
  const { data } = await apiClient.patch<Client>(`/admin/clients/${id}/reactivate`);
  return data;
}
