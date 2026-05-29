import { useNavigate } from 'react-router-dom';

interface AlertCardProps { testId?: string; label: string; value: number; to: string; icon: string; }

export function AlertCard({ testId, label, value, to, icon }: AlertCardProps) {
  const navigate = useNavigate();
  if (value === 0) return null;
  return (
    <button data-testid={testId} onClick={() => navigate(to)}
      className="flex items-center gap-3 bg-amber-50 border border-amber-200 rounded-xl px-5 py-3 hover:bg-amber-100 transition-colors w-full text-left">
      <span className="text-xl">{icon}</span>
      <span className="text-sm font-medium text-amber-800">{value} {label}</span>
      <span className="ml-auto text-amber-600 text-xs">View →</span>
    </button>
  );
}
