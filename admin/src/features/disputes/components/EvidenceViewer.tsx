import { useState } from 'react';
import { Modal } from '@/components/ui/Modal';

export function EvidenceViewer({ urls }: { urls: string[] }) {
  const [selected, setSelected] = useState<string | null>(null);
  if (!urls.length) return <p className="text-gray-400 text-sm italic">No evidence uploaded</p>;
  return (
    <>
      <div className="flex flex-wrap gap-3">
        {urls.map((url, i) => (
          <button key={i} onClick={() => setSelected(url)} className="w-24 h-24 bg-gray-100 border border-gray-200 rounded-lg hover:border-blue-400 flex items-center justify-center overflow-hidden transition-colors">
            {url.includes('video') || url.endsWith('.mp4') ? <span className="text-3xl">🎥</span> : <img src={url} alt={`Evidence ${i+1}`} className="w-full h-full object-cover" onError={e => { (e.target as HTMLImageElement).style.display='none'; }} />}
          </button>
        ))}
      </div>
      <Modal open={!!selected} onClose={() => setSelected(null)} title="Evidence" className="max-w-2xl">
        {selected && (selected.includes('video') || selected.endsWith('.mp4') ? <video src={selected} controls className="w-full rounded-lg" /> : <img src={selected} alt="Evidence" className="w-full rounded-lg" />)}
      </Modal>
    </>
  );
}
