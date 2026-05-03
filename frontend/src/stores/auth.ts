import { defineStore } from 'pinia';
import { jwtDecode } from 'jwt-decode';
import { authService, type LoginCredentials } from '@/features/auth/services/authService';
import type { ApiError, User } from '@/types';

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || null,
    user: null as User | null,
  }),
  getters: {
    isAuthenticated: (state) => {
      if (!state.token) return false;
      
      try {
        const decoded = jwtDecode(state.token);
        if (!decoded.exp) return true;
        
        const currentTime = Math.floor(Date.now() / 1000);
        return decoded.exp > currentTime;
      } catch (error) {
        const err = error as Error;
        console.error('Error decoding token', err.message);
        return false;
      }
    },
    isTokenExpired: (state) => {
      if (!state.token) return true;
      
      try {
        const decoded = jwtDecode(state.token);
        if (!decoded.exp) return false;
        
        const currentTime = Math.floor(Date.now() / 1000);
        return decoded.exp < currentTime;
      } catch (error) {
        return true;
      }
    }
  },
  actions: {
    async login(credentials: LoginCredentials) {
      try {
        const data = await authService.login(credentials);
        this.token = data.token;
        if (this.token) {
          localStorage.setItem('token', this.token);
        }
        return true;
      } catch (error) {
        const apiError = error as ApiError;
        console.error('Login failed:', apiError.response?.data || apiError.message);
        return false;
      }
    },
    logout() {
      this.token = null;
      this.user = null;
      localStorage.removeItem('token');
    }
  }
});
