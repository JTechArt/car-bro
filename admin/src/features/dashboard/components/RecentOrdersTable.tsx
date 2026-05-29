import { Badge } from '@/components/ui/Badge';
import { EmptyState } from '@/components/ui/EmptyState';
import type { Order, OrderStatus } from '@/types';

function statusVariant(status: OrderStatus): 'green' | 'blue' | 'yellow' | 'red' | 'gray' | 'purple' | 'orange' {
  const map: Record<OrderStatus, 'green' | 'blue' | 'yellow' | 'red' | 'gray' | 'purple' | 'orange'> = {
    COMPLETED: 'green', PLACED: 'blue', ASSIGNED: 'purple',
    EN_ROUTE: 'purple', IN_PROGRESS: 'orange', CANCELLED: 'gray', DISPUTED: 'red',
  };
  return map[status] ?? 'gray';
}

export function RecentOrdersTable({ orders }: { orders: Order[] }) {
  if (orders.length === 0) return <EmptyState message="No orders yet" icon="📋" />;
  return (
    <div className="overflow-x-auto">
      <table className="min-w-full divide-y divide-gray-200">
        <thead className="bg-gray-50"><tr>{['ID','Client','Worker','Service','Status','Amount','Time'].map(h => <th key={h} className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">{h}</th>)}</tr></thead>
        <tbody className="bg-white divide-y divide-gray-100">
          {orders.map(order => (
            <tr key={order.id} className="hover:bg-gray-50">
              <td className="px-4 py-3 text-sm font-mono text-gray-500">#{order.id.slice(-6)}</td>
              <td className="px-4 py-3 text-sm text-gray-900">{order.clientName}</td>
              <td className="px-4 py-3 text-sm text-gray-900">{order.workerName}</td>
              <td className="px-4 py-3 text-sm text-gray-600">{order.service}</td>
              <td className="px-4 py-3"><Badge variant={statusVariant(order.status)}>{order.status}</Badge></td>
              <td className="px-4 py-3 text-sm text-gray-900">{order.amount.toLocaleString()} AMD</td>
              <td className="px-4 py-3 text-sm text-gray-500">{new Date(order.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
