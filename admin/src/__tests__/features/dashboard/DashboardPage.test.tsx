import { describe, it, expect } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { http, HttpResponse } from 'msw';
import { server } from '../../../mocks/server';
import { DashboardPage } from '../../../features/dashboard/pages/DashboardPage';

function renderDashboard() {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(
    <QueryClientProvider client={qc}>
      <MemoryRouter>
        <DashboardPage />
      </MemoryRouter>
    </QueryClientProvider>
  );
}

describe('DashboardPage', () => {
  it('renders stats cards with correct values from API', async () => {
    renderDashboard();
    await waitFor(() => {
      expect(screen.getByText('12')).toBeInTheDocument(); // activeOrders
      expect(screen.getByText('8')).toBeInTheDocument();  // onlineWorkers
    });
  });

  it('hides alert card when value is 0', async () => {
    server.use(
      http.get('/api/dashboard/stats', () =>
        HttpResponse.json({
          activeOrders: 5, onlineWorkers: 3, todayRevenue: 50000,
          completedToday: 10, cancelledToday: 1, openDisputes: 0,
          pendingApprovals: 0, autoOfflinedWorkers: 0,
        })
      )
    );
    renderDashboard();
    await waitFor(() => {
      expect(screen.queryByTestId('alert-openDisputes')).not.toBeInTheDocument();
    });
  });

  it('shows alert card when value is greater than 0', async () => {
    server.use(
      http.get('/api/dashboard/stats', () =>
        HttpResponse.json({
          activeOrders: 5, onlineWorkers: 3, todayRevenue: 50000,
          completedToday: 10, cancelledToday: 1, openDisputes: 4,
          pendingApprovals: 2, autoOfflinedWorkers: 0,
        })
      )
    );
    renderDashboard();
    await waitFor(() => {
      expect(screen.getByTestId('alert-openDisputes')).toBeInTheDocument();
    });
  });

  it('shows recent orders section', async () => {
    renderDashboard();
    await waitFor(() => {
      expect(screen.getByText(/recent orders/i)).toBeInTheDocument();
    });
  });
});
