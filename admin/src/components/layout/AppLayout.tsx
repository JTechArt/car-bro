import { Outlet } from 'react-router-dom';
import { Sidebar } from './Sidebar';
import { ToastContainer } from '@/components/ui/Toast';
import { useUiStore } from '@/store/uiStore';

export function AppLayout() {
  const { sidebarCollapsed, setSidebarCollapsed } = useUiStore();
  return (
    <div className="flex h-screen overflow-hidden bg-gray-50">
      <Sidebar collapsed={sidebarCollapsed} />
      <div className="flex-1 flex flex-col overflow-hidden">
        <header className="bg-white border-b border-gray-200 px-4 py-2 flex items-center gap-3 md:hidden">
          <button onClick={() => setSidebarCollapsed(!sidebarCollapsed)} className="p-1.5 rounded-lg hover:bg-gray-100">
            <div className="w-5 h-0.5 bg-gray-600 mb-1" /><div className="w-5 h-0.5 bg-gray-600 mb-1" /><div className="w-5 h-0.5 bg-gray-600" />
          </button>
          <span className="font-semibold text-gray-900 text-sm">Car-bro Admin</span>
        </header>
        <main className="flex-1 overflow-y-auto">
          <Outlet />
        </main>
      </div>
      <ToastContainer />
    </div>
  );
}
