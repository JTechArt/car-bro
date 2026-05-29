import { describe, it, expect, vi } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ServiceFormModal } from '../../../features/services/components/ServiceFormModal';

function renderModal(open = true) {
  const qc = new QueryClient({ defaultOptions: { mutations: { retry: false } } });
  return render(<QueryClientProvider client={qc}><ServiceFormModal open={open} onClose={vi.fn()} /></QueryClientProvider>);
}

describe('ServiceFormModal', () => {
  it('shows validation error when name is empty', async () => {
    const user = userEvent.setup();
    renderModal();
    await user.click(screen.getByRole('button', { name: /create service/i }));
    await waitFor(() => { expect(screen.getByText(/name is required/i)).toBeInTheDocument(); });
  });
});
