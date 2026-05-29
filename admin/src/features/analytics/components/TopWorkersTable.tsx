import { useTopWorkers } from '../hooks/useAnalytics';
import { Spinner } from '@/components/ui/Spinner';
import { EmptyState } from '@/components/ui/EmptyState';

export function TopWorkersTable() {
  const { data: workers = [], isLoading } = useTopWorkers();

  return (
    <div className="bg-white rounded-xl border border-gray-200 p-5">
      <h2 className="font-semibold text-gray-900 mb-4">Top Workers</h2>
      {isLoading ? <div className="flex justify-center py-8"><Spinner /></div> : workers.length === 0 ? <EmptyState message="No data" /> : (
        <table className="min-w-full">
          <thead><tr className="border-b border-gray-200">{['#','Name','Jobs','Rating','Earnings'].map(h => <th key={h} className="text-left text-xs font-medium text-gray-500 uppercase pb-2 pr-4">{h}</th>)}</tr></thead>
          <tbody className="divide-y divide-gray-100">
            {workers.map((w, i) => (
              <tr key={w.id}>
                <td className="py-2 pr-4 text-sm text-gray-400">{i + 1}</td>
                <td className="py-2 pr-4 text-sm font-medium text-gray-900">{w.name}</td>
                <td className="py-2 pr-4 text-sm text-gray-600">{w.jobsCompleted}</td>
                <td className="py-2 pr-4 text-sm text-gray-600">⭐ {w.rating.toFixed(1)}</td>
                <td className="py-2 text-sm font-medium text-green-700">{w.earnings.toLocaleString()} AMD</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
