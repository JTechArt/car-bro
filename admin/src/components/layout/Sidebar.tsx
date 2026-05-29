import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { SidebarItem } from './SidebarItem';
import { useAuthStore } from '@/store/authStore';
import { useQuery } from '@tanstack/react-query';
import { apiClient } from '@/lib/axios';
import type { BadgeCounts } from '@/types';

export function Sidebar({ collapsed = false }: { collapsed?: boolean }) {
  const { admin, logout } = useAuthStore();
  const navigate = useNavigate();
  const [washersOpen, setWashersOpen] = useState(true);
  const { data: badges } = useQuery<BadgeCounts>({
    queryKey: ['badges'],
    queryFn: async () => { const { data } = await apiClient.get('/badges'); return data; },
    refetchInterval: 60_000,
  });
  const handleLogout = () => { logout(); navigate('/login'); };
  return (
    <aside className={`h-screen bg-white border-r border-gray-200 flex flex-col transition-all ${collapsed ? 'w-16' : 'w-60'} flex-shrink-0`}>
      <div className="px-4 py-5 border-b border-gray-100">
        {collapsed ? <div className="flex justify-center"><div className="w-8 h-8 bg-blue-600 rounded-lg flex items-center justify-center"><span className="text-white font-bold text-sm">C</span></div></div>
        : <div className="flex items-center gap-2"><div className="w-8 h-8 bg-blue-600 rounded-lg flex items-center justify-center flex-shrink-0"><span className="text-white font-bold text-sm">C</span></div><span className="font-bold text-gray-900 text-lg">Car-bro</span><span className="text-xs text-gray-400 mt-0.5">Admin</span></div>}
      </div>
      <nav className="flex-1 overflow-y-auto px-2 py-3 space-y-0.5">
        <SidebarItem to="/dashboard" icon="▦" label="Dashboard" collapsed={collapsed} />
        {!collapsed && <button onClick={() => setWashersOpen((o) => !o)} className="w-full flex items-center gap-3 px-3 py-2 rounded-lg text-sm font-medium text-gray-600 hover:bg-gray-100"><span className="w-5 h-5">🚿</span><span className="flex-1 text-left">Washers</span><span className="text-xs">{washersOpen ? '▾' : '▸'}</span></button>}
        {(collapsed || washersOpen) && <div className={collapsed ? '' : 'pl-3 space-y-0.5'}><SidebarItem to="/washers/approval" icon="✅" label="Approval Queue" badge={badges?.pendingApprovals} collapsed={collapsed} /><SidebarItem to="/washers" icon="👤" label="All Washers" collapsed={collapsed} /></div>}
        <SidebarItem to="/orders" icon="📋" label="Orders" collapsed={collapsed} />
        <SidebarItem to="/disputes" icon="⚠️" label="Disputes" badge={badges?.openDisputes} collapsed={collapsed} />
        <SidebarItem to="/clients" icon="👥" label="Clients" collapsed={collapsed} />
        <SidebarItem to="/chat/support" icon="💬" label="Support" badge={badges?.unreadSupportMessages} collapsed={collapsed} />
        <SidebarItem to="/chat/workers" icon="📱" label="Worker Chats" badge={badges?.unreadWorkerMessages} collapsed={collapsed} />
        <SidebarItem to="/services" icon="🔧" label="Services" collapsed={collapsed} />
        <SidebarItem to="/payouts" icon="💰" label="Payouts" collapsed={collapsed} />
        <SidebarItem to="/promos" icon="🎟️" label="Promo Codes" collapsed={collapsed} />
        <SidebarItem to="/analytics" icon="📊" label="Analytics" collapsed={collapsed} />
        <SidebarItem to="/config" icon="⚙️" label="System Config" collapsed={collapsed} />
      </nav>
      <div className="border-t border-gray-100 px-2 py-3">
        {!collapsed && admin && <div className="px-3 py-2 mb-1"><p className="text-xs font-medium text-gray-900 truncate">{admin.name}</p><p className="text-xs text-gray-400 truncate">{admin.email}</p></div>}
        <button onClick={handleLogout} className="w-full flex items-center gap-3 px-3 py-2 rounded-lg text-sm font-medium text-red-600 hover:bg-red-50 transition-colors"><span className="w-5 h-5 flex-shrink-0">↩</span>{!collapsed && <span>Sign Out</span>}</button>
      </div>
    </aside>
  );
}
