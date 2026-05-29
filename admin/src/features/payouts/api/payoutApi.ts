import { apiClient } from '@/lib/axios';
import type { Payout } from '@/types';

export async function getPayouts(period?: string): Promise<Payout[]> {
  const { data } = await apiClient.get<Payout[]>('/payouts', { params: { period } });
  return data;
}

export async function markPayoutsProcessed(payoutIds: string[]): Promise<void> {
  await apiClient.post('/admin/payouts/process', { payoutIds });
}
