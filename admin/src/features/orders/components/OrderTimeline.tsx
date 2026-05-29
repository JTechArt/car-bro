import type { OrderTimelineStep } from '@/types';

export function OrderTimeline({ steps }: { steps: OrderTimelineStep[] }) {
  if (!steps.length) return <p className="text-gray-400 text-sm">No timeline data</p>;
  return (
    <ol className="relative border-l border-gray-200 space-y-4 ml-3">
      {steps.map((step, i) => (
        <li key={i} className="ml-6">
          <span className="absolute flex items-center justify-center w-5 h-5 bg-blue-100 rounded-full -left-2.5 ring-4 ring-white text-blue-700 text-xs font-bold">{i + 1}</span>
          <p className="text-sm font-medium text-gray-900">{step.label}</p>
          <p className="text-xs text-gray-500">{new Date(step.timestamp).toLocaleString()}</p>
        </li>
      ))}
    </ol>
  );
}
