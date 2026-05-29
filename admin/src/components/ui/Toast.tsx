import { useEffect } from 'react';
import { useUiStore } from '@/store/uiStore';

export function ToastContainer() {
  const { toasts, removeToast } = useUiStore();
  return (
    <div className="fixed bottom-4 right-4 z-50 flex flex-col gap-2">
      {toasts.map((toast) => <ToastItem key={toast.id} {...toast} onRemove={removeToast} />)}
    </div>
  );
}

function ToastItem({ id, message, type, onRemove }: { id: string; message: string; type: string; onRemove: (id: string) => void }) {
  useEffect(() => {
    const t = setTimeout(() => onRemove(id), 4000);
    return () => clearTimeout(t);
  }, [id, onRemove]);
  const colors: Record<string, string> = { success: 'bg-green-600', error: 'bg-red-600', info: 'bg-blue-600', warning: 'bg-yellow-500' };
  return (
    <div className={`${colors[type] ?? 'bg-gray-800'} text-white px-4 py-3 rounded-lg shadow-lg flex items-center gap-3 min-w-64`}>
      <span className="flex-1 text-sm">{message}</span>
      <button onClick={() => onRemove(id)} className="text-white/70 hover:text-white text-lg leading-none">&times;</button>
    </div>
  );
}
