import { apiClient } from '@/lib/axios';
import type { Admin } from '@/types';

interface LoginPayload { email: string; password: string; }
interface LoginResponse { token: string; admin: Admin; }

export async function loginAdmin(payload: LoginPayload): Promise<LoginResponse> {
  // Backend wraps all responses in ApiResponse<T> = { success, data, error }
  const { data } = await apiClient.post<{ success: boolean; data: LoginResponse }>(
    '/auth/admin/login',
    payload
  );
  return data.data;
}
