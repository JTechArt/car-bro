import { describe, it, expect } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { PayoutsPage } from '../../../features/payouts/pages/PayoutsPage';

function renderPage() {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(<QueryClientProvider client={qc}><MemoryRouter><PayoutsPage /></MemoryRouter></QueryClientProvider>);
}

describe('PayoutsPage', () => {
  it('renders payout list', async () => {
    renderPage();
    await waitFor(() => { expect(screen.getByText(/payouts/i)).toBeInTheDocument(); });
  });
});
