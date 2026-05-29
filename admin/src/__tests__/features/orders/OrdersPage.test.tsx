import { describe, it, expect } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { http, HttpResponse } from 'msw';
import { server } from '../../../mocks/server';
import { OrdersPage } from '../../../features/orders/pages/OrdersPage';

function renderPage() {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(<QueryClientProvider client={qc}><MemoryRouter><OrdersPage /></MemoryRouter></QueryClientProvider>);
}

describe('OrdersPage', () => {
  it('shows empty state when no orders', async () => {
    renderPage();
    await waitFor(() => { expect(screen.getByText(/no orders/i)).toBeInTheDocument(); });
  });

  it('lists orders from API', async () => {
    server.use(http.get('/api/orders', () =>
      HttpResponse.json({ data: [{ id: 'o1', clientName: 'Ani P.', workerName: 'Armen K.', service: 'Basic Wash', status: 'COMPLETED', amount: 5000, assignmentMode: 'AUTO', createdAt: '2024-01-01T10:00:00Z', timeline: [], evidence: [] }], total: 1 })
    ));
    renderPage();
    await waitFor(() => { expect(screen.getByText('Ani P.')).toBeInTheDocument(); });
  });
});
