import { describe, it, expect } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { http, HttpResponse } from 'msw';
import { server } from '../../../mocks/server';
import { DisputesPage } from '../../../features/disputes/pages/DisputesPage';

function renderPage() {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(<QueryClientProvider client={qc}><MemoryRouter><DisputesPage /></MemoryRouter></QueryClientProvider>);
}

describe('DisputesPage', () => {
  it('shows empty state when no disputes', async () => {
    renderPage();
    await waitFor(() => { expect(screen.getByText(/no disputes/i)).toBeInTheDocument(); });
  });

  it('lists disputes from API', async () => {
    server.use(http.get('/api/disputes', () =>
      HttpResponse.json({ data: [{ id: 'd1', clientName: 'Ani P.', workerName: 'Armen K.', reason: 'DAMAGE', status: 'OPEN', createdAt: '2024-01-01T00:00:00Z', evidence: [] }], total: 1 })
    ));
    renderPage();
    await waitFor(() => { expect(screen.getByText('Ani P.')).toBeInTheDocument(); });
  });
});
