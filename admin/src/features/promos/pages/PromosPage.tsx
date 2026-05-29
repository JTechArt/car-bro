import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { usePromos } from '../hooks/usePromos';
import { deactivatePromo } from '../api/promoApi';
import { useToast } from '@/hooks/useToast';
import { PromoFormModal } from '../components/PromoFormModal';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Spinner } from '@/components/ui/Spinner';
import { EmptyState } from '@/components/ui/EmptyState';
import type { PromoStatus } from '@/types';

const statusVariant: Record<PromoStatus, 'green' | 'gray' | 'red'> = {
  ACTIVE: 'green',
  EXPIRED: 'gray',
  EXHAUSTED: 'red',
};

export function PromosPage() {
  const { data: promos = [], isLoading } = usePromos();
  const [showCreate, setShowCreate] = useState(false);
  const qc = useQueryClient();
  const toast = useToast();

  const { mutate: deactivate } = useMutation({
    mutationFn: deactivatePromo,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['promos'] }); toast.success('Promo deactivated'); },
    onError: () => toast.error('Failed to deactivate promo'),
  });

  return (
    <div className="p-6 space-y-5 max-w-5xl mx-auto">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Promo Codes</h1>
        <Button size="sm" onClick={() => setShowCreate(true)}>+ Create Promo</Button>
      </div>
      {isLoading ? (
        <div className="flex justify-center py-12"><Spinner /></div>
      ) : promos.length === 0 ? (
        <EmptyState message="No promo codes" icon="🎟️" />
      ) : (
        <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                {['Code', 'Type', 'Value', 'Used / Max', 'Expiry', 'Status', ''].map(h => (
                  <th key={h} className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">{h}</th>
                ))}
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-100">
              {promos.map(p => (
                <tr key={p.id}>
                  <td className="px-4 py-3 text-sm font-mono font-medium text-gray-900">{p.code}</td>
                  <td className="px-4 py-3 text-sm text-gray-600">{p.discountType}</td>
                  <td className="px-4 py-3 text-sm text-gray-900">
                    {p.discountType === 'PERCENT' ? `${p.value}%` : `${p.value.toLocaleString()} AMD`}
                  </td>
                  <td className="px-4 py-3 text-sm text-gray-600">{p.usedCount} / {p.maxUses}</td>
                  <td className="px-4 py-3 text-sm text-gray-600">{new Date(p.expiresAt).toLocaleDateString()}</td>
                  <td className="px-4 py-3">
                    <Badge variant={statusVariant[p.status]}>{p.status}</Badge>
                  </td>
                  <td className="px-4 py-3">
                    {p.status === 'ACTIVE' && (
                      <button
                        onClick={() => deactivate(p.id)}
                        className="text-xs text-red-600 hover:text-red-800 font-medium"
                      >
                        Deactivate
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <PromoFormModal open={showCreate} onClose={() => setShowCreate(false)} />
    </div>
  );
}
