import { Modal } from './Modal';
import { Button } from './Button';
interface ConfirmDialogProps { open: boolean; onClose: () => void; onConfirm: () => void; title?: string; message: string; confirmLabel?: string; confirmVariant?: 'primary' | 'danger'; loading?: boolean; }
export function ConfirmDialog({ open, onClose, onConfirm, title = 'Confirm', message, confirmLabel = 'Confirm', confirmVariant = 'primary', loading = false }: ConfirmDialogProps) {
  return <Modal open={open} onClose={onClose} title={title}><p className="text-gray-700 mb-6">{message}</p><div className="flex justify-end gap-3"><Button variant="secondary" onClick={onClose} disabled={loading}>Cancel</Button><Button variant={confirmVariant} onClick={onConfirm} loading={loading}>{confirmLabel}</Button></div></Modal>;
}
