import { useNavigate } from 'react-router-dom';
import { WasherStatusBadge } from './WasherStatusBadge';
import { EmptyState } from '@/components/ui/EmptyState';
import type { Worker } from '@/types';

export function WasherTable({ workers }: { workers: Worker[] }) {
  const navigate = useNavigate();
  if (workers.length === 0) return <EmptyState message="No washers found" icon="🚿" />;
  return (
    <div className="overflow-x-auto">
      <table className="min-w-full divide-y divide-gray-200">
        <thead className="bg-gray-50">
          <tr>{['Name','Phone','Status','Rating','Jobs','Strikes','Joined'].map(h => <th key={h} className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">{h}</th>)}</tr>
        </thead>
        <tbody className="bg-white divide-y divide-gray-100">
          {workers.map(w => (
            <tr key={w.id} onClick={() => navigate(`/washers/${w.id}`)} className="cursor-pointer hover:bg-gray-50 transition-colors">
              <td className="px-4 py-3 text-sm font-medium text-gray-900">{w.name}</td>
              <td className="px-4 py-3 text-sm text-gray-600">{w.phone}</td>
              <td className="px-4 py-3"><WasherStatusBadge status={w.status} /></td>
              <td className="px-4 py-3 text-sm text-gray-900">{'⭐'.repeat(Math.round(w.rating))} {w.rating.toFixed(1)}</td>
              <td className="px-4 py-3 text-sm text-gray-900">{w.jobsCompleted}</td>
              <td className="px-4 py-3 text-sm text-gray-900">{w.strikes}</td>
              <td className="px-4 py-3 text-sm text-gray-500">{new Date(w.joinedAt).toLocaleDateString()}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
