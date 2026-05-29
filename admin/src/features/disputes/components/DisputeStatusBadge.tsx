import { Badge } from '@/components/ui/Badge';
import type { DisputeStatus } from '@/types';

const variantMap: Record<DisputeStatus, 'orange' | 'yellow' | 'green'> = {
  OPEN: 'orange', ESCALATED: 'yellow', RESOLVED: 'green',
};

export function DisputeStatusBadge({ status }: { status: DisputeStatus }) {
  return <Badge variant={variantMap[status] ?? 'gray'}>{status}</Badge>;
}
