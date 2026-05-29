import { useParams, useNavigate } from 'react-router-dom';
import { useState } from 'react';
import { useOrderDetail } from '../hooks/useOrderDetail';
import { useQueryClient } from '@tanstack/react-query';
import { useToast } from '@/hooks/useToast';
import { forceCancelOrder, issueRefund, reassignWorker } from '../api/orderApi';
import { OrderStatusBadge } from '../components/OrderStatusBadge';
import { OrderTimeline } from '../components/OrderTimeline';
import { EvidenceGallery } from '../components/EvidenceGallery';
import { Button } from '@/components/ui/Button';
import { Modal } from '@/components/ui/Modal';
import { ConfirmDialog } from '@/components/ui/ConfirmDialog';
import { Spinner } from '@/components/ui/Spinner';

export function OrderDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const qc = useQueryClient();
  const toast = useToast();
  const { data: order, isLoading } = useOrderDetail(id!);
  const [cancelModal, setCancelModal] = useState(false);
  const [refundModal, setRefundModal] = useState(false);
  const [reassignModal, setReassignModal] = useState(false);
  const [newWorkerId, setNewWorkerId] = useState('');
  const [cancelReason, setCancelReason] = useState('');
  const [loading, setLoading] = useState(false);

  if (isLoading) return <div className="flex justify-center py-24"><Spinner size="lg" /></div>;
  if (!order) return <div className="p-6 text-gray-500">Order not found.</div>;

  const invalidate = () => qc.invalidateQueries({ queryKey: ['orders', id] });

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6">
      <button onClick={() => navigate('/orders')} className="text-sm text-blue-600 hover:underline">← All Orders</button>

      <div className="bg-white rounded-xl border border-gray-200 p-6">
        <div className="flex items-start justify-between">
          <div>
            <h1 className="text-xl font-bold text-gray-900">Order #{id?.slice(-6)}</h1>
            <div className="mt-1"><OrderStatusBadge status={order.status} /></div>
          </div>
          <div className="text-right">
            <p className="text-2xl font-bold text-gray-900">{order.amount.toLocaleString()} AMD</p>
          </div>
        </div>

        <div className="grid grid-cols-2 md:grid-cols-3 gap-4 mt-6">
          <div><p className="text-xs text-gray-500 uppercase tracking-wide">Client</p><p className="text-sm font-medium text-gray-900 mt-0.5">{order.clientName}</p></div>
          <div><p className="text-xs text-gray-500 uppercase tracking-wide">Worker</p><p className="text-sm font-medium text-gray-900 mt-0.5">{order.workerName}</p></div>
          <div><p className="text-xs text-gray-500 uppercase tracking-wide">Service</p><p className="text-sm font-medium text-gray-900 mt-0.5">{order.service}</p></div>
          <div><p className="text-xs text-gray-500 uppercase tracking-wide">Mode</p><p className="text-sm font-medium text-gray-900 mt-0.5">{order.assignmentMode}</p></div>
          <div><p className="text-xs text-gray-500 uppercase tracking-wide">Date</p><p className="text-sm font-medium text-gray-900 mt-0.5">{new Date(order.createdAt).toLocaleString()}</p></div>
        </div>

        <div className="flex gap-2 mt-6">
          {order.status !== 'COMPLETED' && order.status !== 'CANCELLED' && (
            <Button size="sm" variant="secondary" onClick={() => setReassignModal(true)}>Reassign Worker</Button>
          )}
          {order.status !== 'COMPLETED' && order.status !== 'CANCELLED' && (
            <Button size="sm" variant="danger" onClick={() => setCancelModal(true)}>Force Cancel</Button>
          )}
          <Button size="sm" variant="secondary" onClick={() => setRefundModal(true)}>Issue Refund</Button>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div className="bg-white rounded-xl border border-gray-200 p-5">
          <h2 className="font-semibold text-gray-900 mb-4">Order Timeline</h2>
          <OrderTimeline steps={order.timeline} />
        </div>
        <div className="bg-white rounded-xl border border-gray-200 p-5">
          <h2 className="font-semibold text-gray-900 mb-4">Completion Evidence</h2>
          <EvidenceGallery urls={order.evidence} />
        </div>
      </div>

      {/* Cancel modal */}
      <Modal open={cancelModal} onClose={() => setCancelModal(false)} title="Force Cancel Order">
        <div className="space-y-4">
          <textarea value={cancelReason} onChange={e => setCancelReason(e.target.value)} rows={3} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm" placeholder="Cancellation reason..." />
          <div className="flex justify-end gap-3">
            <Button variant="secondary" onClick={() => setCancelModal(false)}>Cancel</Button>
            <Button variant="danger" loading={loading} onClick={async () => { setLoading(true); await forceCancelOrder(id!, cancelReason); invalidate(); toast.success('Order cancelled'); setCancelModal(false); setLoading(false); }}>Confirm Cancel</Button>
          </div>
        </div>
      </Modal>

      {/* Refund modal */}
      <ConfirmDialog open={refundModal} onClose={() => setRefundModal(false)} onConfirm={async () => { setLoading(true); await issueRefund(id!); invalidate(); toast.success('Refund issued'); setRefundModal(false); setLoading(false); }} title="Issue Refund" message="Are you sure you want to issue a full refund for this order?" confirmLabel="Issue Refund" loading={loading} />

      {/* Reassign modal */}
      <Modal open={reassignModal} onClose={() => setReassignModal(false)} title="Reassign Worker">
        <div className="space-y-4">
          <input value={newWorkerId} onChange={e => setNewWorkerId(e.target.value)} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm" placeholder="New worker ID..." />
          <div className="flex justify-end gap-3">
            <Button variant="secondary" onClick={() => setReassignModal(false)}>Cancel</Button>
            <Button loading={loading} onClick={async () => { setLoading(true); await reassignWorker(id!, newWorkerId); invalidate(); toast.success('Worker reassigned'); setReassignModal(false); setLoading(false); }}>Reassign</Button>
          </div>
        </div>
      </Modal>
    </div>
  );
}
