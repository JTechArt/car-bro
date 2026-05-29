import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer } from 'recharts';
import { useAssignmentModeStats } from '../hooks/useAnalytics';
import { Spinner } from '@/components/ui/Spinner';

const COLORS = { AUTO: '#2563eb', BROADCAST: '#7c3aed', PICK: '#d97706' };

export function AssignmentModeChart() {
  const { data, isLoading } = useAssignmentModeStats();
  const chartData = data ? Object.entries(data).map(([name, value]) => ({ name, value })) : [];
  const total = chartData.reduce((s, d) => s + d.value, 0);

  return (
    <div className="bg-white rounded-xl border border-gray-200 p-5">
      <h2 className="font-semibold text-gray-900 mb-4">Assignment Modes</h2>
      {isLoading ? <div className="flex justify-center py-12"><Spinner /></div> : total === 0 ? (
        <div className="flex items-center justify-center h-40 text-gray-400 text-sm">No data</div>
      ) : (
        <ResponsiveContainer width="100%" height={180}>
          <PieChart>
            <Pie data={chartData} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={70} label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`} labelLine={false}>
              {chartData.map((entry) => <Cell key={entry.name} fill={COLORS[entry.name as keyof typeof COLORS] ?? '#9ca3af'} />)}
            </Pie>
            <Tooltip />
          </PieChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}
