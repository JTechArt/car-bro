import { describe, it, expect } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { OrderDetailPage } from '../../../features/orders/pages/OrderDetailPage';

function renderPage() {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(
    <QueryClientProvider client={qc}>
      <MemoryRouter initialEntries={['/orders/o1']}>
        <Routes><Route path="/orders/:id" element={<OrderDetailPage />} /></Routes>
      </MemoryRouter>
    </QueryClientProvider>
  );
}

describe('OrderDetailPage', () => {
  it('loads and renders order detail', async () => {
    renderPage();
    await waitFor(() => { expect(screen.getByText('Test Client')).toBeInTheDocument(); });
  });

  it('renders timeline section', async () => {
    renderPage();
    await waitFor(() => { expect(screen.getByText(/order placed/i)).toBeInTheDocument(); });
  });
});
