import { useState } from 'react';
import { Button } from '@/components/ui/Button';

interface ResolutionFormProps {
  onResolve: (resolution: string, adminNote: string) => void;
  loading: boolean;
}

export function ResolutionForm({ onResolve, loading }: ResolutionFormProps) {
  const [note, setNote] = useState('');

  const handleResolve = (resolution: string) => {
    if (!note.trim()) return;
    onResolve(resolution, note);
  };

  return (
    <div className="space-y-4">
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Admin Note <span className="text-red-500">*</span></label>
        <textarea value={note} onChange={e => setNote(e.target.value)} rows={3} className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="Admin note is required before resolving..." />
        {!note.trim() && <p className="text-xs text-gray-400 mt-1">Please provide an admin note before resolving</p>}
      </div>
      <div className="flex flex-wrap gap-2">
        <Button size="sm" onClick={() => handleResolve('RESOLVED_CLIENT_FAVOR')} disabled={!note.trim()} loading={loading}>✅ Client Favor</Button>
        <Button size="sm" variant="secondary" onClick={() => handleResolve('RESOLVED_WORKER_FAVOR')} disabled={!note.trim()} loading={loading}>👤 Worker Favor</Button>
        <Button size="sm" variant="ghost" onClick={() => handleResolve('ESCALATED')} disabled={!note.trim()} loading={loading}>📋 Escalate</Button>
      </div>
    </div>
  );
}
