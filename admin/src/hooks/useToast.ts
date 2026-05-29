import { useUiStore } from '@/store/uiStore';

export function useToast() {
  const addToast = useUiStore((s) => s.addToast);
  return {
    success: (message: string) => addToast({ message, type: 'success' }),
    error: (message: string) => addToast({ message, type: 'error' }),
    info: (message: string) => addToast({ message, type: 'info' }),
    warning: (message: string) => addToast({ message, type: 'warning' }),
  };
}
