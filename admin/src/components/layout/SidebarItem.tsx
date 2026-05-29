import { NavLink } from 'react-router-dom';
import React from 'react';
interface SidebarItemProps { to: string; icon: React.ReactNode; label: string; badge?: number; collapsed?: boolean; }
export function SidebarItem({ to, icon, label, badge, collapsed = false }: SidebarItemProps) {
  return <NavLink to={to} className={({ isActive }) => `flex items-center gap-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${isActive ? 'bg-blue-50 text-blue-700' : 'text-gray-600 hover:bg-gray-100 hover:text-gray-900'} ${collapsed ? 'justify-center' : ''}`}><span className="flex-shrink-0 w-5 h-5">{icon}</span>{!collapsed && <span className="flex-1 truncate">{label}</span>}{!collapsed && badge !== undefined && badge > 0 && <span className="bg-red-500 text-white text-xs rounded-full px-1.5 py-0.5 min-w-[1.25rem] text-center">{badge}</span>}</NavLink>;
}
