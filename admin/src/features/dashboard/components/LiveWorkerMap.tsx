import type { Worker } from '@/types';

export function LiveWorkerMap({ workers = [] }: { workers?: Worker[] }) {
  const online = workers.filter(w => w.status === 'ACTIVE');
  const offline = workers.filter(w => w.status !== 'ACTIVE');
  return (
    <div className="bg-gray-900 rounded-xl p-4 min-h-40 relative overflow-hidden">
      <p className="text-xs text-gray-400 mb-3 uppercase tracking-wide">Live Worker Map</p>
      <div className="grid grid-cols-10 gap-1">
        {online.map(w => <div key={w.id} title={w.name} className="w-3 h-3 bg-green-400 rounded-full" />)}
        {offline.map(w => <div key={w.id} title={w.name} className="w-3 h-3 bg-gray-600 rounded-full" />)}
        {workers.length === 0 && <p className="col-span-10 text-gray-500 text-sm">No worker data</p>}
      </div>
      <div className="absolute bottom-3 right-3 flex items-center gap-3 text-xs text-gray-400">
        <span className="flex items-center gap-1"><span className="w-2 h-2 bg-green-400 rounded-full inline-block" /> Online ({online.length})</span>
        <span className="flex items-center gap-1"><span className="w-2 h-2 bg-gray-600 rounded-full inline-block" /> Offline ({offline.length})</span>
      </div>
    </div>
  );
}
