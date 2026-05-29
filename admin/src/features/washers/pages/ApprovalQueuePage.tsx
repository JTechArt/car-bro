import { useState } from 'react';
import { useWashers } from '../hooks/useWashers';
import { useWorkerActions } from '../hooks/useApproveWorker';
import { WasherStatusBadge } from '../components/WasherStatusBadge';
import { Button } from '@/components/ui/Button';
import { Modal } from '@/components/ui/Modal';
import { Spinner } from '@/components/ui/Spinner';
import { EmptyState } from '@/components/ui/EmptyState';

export function ApprovalQueuePage() {
  const { data, isLoading } = useWashers({ status: 'PENDING_APPROVAL' });
  const { approve, reject } = useWorkerActions();
  const [rejectModal, setRejectModal] = useState<{ workerId: string; name: string } | null>(null);
  const [rejectNote, setRejectNote] = useState('');

  const pending = data?.data ?? [];

  return (
    <div className="p-6 space-y-5 max-w-5xl mx-auto">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Approval Queue</h1>
        <span className="text-sm text-gray-500">{pending.length} pending</span>
      </div>
      {isLoading ? (
        <div className="flex justify-center py-12"><Spinner /></div>
      ) : pending.length === 0 ? (
        <EmptyState message="No pending approvals" icon="✅" description="All applications have been reviewed." />
      ) : (
        <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>{['Name','Phone','Status','ID Photo','Actions'].map(h => <th key={h} className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">{h}</th>)}</tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-100">
              {pending.map(w => (
                <tr key={w.id}>
                  <td className="px-4 py-3 text-sm font-medium text-gray-900">{w.name}</td>
                  <td className="px-4 py-3 text-sm text-gray-600">{w.phone}</td>
                  <td className="px-4 py-3"><WasherStatusBadge status={w.status} /></td>
                  <td className="px-4 py-3">
                    {w.idPhotoUrl ? <a href={w.idPhotoUrl} target="_blank" rel="noopener noreferrer" className="text-blue-600 text-sm hover:underline">View Photo</a> : <span className="text-gray-400 text-sm">No photo</span>}
                  </td>
                  <td className="px-4 py-3">
                    <div className="flex gap-2">
                      <Button size="sm" onClick={() => approve.mutate(w.id)} loading={approve.isPending}>Approve</Button>
                      <Button size="sm" variant="danger" onClick={() => { setRejectModal({ workerId: w.id, name: w.name }); setRejectNote(''); }}>Reject</Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Modal open={!!rejectModal} onClose={() => setRejectModal(null)} title={`Reject ${rejectModal?.name}`}>
        <div className="space-y-4">
          <label className="block text-sm font-medium text-gray-700">Rejection reason (optional)</label>
          <textarea value={rejectNote} onChange={e => setRejectNote(e.target.value)} rows={3} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="Explain why the application is rejected..." />
          <div className="flex justify-end gap-3">
            <Button variant="secondary" onClick={() => setRejectModal(null)}>Cancel</Button>
            <Button variant="danger" onClick={() => { if (rejectModal) { reject.mutate({ id: rejectModal.workerId, note: rejectNote }); setRejectModal(null); } }} loading={reject.isPending}>Confirm Rejection</Button>
          </div>
        </div>
      </Modal>
    </div>
  );
}
