import type { OrderStatus } from '@/types';

const STATUS_OPTIONS: Array<OrderStatus | ''> = ['', 'PLACED', 'ASSIGNED', 'EN_ROUTE', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED', 'DISPUTED'];

interface OrderFiltersProps {
  status: string;
  search: string;
  onStatusChange: (s: string) => void;
  onSearchChange: (s: string) => void;
}

export function OrderFilters({ status, search, onStatusChange, onSearchChange }: OrderFiltersProps) {
  return (
    <div className="flex gap-3 flex-wrap">
      <input value={search} onChange={e => onSearchChange(e.target.value)} placeholder="Search by client, worker..." className="border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 w-72" />
      <select value={status} onChange={e => onStatusChange(e.target.value)} className="border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500">
        {STATUS_OPTIONS.map(s => <option key={s} value={s}>{s || 'All statuses'}</option>)}
      </select>
    </div>
  );
}
