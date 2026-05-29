import { useEffect } from 'react';
import { useDashboardStats } from '../hooks/useDashboardStats';
import { useRecentOrders } from '../hooks/useRecentOrders';
import { StatsCard } from '../components/StatsCard';
import { AlertCard } from '../components/AlertCard';
import { RecentOrdersTable } from '../components/RecentOrdersTable';
import { LiveWorkerMap } from '../components/LiveWorkerMap';
import { Spinner } from '@/components/ui/Spinner';

export function DashboardPage() {
  const { data: stats, isLoading: statsLoading } = useDashboardStats();
  const { data: recentOrders = [] } = useRecentOrders();

  useEffect(() => { document.title = 'Dashboard — Car-bro Admin'; }, []);

  if (statsLoading) return <div className="flex items-center justify-center h-64"><Spinner size="lg" /></div>;

  return (
    <div className="p-6 space-y-6 max-w-7xl mx-auto">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
        <p className="text-gray-500 text-sm mt-1">Operations overview · auto-refreshes every 30s</p>
      </div>
      <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-4">
        <StatsCard title="Active Orders" value={stats?.activeOrders ?? 0} icon="🚗" color="blue" />
        <StatsCard title="Online Workers" value={stats?.onlineWorkers ?? 0} icon="👤" color="green" />
        <StatsCard title="Today's Revenue" value={`${(stats?.todayRevenue ?? 0).toLocaleString()} AMD`} icon="💰" color="purple" />
        <StatsCard title="Completed Today" value={stats?.completedToday ?? 0} icon="✅" color="green" />
        <StatsCard title="Cancelled Today" value={stats?.cancelledToday ?? 0} icon="❌" color="red" />
      </div>
      <div className="space-y-2">
        <AlertCard testId="alert-openDisputes" label="open disputes" value={stats?.openDisputes ?? 0} to="/disputes" icon="⚠️" />
        <AlertCard testId="alert-pendingApprovals" label="pending washer approvals" value={stats?.pendingApprovals ?? 0} to="/washers/approval" icon="🕐" />
        <AlertCard testId="alert-autoOfflined" label="auto-offlined workers" value={stats?.autoOfflinedWorkers ?? 0} to="/washers" icon="🔴" />
      </div>
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-1"><LiveWorkerMap /></div>
        <div className="lg:col-span-2 bg-white rounded-xl border border-gray-200 overflow-hidden">
          <div className="px-5 py-4 border-b border-gray-100">
            <h2 className="font-semibold text-gray-900">Recent Orders</h2>
          </div>
          <RecentOrdersTable orders={recentOrders} />
        </div>
      </div>
    </div>
  );
}
