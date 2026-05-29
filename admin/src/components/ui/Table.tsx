import React from 'react';
interface Column<T> { key: string; header: string; render?: (row: T) => React.ReactNode; className?: string; }
interface TableProps<T> { columns: Column<T>[]; data: T[]; onRowClick?: (row: T) => void; keyExtractor: (row: T) => string; emptyMessage?: string; }
export function Table<T>({ columns, data, onRowClick, keyExtractor, emptyMessage = 'No data' }: TableProps<T>) {
  if (data.length === 0) return <div className="text-center py-12 text-gray-500">{emptyMessage}</div>;
  return (
    <div className="overflow-x-auto"><table className="min-w-full divide-y divide-gray-200"><thead className="bg-gray-50"><tr>{columns.map((col) => <th key={col.key} className={`px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider ${col.className ?? ''}`}>{col.header}</th>)}</tr></thead><tbody className="bg-white divide-y divide-gray-100">{data.map((row) => <tr key={keyExtractor(row)} onClick={() => onRowClick?.(row)} className={onRowClick ? 'cursor-pointer hover:bg-gray-50' : ''}>{columns.map((col) => <td key={col.key} className={`px-4 py-3 text-sm text-gray-900 ${col.className ?? ''}`}>{col.render ? col.render(row) : String((row as Record<string, unknown>)[col.key] ?? '')}</td>)}</tr>)}</tbody></table></div>
  );
}
