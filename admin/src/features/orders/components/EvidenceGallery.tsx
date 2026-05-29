import { useState } from 'react';
import { Modal } from '@/components/ui/Modal';

export function EvidenceGallery({ urls }: { urls: string[] }) {
  const [selected, setSelected] = useState<string | null>(null);
  if (!urls.length) return <p className="text-gray-400 text-sm">No evidence uploaded</p>;
  return (
    <>
      <div className="flex flex-wrap gap-3">
        {urls.map((url, i) => (
          <button key={i} onClick={() => setSelected(url)} className="w-20 h-20 bg-gray-100 rounded-lg border border-gray-200 hover:border-blue-400 overflow-hidden flex items-center justify-center text-2xl transition-colors">
            {url.endsWith('.mp4') || url.includes('video') ? '🎥' : <img src={url} alt={`Evidence ${i + 1}`} className="w-full h-full object-cover" onError={e => { (e.target as HTMLImageElement).style.display = 'none'; }} />}
          </button>
        ))}
      </div>
      <Modal open={!!selected} onClose={() => setSelected(null)} title="Evidence">
        {selected && (url => url.endsWith('.mp4') || url.includes('video') ? <video src={url} controls className="w-full rounded-lg" /> : <img src={url} alt="Evidence" className="w-full rounded-lg" />)(selected)}
      </Modal>
    </>
  );
}
