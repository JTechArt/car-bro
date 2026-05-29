import { useState } from 'react';
import { useServices, useToggleService } from '../hooks/useServices';
import { ServiceFormModal } from '../components/ServiceFormModal';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Spinner } from '@/components/ui/Spinner';
import { EmptyState } from '@/components/ui/EmptyState';

export function ServicesPage() {
  const { data: services = [], isLoading } = useServices();
  const toggle = useToggleService();
  const [showCreate, setShowCreate] = useState(false);

  return (
    <div className="p-6 space-y-5 max-w-5xl mx-auto">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Services</h1>
        <Button size="sm" onClick={() => setShowCreate(true)}>+ Add Service</Button>
      </div>
      {isLoading ? (
        <div className="flex justify-center py-12"><Spinner /></div>
      ) : services.length === 0 ? (
        <EmptyState message="No services configured" icon="🔧" />
      ) : (
        <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                {['Name', 'Type', 'Price (AMD)', 'Duration', 'Active'].map(h => (
                  <th key={h} className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">{h}</th>
                ))}
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-100">
              {services.map(s => (
                <tr key={s.id}>
                  <td className="px-4 py-3 text-sm font-medium text-gray-900">{s.name}</td>
                  <td className="px-4 py-3">
                    <Badge variant={s.type === 'ADDON' ? 'orange' : 'blue'}>{s.type}</Badge>
                  </td>
                  <td className="px-4 py-3 text-sm text-gray-900">{s.price.toLocaleString()}</td>
                  <td className="px-4 py-3 text-sm text-gray-600">{s.durationMinutes} min</td>
                  <td className="px-4 py-3">
                    <button
                      onClick={() => toggle.mutate({ id: s.id, active: !s.active })}
                      className={`relative inline-flex h-5 w-9 items-center rounded-full transition-colors ${s.active ? 'bg-blue-600' : 'bg-gray-300'}`}
                    >
                      <span className={`inline-block h-3 w-3 transform rounded-full bg-white transition-transform ${s.active ? 'translate-x-5' : 'translate-x-1'}`} />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <ServiceFormModal open={showCreate} onClose={() => setShowCreate(false)} />
    </div>
  );
}
