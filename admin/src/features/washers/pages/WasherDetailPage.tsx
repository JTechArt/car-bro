import { useParams, useNavigate } from 'react-router-dom';
import { useState } from 'react';
import { useWasherDetail } from '../hooks/useWasherDetail';
import { useWorkerActions } from '../hooks/useApproveWorker';
import { updateEquipment } from '../api/washerApi';
import { WasherStatusBadge } from '../components/WasherStatusBadge';
import { Button } from '@/components/ui/Button';
import { ConfirmDialog } from '@/components/ui/ConfirmDialog';
import { Spinner } from '@/components/ui/Spinner';
import { useQueryClient } from '@tanstack/react-query';
import { useToast } from '@/hooks/useToast';

export function WasherDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const qc = useQueryClient();
  const toast = useToast();
  const { data: worker, isLoading } = useWasherDetail(id!);
  const { suspend, reactivate, strikes } = useWorkerActions();
  const [confirmSuspend, setConfirmSuspend] = useState(false);
  const [editEquipment, setEditEquipment] = useState(false);
  const [equipmentValue, setEquipmentValue] = useState('');

  if (isLoading) return <div className="flex justify-center py-24"><Spinner size="lg" /></div>;
  if (!worker) return <div className="p-6 text-gray-500">Worker not found.</div>;

  return (
    <div className="p-6 max-w-4xl mx-auto space-y-6">
      <button onClick={() => navigate('/washers')} className="text-sm text-blue-600 hover:underline">← All Washers</button>

      <div className="bg-white rounded-xl border border-gray-200 p-6">
        <div className="flex items-start justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-900">{worker.name}</h1>
            <p className="text-gray-500 text-sm mt-1">{worker.phone}</p>
            <div className="mt-2"><WasherStatusBadge status={worker.status} /></div>
          </div>
          <div className="flex gap-2">
            {worker.status === 'ACTIVE' && (
              <Button variant="danger" size="sm" onClick={() => setConfirmSuspend(true)}>Suspend</Button>
            )}
            {(worker.status === 'SUSPENDED' || worker.status === 'REJECTED') && (
              <Button size="sm" onClick={() => reactivate.mutate(worker.id)}>Reactivate</Button>
            )}
            {worker.strikes > 0 && (
              <Button variant="secondary" size="sm" onClick={() => strikes.mutate(worker.id)}>Clear Strikes</Button>
            )}
          </div>
        </div>

        <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mt-6">
          {[
            { label: 'Rating', value: `⭐ ${worker.rating.toFixed(1)}` },
            { label: 'Jobs', value: worker.jobsCompleted },
            { label: 'Strikes', value: worker.strikes },
            { label: 'Joined', value: new Date(worker.joinedAt).toLocaleDateString() },
          ].map(stat => (
            <div key={stat.label} className="bg-gray-50 rounded-lg p-3">
              <p className="text-xs text-gray-500 uppercase tracking-wide">{stat.label}</p>
              <p className="text-lg font-bold text-gray-900 mt-0.5">{stat.value}</p>
            </div>
          ))}
        </div>

        <div className="mt-5">
          <p className="text-sm font-medium text-gray-700 mb-2">Equipment</p>
          {editEquipment ? (
            <div className="flex gap-2">
              <input value={equipmentValue} onChange={e => setEquipmentValue(e.target.value)} className="flex-1 border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" />
              <Button size="sm" onClick={async () => { await updateEquipment(worker.id, equipmentValue); qc.invalidateQueries({ queryKey: ['workers', worker.id] }); toast.success('Equipment updated'); setEditEquipment(false); }}>Save</Button>
              <Button size="sm" variant="secondary" onClick={() => setEditEquipment(false)}>Cancel</Button>
            </div>
          ) : (
            <div className="flex items-center gap-3">
              <p className="text-sm text-gray-600">{worker.equipment ?? 'Not assigned'}</p>
              <button onClick={() => { setEquipmentValue(worker.equipment ?? ''); setEditEquipment(true); }} className="text-xs text-blue-600 hover:underline">Edit</button>
            </div>
          )}
        </div>
      </div>

      <ConfirmDialog open={confirmSuspend} onClose={() => setConfirmSuspend(false)} onConfirm={() => { suspend.mutate(worker.id); setConfirmSuspend(false); }} title="Suspend Worker" message={`Are you sure you want to suspend ${worker.name}? They will not be able to go online.`} confirmLabel="Suspend" confirmVariant="danger" loading={suspend.isPending} />
    </div>
  );
}
