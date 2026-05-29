import { describe, it, expect } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { http, HttpResponse } from 'msw';
import { server } from '../../../mocks/server';
import { ClientsPage } from '../../../features/clients/pages/ClientsPage';

function renderPage() {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(<QueryClientProvider client={qc}><MemoryRouter><ClientsPage /></MemoryRouter></QueryClientProvider>);
}

describe('ClientsPage', () => {
  it('shows empty state when no clients', async () => {
    renderPage();
    await waitFor(() => { expect(screen.getByText(/no clients/i)).toBeInTheDocument(); });
  });

  it('lists clients from API', async () => {
    server.use(http.get('/api/clients', () =>
      HttpResponse.json({ data: [{ id: 'c1', name: 'Ani P.', phone: '+37477000001', ordersCount: 5, rating: 4.6, disputesFiled: 0, joinedAt: '2024-01-01T00:00:00Z', status: 'ACTIVE' }], total: 1 })
    ));
    renderPage();
    await waitFor(() => { expect(screen.getByText('Ani P.')).toBeInTheDocument(); });
  });
});
