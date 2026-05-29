import { Badge } from '@/components/ui/Badge';
import type { WorkerStatus } from '@/types';

const variantMap: Record<WorkerStatus, 'green' | 'red' | 'yellow' | 'gray' | 'blue'> = {
  ACTIVE: 'green',
  SUSPENDED: 'red',
  PENDING_APPROVAL: 'yellow',
  REJECTED: 'gray',
  OFFLINE: 'blue',
};

export function WasherStatusBadge({ status }: { status: WorkerStatus }) {
  return <Badge variant={variantMap[status] ?? 'gray'}>{status.replace('_', ' ')}</Badge>;
}
