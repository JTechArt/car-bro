import { useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { usePayouts } from '../hooks/usePayouts';
import { markPayoutsProcessed } from '../api/payoutApi';
import { useToast } from '@/hooks/useToast';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Spinner } from '@/components/ui/Spinner';
import { EmptyState } from '@/components/ui/EmptyState';
import type { PayoutStatus } from '@/types';

const PERIODS = [
  { key: 'week', label: 'This Week' },
  { key: 'month', label: 'This Month' },
];

const statusVariant: Record<PayoutStatus, 'yellow' | 'green'> = {
  PENDING: 'yellow',
  PROCESSED: 'green',
};

export function PayoutsPage() {
  const [period, setPeriod] = useState('week');
  const [selected, setSelected] = useState<Set<string>>(new Set());
  const { data: payouts = [], isLoading } = usePayouts(period);
  const qc = useQueryClient();
  const toast = useToast();
  const [loading, setLoading] = useState(false);

  const toggleSelect = (id: string) => setSelected(prev => {
    const s = new Set(prev);
    s.has(id) ? s.delete(id) : s.add(id);
    return s;
  });

  const handleProcess = async () => {
    setLoading(true);
    try {
      await markPayoutsProcessed([...selected]);
      qc.invalidateQueries({ queryKey: ['payouts'] });
      toast.success('Payouts marked as processed');
      setSelected(new Set());
    } catch {
      toast.error('Failed to process payouts');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="p-6 space-y-5 max-w-6xl mx-auto">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Payouts</h1>
        <div className="flex gap-2">
          {PERIODS.map(p => (
            <button
              key={p.key}
              onClick={() => setPeriod(p.key)}
              className={`px-3 py-1.5 text-sm rounded-lg font-medium transition-colors ${period === p.key ? 'bg-blue-600 text-white' : 'bg-gray-100 text-gray-700 hover:bg-gray-200'}`}
            >
              {p.label}
            </button>
          ))}
        </div>
      </div>
      {selected.size > 0 && (
        <div className="flex items-center gap-3 bg-blue-50 border border-blue-200 rounded-lg px-4 py-2">
          <span className="text-sm text-blue-800">{selected.size} selected</span>
          <Button size="sm" onClick={handleProcess} loading={loading}>Mark as Processed</Button>
        </div>
      )}
      {isLoading ? (
        <div className="flex justify-center py-12"><Spinner /></div>
      ) : payouts.length === 0 ? (
        <EmptyState message="No payouts for this period" icon="💰" />
      ) : (
        <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="w-10 px-4 py-3" />
                {['Worker', 'Period', 'Jobs', 'Total Earned', 'Payout Amount', 'Status'].map(h => (
                  <th key={h} className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">{h}</th>
                ))}
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-100">
              {payouts.map(p => (
                <tr key={p.id}>
                  <td className="px-4 py-3">
                    <input type="checkbox" checked={selected.has(p.id)} onChange={() => toggleSelect(p.id)} className="rounded border-gray-300" />
                  </td>
                  <td className="px-4 py-3 text-sm font-medium text-gray-900">{p.workerName}</td>
                  <td className="px-4 py-3 text-sm text-gray-600">{p.period}</td>
                  <td className="px-4 py-3 text-sm text-gray-900">{p.ordersCount}</td>
                  <td className="px-4 py-3 text-sm text-gray-900">{p.totalEarned.toLocaleString()} AMD</td>
                  <td className="px-4 py-3 text-sm text-gray-900 font-medium">{p.payoutAmount.toLocaleString()} AMD</td>
                  <td className="px-4 py-3">
                    <Badge variant={statusVariant[p.status]}>{p.status}</Badge>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
