interface EmptyStateProps { icon?: string; message: string; description?: string; }
export function EmptyState({ icon = '📭', message, description }: EmptyStateProps) {
  return <div className="flex flex-col items-center justify-center py-16 text-center"><div className="text-4xl mb-4">{icon}</div><p className="text-gray-600 font-medium">{message}</p>{description && <p className="text-gray-400 text-sm mt-1">{description}</p>}</div>;
}
