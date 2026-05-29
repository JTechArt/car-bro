import { useState } from 'react';
import { AreaChart, Area, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts';
import { useRevenue } from '../hooks/useAnalytics';
import { Spinner } from '@/components/ui/Spinner';

const PERIODS = [{ key: 'daily', label: 'Daily' }, { key: 'weekly', label: 'Weekly' }, { key: 'monthly', label: 'Monthly' }];

export function RevenueChart() {
  const [period, setPeriod] = useState('daily');
  const { data = [], isLoading } = useRevenue(period);

  return (
    <div className="bg-white rounded-xl border border-gray-200 p-5">
      <div className="flex items-center justify-between mb-4">
        <h2 className="font-semibold text-gray-900">Revenue (AMD)</h2>
        <div className="flex gap-1">
          {PERIODS.map(p => (
            <button key={p.key} onClick={() => setPeriod(p.key)} className={`px-2.5 py-1 text-xs rounded-lg font-medium transition-colors ${period === p.key ? 'bg-blue-600 text-white' : 'bg-gray-100 text-gray-700 hover:bg-gray-200'}`}>{p.label}</button>
          ))}
        </div>
      </div>
      {isLoading ? <div className="flex justify-center py-12"><Spinner /></div> : data.length === 0 ? (
        <div className="flex items-center justify-center h-40 text-gray-400 text-sm">No revenue data</div>
      ) : (
        <ResponsiveContainer width="100%" height={200}>
          <AreaChart data={data}>
            <XAxis dataKey="date" tick={{ fontSize: 11 }} />
            <YAxis tick={{ fontSize: 11 }} tickFormatter={v => `${(v/1000).toFixed(0)}k`} />
            <Tooltip formatter={(v: number) => [`${v.toLocaleString()} AMD`, 'Revenue']} />
            <Area type="monotone" dataKey="revenue" stroke="#2563eb" fill="#dbeafe" strokeWidth={2} />
          </AreaChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}
