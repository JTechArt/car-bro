import { apiClient } from '@/lib/axios';
import type { Admin } from '@/types';
interface LoginPayload { email: string; password: string; }
interface LoginResponse { token: string; admin: Admin; }
export async function loginAdmin(payload: LoginPayload): Promise<LoginResponse> {
  const { data } = await apiClient.post<LoginResponse>('/auth/admin/login', payload);
  return data;
}
