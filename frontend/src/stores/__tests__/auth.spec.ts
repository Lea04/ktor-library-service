import { describe, it, expect, beforeEach, vi } from 'vitest';
import { setActivePinia, createPinia } from 'pinia';
import { useAuthStore } from '../auth';

describe('Auth Store', () => {
  beforeEach(() => {
    // Reset Pinia for each test
    setActivePinia(createPinia());
    // Clear LocalStorage
    localStorage.clear();
  });

  it('should initially not be authenticated', () => {
    const authStore = useAuthStore();
    expect(authStore.isAuthenticated).toBe(false);
    expect(authStore.token).toBe(null);
  });

  it('should remove the token on logout', () => {
    const authStore = useAuthStore();
    authStore.token = 'some-token';
    localStorage.setItem('token', 'some-token');
    
    authStore.logout();
    
    expect(authStore.token).toBe(null);
    expect(localStorage.getItem('token')).toBe(null);
  });
});
