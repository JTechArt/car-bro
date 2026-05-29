import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts';
import { useOrderStats } from '../hooks/useAnalytics';
import { Spinner } from '@/components/ui/Spinner';

export function OrderStatusChart() {
  const { data, isLoading } = useOrderStats();
  const chartData = data ? [
    { name: 'Completed', value: data.completed, fill: '#16a34a' },
    { name: 'Cancelled', value: data.cancelled, fill: '#9ca3af' },
    { name: 'Disputed', value: data.disputed, fill: '#dc2626' },
  ] : [];

  return (
    <div className="bg-white rounded-xl border border-gray-200 p-5">
      <h2 className="font-semibold text-gray-900 mb-4">Orders by Status</h2>
      {isLoading ? <div className="flex justify-center py-12"><Spinner /></div> : (
        <ResponsiveContainer width="100%" height={180}>
          <BarChart data={chartData}>
            <XAxis dataKey="name" tick={{ fontSize: 11 }} />
            <YAxis tick={{ fontSize: 11 }} />
            <Tooltip />
            <Bar dataKey="value" name="Orders">{chartData.map((entry, i) => <rect key={i} fill={entry.fill} />)}</Bar>
          </BarChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}
