import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useOrders } from '../hooks/useOrders';
import { OrderStatusBadge } from '../components/OrderStatusBadge';
import { OrderFilters } from '../components/OrderFilters';
import { Spinner } from '@/components/ui/Spinner';
import { EmptyState } from '@/components/ui/EmptyState';
import { Badge } from '@/components/ui/Badge';
import type { AssignmentMode } from '@/types';

const modeVariant: Record<AssignmentMode, 'blue' | 'purple' | 'orange'> = { AUTO: 'blue', BROADCAST: 'purple', PICK: 'orange' };

export function OrdersPage() {
  const navigate = useNavigate();
  const [status, setStatus] = useState('');
  const [search, setSearch] = useState('');
  const { data, isLoading } = useOrders({ status: status || undefined, search: search || undefined });
  const orders = data?.data ?? [];

  return (
    <div className="p-6 space-y-5 max-w-7xl mx-auto">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Orders</h1>
        <span className="text-sm text-gray-500">{data?.total ?? 0} total</span>
      </div>
      <OrderFilters status={status} search={search} onStatusChange={setStatus} onSearchChange={setSearch} />
      {isLoading ? (
        <div className="flex justify-center py-12"><Spinner /></div>
      ) : orders.length === 0 ? (
        <EmptyState message="No orders found" icon="📋" />
      ) : (
        <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50"><tr>{['ID','Client','Worker','Service','Status','Mode','Amount','Date'].map(h => <th key={h} className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">{h}</th>)}</tr></thead>
              <tbody className="bg-white divide-y divide-gray-100">
                {orders.map(o => (
                  <tr key={o.id} onClick={() => navigate(`/orders/${o.id}`)} className="cursor-pointer hover:bg-gray-50 transition-colors">
                    <td className="px-4 py-3 text-sm font-mono text-gray-500">#{o.id.slice(-6)}</td>
                    <td className="px-4 py-3 text-sm text-gray-900">{o.clientName}</td>
                    <td className="px-4 py-3 text-sm text-gray-900">{o.workerName}</td>
                    <td className="px-4 py-3 text-sm text-gray-600">{o.service}</td>
                    <td className="px-4 py-3"><OrderStatusBadge status={o.status} /></td>
                    <td className="px-4 py-3"><Badge variant={modeVariant[o.assignmentMode]}>{o.assignmentMode}</Badge></td>
                    <td className="px-4 py-3 text-sm text-gray-900">{o.amount.toLocaleString()} AMD</td>
                    <td className="px-4 py-3 text-sm text-gray-500">{new Date(o.createdAt).toLocaleDateString()}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
