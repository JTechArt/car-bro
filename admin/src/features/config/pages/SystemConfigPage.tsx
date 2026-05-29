import { useEffect } from 'react';
import { useConfig, useUpdateConfig } from '../hooks/useConfig';
import { ConfigTable } from '../components/ConfigTable';
import { Spinner } from '@/components/ui/Spinner';

export function SystemConfigPage() {
  const { data: configs = [], isLoading } = useConfig();
  const updateConfig = useUpdateConfig();

  useEffect(() => { document.title = 'System Config — Car-bro Admin'; }, []);

  return (
    <div className="p-6 space-y-5 max-w-4xl mx-auto">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">System Config</h1>
        <p className="text-gray-500 text-sm mt-1">Operational parameters — changes take effect immediately without a deployment.</p>
      </div>
      {isLoading ? <div className="flex justify-center py-12"><Spinner /></div> : (
        <div className="bg-white rounded-xl border border-gray-200 overflow-hidden">
          <ConfigTable configs={configs} onUpdate={updateConfig} />
        </div>
      )}
    </div>
  );
}
