import { Outlet } from 'react-router-dom';
import { Sidebar } from './Sidebar';
import { ToastContainer } from '@/components/ui/Toast';
import { useUiStore } from '@/store/uiStore';
export function AppLayout() {
  const collapsed = useUiStore((s) => s.sidebarCollapsed);
  return <div className="flex h-screen overflow-hidden bg-gray-50"><Sidebar collapsed={collapsed} /><main className="flex-1 overflow-y-auto"><Outlet /></main><ToastContainer /></div>;
}
