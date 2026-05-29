import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useDisputes } from '../hooks/useDisputes';
import { DisputeStatusBadge } from '../components/DisputeStatusBadge';
import { Spinner } from '@/components/ui/Spinner';
import { EmptyState } from '@/components/ui/EmptyState';

const STATUS_TABS = [{ key: '', label: 'All' }, { key: 'OPEN', label: 'Open' }, { key: 'ESCALATED', label: 'Escalated' }, { key: 'RESOLVED', label: 'Resolved' }];

export function DisputesPage() {
  const navigate = useNavigate();
  const [status, setStatus] = useState('');
  const { data, isLoading } = useDisputes({ status: status || undefined });
  const disputes = data?.data ?? [];

  return (
    <div className="p-6 space-y-5 max-w-7xl mx-auto">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Disputes</h1>
        <span className="text-sm text-gray-500">{data?.total ?? 0} total</span>
      </div>
      <div className="flex gap-1 border-b border-gray-200">
        {STATUS_TABS.map(tab => (
          <button key={tab.key} onClick={() => setStatus(tab.key)} className={`px-4 py-2.5 text-sm font-medium border-b-2 transition-colors ${status === tab.key ? 'border-blue-600 text-blue-700' : 'border-transparent text-gray-500 hover:text-gray-700'}`}>{tab.label}</button>
        ))}
      </div>
      {isLoading ? <div className="flex justify-center py-12"><Spinner /></div> : disputes.length === 0 ? <EmptyState message="No disputes found" icon="⚠️" /> : (
        <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50"><tr>{['ID','Client','Worker','Reason','Status','Filed','Actions'].map(h => <th key={h} className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">{h}</th>)}</tr></thead>
            <tbody className="bg-white divide-y divide-gray-100">
              {disputes.map(d => (
                <tr key={d.id} className="hover:bg-gray-50">
                  <td className="px-4 py-3 text-sm font-mono text-gray-500">#{d.id.slice(-6)}</td>
                  <td className="px-4 py-3 text-sm text-gray-900">{d.clientName}</td>
                  <td className="px-4 py-3 text-sm text-gray-900">{d.workerName}</td>
                  <td className="px-4 py-3 text-sm text-gray-600">{d.reason.replace('_', ' ')}</td>
                  <td className="px-4 py-3"><DisputeStatusBadge status={d.status} /></td>
                  <td className="px-4 py-3 text-sm text-gray-500">{new Date(d.createdAt).toLocaleDateString()}</td>
                  <td className="px-4 py-3"><button onClick={() => navigate(`/disputes/${d.id}`)} className="text-sm text-blue-600 hover:underline">Review →</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
