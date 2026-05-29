import { Badge } from '@/components/ui/Badge';
import type { OrderStatus } from '@/types';

const variantMap: Record<OrderStatus, 'green' | 'blue' | 'yellow' | 'red' | 'gray' | 'purple' | 'orange'> = {
  COMPLETED: 'green', PLACED: 'blue', ASSIGNED: 'purple',
  EN_ROUTE: 'purple', IN_PROGRESS: 'orange', CANCELLED: 'gray', DISPUTED: 'red',
};

export function OrderStatusBadge({ status }: { status: OrderStatus }) {
  return <Badge variant={variantMap[status] ?? 'gray'}>{status.replace('_', ' ')}</Badge>;
}
