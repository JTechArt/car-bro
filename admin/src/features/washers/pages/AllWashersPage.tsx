import { useState } from 'react';
import { useWashers } from '../hooks/useWashers';
import { WasherTable } from '../components/WasherTable';
import { Spinner } from '@/components/ui/Spinner';

const STATUS_OPTIONS = ['', 'ACTIVE', 'SUSPENDED', 'PENDING_APPROVAL', 'REJECTED'];

export function AllWashersPage() {
  const [status, setStatus] = useState('');
  const [search, setSearch] = useState('');
  const { data, isLoading } = useWashers({ status: status || undefined, search: search || undefined });

  return (
    <div className="p-6 space-y-5 max-w-7xl mx-auto">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">All Washers</h1>
        <span className="text-sm text-gray-500">{data?.total ?? 0} total</span>
      </div>
      <div className="flex gap-3">
        <input value={search} onChange={e => setSearch(e.target.value)} placeholder="Search by name or phone..." className="border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 w-72" />
        <select value={status} onChange={e => setStatus(e.target.value)} className="border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500">
          {STATUS_OPTIONS.map(s => <option key={s} value={s}>{s || 'All statuses'}</option>)}
        </select>
      </div>
      {isLoading ? <div className="flex justify-center py-12"><Spinner /></div> : <div className="bg-white rounded-xl border border-gray-200 overflow-hidden"><WasherTable workers={data?.data ?? []} /></div>}
    </div>
  );
}
