import { describe, it, expect, vi } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { http, HttpResponse } from 'msw';
import { server } from '../../../mocks/server';
import { ApprovalQueuePage } from '../../../features/washers/pages/ApprovalQueuePage';

function renderPage() {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false }, mutations: { retry: false } } });
  return render(
    <QueryClientProvider client={qc}><MemoryRouter><ApprovalQueuePage /></MemoryRouter></QueryClientProvider>
  );
}

describe('ApprovalQueuePage', () => {
  it('shows empty state when no pending workers', async () => {
    server.use(http.get('/api/workers', () => HttpResponse.json({ data: [], total: 0 })));
    renderPage();
    await waitFor(() => {
      expect(screen.getByText(/no pending/i)).toBeInTheDocument();
    });
  });

  it('lists pending workers', async () => {
    server.use(http.get('/api/workers', () =>
      HttpResponse.json({ data: [{ id: 'w1', name: 'Armen K.', phone: '+37491000001', status: 'PENDING_APPROVAL', rating: 0, jobsCompleted: 0, strikes: 0, joinedAt: '2024-01-01T00:00:00Z' }], total: 1 })
    ));
    renderPage();
    await waitFor(() => {
      expect(screen.getByText('Armen K.')).toBeInTheDocument();
    });
  });

  it('calls approve API when Approve button clicked', async () => {
    let approveCalled = false;
    server.use(
      http.get('/api/workers', () =>
        HttpResponse.json({ data: [{ id: 'w1', name: 'Armen K.', phone: '+37491000001', status: 'PENDING_APPROVAL', rating: 0, jobsCompleted: 0, strikes: 0, joinedAt: '2024-01-01T00:00:00Z' }], total: 1 })
      ),
      http.patch('/api/admin/workers/w1/approve', () => { approveCalled = true; return HttpResponse.json({ id: 'w1', status: 'ACTIVE' }); })
    );
    const user = userEvent.setup();
    renderPage();
    await waitFor(() => screen.getByText('Armen K.'));
    await user.click(screen.getByRole('button', { name: /approve/i }));
    await waitFor(() => { expect(approveCalled).toBe(true); });
  });
});
