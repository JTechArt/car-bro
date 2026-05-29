import { describe, it, expect, beforeEach } from 'vitest';
import { useAuthStore } from '../../store/authStore';

describe('authStore', () => {
  beforeEach(() => {
    useAuthStore.getState().logout();
    sessionStorage.clear();
  });

  it('initial state has null admin and token', () => {
    const { admin, token } = useAuthStore.getState();
    expect(admin).toBeNull();
    expect(token).toBeNull();
  });

  it('login sets admin and token', () => {
    const mockAdmin = { id: '1', email: 'admin@carbro.am', name: 'Admin' };
    useAuthStore.getState().login('test-token', mockAdmin);
    const { admin, token } = useAuthStore.getState();
    expect(token).toBe('test-token');
    expect(admin).toEqual(mockAdmin);
  });

  it('logout clears admin and token', () => {
    const mockAdmin = { id: '1', email: 'admin@carbro.am', name: 'Admin' };
    useAuthStore.getState().login('test-token', mockAdmin);
    useAuthStore.getState().logout();
    const { admin, token } = useAuthStore.getState();
    expect(admin).toBeNull();
    expect(token).toBeNull();
  });

  it('persists token to sessionStorage on login', () => {
    const mockAdmin = { id: '1', email: 'admin@carbro.am', name: 'Admin' };
    useAuthStore.getState().login('persisted-token', mockAdmin);
    const stored = sessionStorage.getItem('car-bro-auth');
    expect(stored).not.toBeNull();
    const parsed = JSON.parse(stored!);
    expect(parsed.state.token).toBe('persisted-token');
  });

  it('clears sessionStorage on logout', () => {
    const mockAdmin = { id: '1', email: 'admin@carbro.am', name: 'Admin' };
    useAuthStore.getState().login('test-token', mockAdmin);
    useAuthStore.getState().logout();
    const stored = sessionStorage.getItem('car-bro-auth');
    if (stored) {
      const parsed = JSON.parse(stored);
      expect(parsed.state.token).toBeNull();
    }
  });
});
