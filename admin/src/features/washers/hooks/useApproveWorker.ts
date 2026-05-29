import { useMutation, useQueryClient } from '@tanstack/react-query';
import { approveWorker, rejectWorker, suspendWorker, reactivateWorker, clearStrikes } from '../api/washerApi';
import { useToast } from '@/hooks/useToast';

export function useWorkerActions() {
  const qc = useQueryClient();
  const toast = useToast();

  const invalidate = () => qc.invalidateQueries({ queryKey: ['workers'] });

  const approve = useMutation({
    mutationFn: approveWorker,
    onSuccess: () => { toast.success('Worker approved'); invalidate(); },
    onError: () => toast.error('Failed to approve worker'),
  });

  const reject = useMutation({
    mutationFn: ({ id, note }: { id: string; note: string }) => rejectWorker(id, note),
    onSuccess: () => { toast.success('Worker rejected'); invalidate(); },
    onError: () => toast.error('Failed to reject worker'),
  });

  const suspend = useMutation({
    mutationFn: suspendWorker,
    onSuccess: () => { toast.success('Worker suspended'); invalidate(); },
    onError: () => toast.error('Failed to suspend worker'),
  });

  const reactivate = useMutation({
    mutationFn: reactivateWorker,
    onSuccess: () => { toast.success('Worker reactivated'); invalidate(); },
    onError: () => toast.error('Failed to reactivate worker'),
  });

  const strikes = useMutation({
    mutationFn: clearStrikes,
    onSuccess: () => { toast.success('Strikes cleared'); invalidate(); },
    onError: () => toast.error('Failed to clear strikes'),
  });

  return { approve, reject, suspend, reactivate, strikes };
}
