import { useParams, useNavigate } from 'react-router-dom';
import { useDisputeDetail } from '../hooks/useDisputeDetail';
import { resolveDispute } from '../api/disputeApi';
import { useQueryClient } from '@tanstack/react-query';
import { useToast } from '@/hooks/useToast';
import { DisputeStatusBadge } from '../components/DisputeStatusBadge';
import { EvidenceViewer } from '../components/EvidenceViewer';
import { ResolutionForm } from '../components/ResolutionForm';
import { Spinner } from '@/components/ui/Spinner';
import { useState } from 'react';

export function DisputeDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const qc = useQueryClient();
  const toast = useToast();
  const { data: dispute, isLoading } = useDisputeDetail(id!);
  const [loading, setLoading] = useState(false);

  if (isLoading) return <div className="flex justify-center py-24"><Spinner size="lg" /></div>;
  if (!dispute) return <div className="p-6 text-gray-500">Dispute not found.</div>;

  const handleResolve = async (resolution: string, adminNote: string) => {
    setLoading(true);
    try {
      await resolveDispute(id!, resolution, adminNote);
      qc.invalidateQueries({ queryKey: ['disputes'] });
      toast.success('Dispute resolved');
      navigate('/disputes');
    } catch { toast.error('Failed to resolve dispute'); }
    finally { setLoading(false); }
  };

  return (
    <div className="p-6 max-w-4xl mx-auto space-y-6">
      <button onClick={() => navigate('/disputes')} className="text-sm text-blue-600 hover:underline">← All Disputes</button>

      <div className="bg-white rounded-xl border border-gray-200 p-6">
        <div className="flex items-center justify-between mb-4">
          <h1 className="text-xl font-bold text-gray-900">Dispute #{id?.slice(-6)}</h1>
          <DisputeStatusBadge status={dispute.status} />
        </div>
        <div className="grid grid-cols-2 md:grid-cols-3 gap-4">
          <div><p className="text-xs text-gray-500 uppercase">Client</p><p className="text-sm font-medium text-gray-900">{dispute.clientName}</p></div>
          <div><p className="text-xs text-gray-500 uppercase">Worker</p><p className="text-sm font-medium text-gray-900">{dispute.workerName}</p></div>
          <div><p className="text-xs text-gray-500 uppercase">Reason</p><p className="text-sm font-medium text-gray-900">{dispute.reason.replace('_', ' ')}</p></div>
          <div><p className="text-xs text-gray-500 uppercase">Filed</p><p className="text-sm font-medium text-gray-900">{new Date(dispute.createdAt).toLocaleDateString()}</p></div>
        </div>
      </div>

      <div className="bg-white rounded-xl border border-gray-200 p-6">
        <h2 className="font-semibold text-gray-900 mb-4">Evidence</h2>
        <EvidenceViewer urls={dispute.evidence} />
      </div>

      {dispute.status === 'OPEN' || dispute.status === 'ESCALATED' ? (
        <div className="bg-white rounded-xl border border-gray-200 p-6">
          <h2 className="font-semibold text-gray-900 mb-4">Resolution</h2>
          <ResolutionForm onResolve={handleResolve} loading={loading} />
        </div>
      ) : (
        <div className="bg-green-50 rounded-xl border border-green-200 p-5">
          <p className="text-sm text-green-800 font-medium">✅ Resolved</p>
          {dispute.adminNote && <p className="text-sm text-green-700 mt-1">{dispute.adminNote}</p>}
        </div>
      )}
    </div>
  );
}
