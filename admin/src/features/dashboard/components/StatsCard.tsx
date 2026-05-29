type ColorVariant = 'blue' | 'green' | 'purple' | 'orange' | 'red';

interface StatsCardProps { title: string; value: string | number; icon: string; color?: ColorVariant; }

const colorMap: Record<ColorVariant, { bg: string; icon: string; text: string }> = {
  blue:   { bg: 'bg-blue-50',   icon: 'bg-blue-100 text-blue-700',     text: 'text-blue-700'   },
  green:  { bg: 'bg-green-50',  icon: 'bg-green-100 text-green-700',   text: 'text-green-700'  },
  purple: { bg: 'bg-purple-50', icon: 'bg-purple-100 text-purple-700', text: 'text-purple-700' },
  orange: { bg: 'bg-orange-50', icon: 'bg-orange-100 text-orange-700', text: 'text-orange-700' },
  red:    { bg: 'bg-red-50',    icon: 'bg-red-100 text-red-700',       text: 'text-red-700'    },
};

export function StatsCard({ title, value, icon, color = 'blue' }: StatsCardProps) {
  const c = colorMap[color];
  return (
    <div className={`${c.bg} rounded-xl p-5 flex items-center gap-4`}>
      <div className={`${c.icon} w-12 h-12 rounded-xl flex items-center justify-center text-2xl flex-shrink-0`}>{icon}</div>
      <div>
        <p className="text-xs font-medium text-gray-500 uppercase tracking-wide">{title}</p>
        <p className={`text-2xl font-bold mt-0.5 ${c.text}`}>{value}</p>
      </div>
    </div>
  );
}
