import { describe, it, expect } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { AnalyticsPage } from '../../../features/analytics/pages/AnalyticsPage';

function renderPage() {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(<QueryClientProvider client={qc}><MemoryRouter><AnalyticsPage /></MemoryRouter></QueryClientProvider>);
}

describe('AnalyticsPage', () => {
  it('renders analytics page without crashing', async () => {
    renderPage();
    await waitFor(() => { expect(screen.getByText(/analytics/i)).toBeInTheDocument(); });
  });

  it('renders revenue chart section', async () => {
    renderPage();
    await waitFor(() => { expect(screen.getByText(/revenue/i)).toBeInTheDocument(); });
  });
});
