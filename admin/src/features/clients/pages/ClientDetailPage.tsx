import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { getClientById, suspendClient, reactivateClient } from '../api/clientApi';
import { useToast } from '@/hooks/useToast';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Spinner } from '@/components/ui/Spinner';

export function ClientDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const qc = useQueryClient();
  const toast = useToast();
  const { data: client, isLoading } = useQuery({ queryKey: ['clients', id], queryFn: () => getClientById(id!), enabled: !!id });

  if (isLoading) return <div className="flex justify-center py-24"><Spinner size="lg" /></div>;
  if (!client) return <div className="p-6 text-gray-500">Client not found.</div>;

  return (
    <div className="p-6 max-w-3xl mx-auto space-y-6">
      <button onClick={() => navigate('/clients')} className="text-sm text-blue-600 hover:underline">← All Clients</button>
      <div className="bg-white rounded-xl border border-gray-200 p-6">
        <div className="flex items-start justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-900">{client.name}</h1>
            <p className="text-gray-500 text-sm mt-1">{client.phone}</p>
            <div className="mt-2"><Badge variant={client.status === 'ACTIVE' ? 'green' : 'red'}>{client.status}</Badge></div>
          </div>
          <div>
            {client.status === 'ACTIVE' ? (
              <Button variant="danger" size="sm" onClick={async () => { await suspendClient(id!); qc.invalidateQueries({ queryKey: ['clients', id] }); toast.success('Client suspended'); }}>Suspend</Button>
            ) : (
              <Button size="sm" onClick={async () => { await reactivateClient(id!); qc.invalidateQueries({ queryKey: ['clients', id] }); toast.success('Client reactivated'); }}>Reactivate</Button>
            )}
          </div>
        </div>
        <div className="grid grid-cols-3 gap-4 mt-6">
          {[{ label: 'Orders', value: client.ordersCount }, { label: 'Rating', value: `⭐ ${client.rating.toFixed(1)}` }, { label: 'Disputes Filed', value: client.disputesFiled }].map(s => (
            <div key={s.label} className="bg-gray-50 rounded-lg p-3"><p className="text-xs text-gray-500 uppercase">{s.label}</p><p className="text-lg font-bold text-gray-900 mt-0.5">{s.value}</p></div>
          ))}
        </div>
      </div>
    </div>
  );
}
