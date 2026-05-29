import { describe, it, expect, vi } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ConfigTable } from '../../../features/config/components/ConfigTable';
import type { SystemConfig } from '../../../types';

const configs: SystemConfig[] = [
  { key: 'auto_offline_threshold', value: '2', description: 'Missed requests before auto-offline' },
  { key: 'payout_percentage', value: '80', description: 'Worker payout %' },
];

function renderTable() {
  const qc = new QueryClient({ defaultOptions: { mutations: { retry: false } } });
  return render(<QueryClientProvider client={qc}><ConfigTable configs={configs} onUpdate={vi.fn()} /></QueryClientProvider>);
}

describe('ConfigTable', () => {
  it('renders config rows', () => {
    renderTable();
    expect(screen.getByText('auto_offline_threshold')).toBeInTheDocument();
    expect(screen.getByText('payout_percentage')).toBeInTheDocument();
  });

  it('shows input when Edit is clicked', async () => {
    const user = userEvent.setup();
    renderTable();
    const editButtons = screen.getAllByRole('button', { name: /edit/i });
    await user.click(editButtons[0]);
    await waitFor(() => {
      expect(screen.getByDisplayValue('2')).toBeInTheDocument();
    });
  });

  it('calls onUpdate with key and new value on Save', async () => {
    const onUpdate = vi.fn().mockResolvedValue(undefined);
    const user = userEvent.setup();
    const qc = new QueryClient();
    render(<QueryClientProvider client={qc}><ConfigTable configs={configs} onUpdate={onUpdate} /></QueryClientProvider>);
    const editButtons = screen.getAllByRole('button', { name: /edit/i });
    await user.click(editButtons[0]);
    const input = screen.getByDisplayValue('2');
    await user.clear(input);
    await user.type(input, '3');
    await user.click(screen.getByRole('button', { name: /save/i }));
    await waitFor(() => { expect(onUpdate).toHaveBeenCalledWith('auto_offline_threshold', '3'); });
  });
});
