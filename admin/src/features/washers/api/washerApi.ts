import { apiClient } from '@/lib/axios';
import type { Worker, PaginatedResponse } from '@/types';

export async function getWorkers(params?: { status?: string; search?: string }): Promise<PaginatedResponse<Worker>> {
  const { data } = await apiClient.get<PaginatedResponse<Worker>>('/workers', { params });
  return data;
}

export async function getWorkerById(id: string): Promise<Worker> {
  const { data } = await apiClient.get<Worker>(`/workers/${id}`);
  return data;
}

export async function approveWorker(id: string): Promise<Worker> {
  const { data } = await apiClient.patch<Worker>(`/admin/workers/${id}/approve`);
  return data;
}

export async function rejectWorker(id: string, note: string): Promise<Worker> {
  const { data } = await apiClient.patch<Worker>(`/admin/workers/${id}/reject`, { note });
  return data;
}

export async function suspendWorker(id: string): Promise<Worker> {
  const { data } = await apiClient.patch<Worker>(`/admin/workers/${id}/suspend`);
  return data;
}

export async function reactivateWorker(id: string): Promise<Worker> {
  const { data } = await apiClient.patch<Worker>(`/admin/workers/${id}/reactivate`);
  return data;
}

export async function clearStrikes(id: string): Promise<Worker> {
  const { data } = await apiClient.patch<Worker>(`/admin/workers/${id}/clear-strikes`);
  return data;
}

export async function updateEquipment(id: string, equipment: string): Promise<Worker> {
  const { data } = await apiClient.patch<Worker>(`/admin/workers/${id}`, { equipment });
  return data;
}
