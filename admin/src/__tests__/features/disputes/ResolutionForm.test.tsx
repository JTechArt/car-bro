import { describe, it, expect, vi } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { ResolutionForm } from '../../../features/disputes/components/ResolutionForm';

describe('ResolutionForm', () => {
  it('disables submit until admin note is filled', async () => {
    const onResolve = vi.fn();
    render(<ResolutionForm onResolve={onResolve} loading={false} />);
    const resolveClientBtn = screen.getAllByRole('button').find(b => b.textContent?.includes('Client Favor'));
    if (resolveClientBtn) {
      await userEvent.setup().click(resolveClientBtn);
    }
    expect(onResolve).not.toHaveBeenCalled();
  });

  it('calls onResolve with resolution and note when submitted', async () => {
    const onResolve = vi.fn();
    const user = userEvent.setup();
    render(<ResolutionForm onResolve={onResolve} loading={false} />);
    await user.type(screen.getByPlaceholderText(/admin note/i), 'Damage confirmed');
    const resolveClientBtn = screen.getAllByRole('button').find(b => b.textContent?.includes('Client Favor'));
    if (resolveClientBtn) await user.click(resolveClientBtn);
    await waitFor(() => {
      expect(onResolve).toHaveBeenCalledWith('RESOLVED_CLIENT_FAVOR', 'Damage confirmed');
    });
  });
});
