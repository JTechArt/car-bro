interface Tab { key: string; label: string; badge?: number; }
interface TabsProps { tabs: Tab[]; active: string; onChange: (key: string) => void; }
export function Tabs({ tabs, active, onChange }: TabsProps) {
  return <div className="flex border-b border-gray-200 gap-1">{tabs.map((tab) => <button key={tab.key} onClick={() => onChange(tab.key)} className={`px-4 py-2.5 text-sm font-medium border-b-2 transition-colors ${active === tab.key ? 'border-blue-600 text-blue-700' : 'border-transparent text-gray-500 hover:text-gray-700'}`}>{tab.label}{tab.badge !== undefined && tab.badge > 0 && <span className="ml-2 bg-red-500 text-white text-xs rounded-full px-1.5 py-0.5">{tab.badge}</span>}</button>)}</div>;
}
