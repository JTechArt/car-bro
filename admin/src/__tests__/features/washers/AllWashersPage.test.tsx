import { describe, it, expect } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { http, HttpResponse } from 'msw';
import { server } from '../../../mocks/server';
import { AllWashersPage } from '../../../features/washers/pages/AllWashersPage';

function renderPage() {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(
    <QueryClientProvider client={qc}><MemoryRouter><AllWashersPage /></MemoryRouter></QueryClientProvider>
  );
}

describe('AllWashersPage', () => {
  it('shows empty state when no workers', async () => {
    renderPage();
    await waitFor(() => {
      expect(screen.getByText(/no washers/i)).toBeInTheDocument();
    });
  });

  it('lists workers from API', async () => {
    server.use(http.get('/api/workers', () =>
      HttpResponse.json({ data: [{ id: 'w1', name: 'Davit S.', phone: '+37491000002', status: 'ACTIVE', rating: 4.8, jobsCompleted: 50, strikes: 0, joinedAt: '2024-01-01T00:00:00Z' }], total: 1 })
    ));
    renderPage();
    await waitFor(() => {
      expect(screen.getByText('Davit S.')).toBeInTheDocument();
    });
  });
});
