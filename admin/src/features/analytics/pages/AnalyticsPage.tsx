import { useEffect } from 'react';
import { RevenueChart } from '../components/RevenueChart';
import { OrderStatusChart } from '../components/OrderStatusChart';
import { AssignmentModeChart } from '../components/AssignmentModeChart';
import { TopWorkersTable } from '../components/TopWorkersTable';

export function AnalyticsPage() {
  useEffect(() => { document.title = 'Analytics — Car-bro Admin'; }, []);
  return (
    <div className="p-6 space-y-6 max-w-7xl mx-auto">
      <h1 className="text-2xl font-bold text-gray-900">Analytics</h1>
      <RevenueChart />
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <OrderStatusChart />
        <AssignmentModeChart />
      </div>
      <TopWorkersTable />
    </div>
  );
}
