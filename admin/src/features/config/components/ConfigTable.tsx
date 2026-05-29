import { useState } from 'react';
import { Button } from '@/components/ui/Button';
import type { SystemConfig } from '@/types';

interface ConfigTableProps {
  configs: SystemConfig[];
  onUpdate: (key: string, value: string) => Promise<void>;
}

export function ConfigTable({ configs, onUpdate }: ConfigTableProps) {
  const [editing, setEditing] = useState<{ key: string; value: string } | null>(null);
  const [loading, setLoading] = useState(false);

  const handleSave = async () => {
    if (!editing) return;
    setLoading(true);
    try { await onUpdate(editing.key, editing.value); setEditing(null); }
    finally { setLoading(false); }
  };

  return (
    <div className="overflow-x-auto">
      <table className="min-w-full divide-y divide-gray-200">
        <thead className="bg-gray-50">
          <tr>{['Key','Description','Value','Actions'].map(h => <th key={h} className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">{h}</th>)}</tr>
        </thead>
        <tbody className="bg-white divide-y divide-gray-100">
          {configs.map(cfg => (
            <tr key={cfg.key}>
              <td className="px-4 py-3 text-sm font-mono text-gray-700">{cfg.key}</td>
              <td className="px-4 py-3 text-sm text-gray-500">{cfg.description}</td>
              <td className="px-4 py-3">
                {editing?.key === cfg.key ? (
                  <input value={editing.value} onChange={e => setEditing({ key: cfg.key, value: e.target.value })}
                    className="border border-gray-300 rounded-lg px-3 py-1.5 text-sm w-28 focus:outline-none focus:ring-2 focus:ring-blue-500" />
                ) : (
                  <span className="text-sm font-medium text-gray-900">{cfg.value}</span>
                )}
              </td>
              <td className="px-4 py-3">
                {editing?.key === cfg.key ? (
                  <div className="flex gap-2">
                    <Button size="sm" onClick={handleSave} loading={loading}>Save</Button>
                    <Button size="sm" variant="ghost" onClick={() => setEditing(null)}>Cancel</Button>
                  </div>
                ) : (
                  <Button size="sm" variant="secondary" onClick={() => setEditing({ key: cfg.key, value: cfg.value })}>Edit</Button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
