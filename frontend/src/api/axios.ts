import axios from 'axios';
import { useErrorStore } from '@/stores/error';
import { useAuthStore } from '@/stores/auth';
import i18n from '@/i18n';
import router from '@/router';
import type { ApiError } from '@/types';

// Create axios instance with base URL
const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
api.interceptors.request.use((config) => {
  const authStore = useAuthStore();
  const token = authStore.token;
  
  if (token) {
    // If the token is expired, log out directly and cancel the request
    if (authStore.isTokenExpired) {
      authStore.logout();
      router.push({ name: 'login' });
      return Promise.reject(new Error('Token expired'));
    }
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Response interceptor for global error handling
api.interceptors.response.use(
  (response) => {
    const errorStore = useErrorStore();
    errorStore.clearError();
    return response;
  },
  (error: ApiError) => {
    const errorStore = useErrorStore();
    const { t } = i18n.global;
    
    if (!navigator.onLine) {
      errorStore.setOffline(true);
      return Promise.reject(error);
    }

    if (!error.response) {
      // Network error (server unreachable)
      errorStore.setError(t('errors.SERVER_UNREACHABLE'), true);
    } else {
      const status = error.response.status;
      const data = error.response.data;
      const errorCode = data?.code;
      const errorMessage = data?.message;

      // Handle 401 Unauthorized globally
      if (status === 401) {
        const authStore = useAuthStore();
        authStore.logout();
        router.push({ name: 'login' });
        
        const i18nKey = errorCode && i18n.global.te(`errors.${errorCode}`) 
          ? `errors.${errorCode}` 
          : 'errors.UNAUTHORIZED';
        errorStore.setError(t(i18nKey));
        return Promise.reject(error);
      }

      // Check if we have a specific error code that exists in our translations
      if (errorCode && i18n.global.te(`errors.${errorCode}`)) {
        errorStore.setError(t(`errors.${errorCode}`, { details: errorMessage }));
      } else {
        // Fallback to status-based generic errors or show the raw error code if available
        const fallback = errorCode ? `${errorCode}${errorMessage ? ': ' + errorMessage : ''}` : null;
        
        switch (status) {
          case 400:
            errorStore.setError(fallback || t('errors.BAD_REQUEST'));
            break;
          case 404:
            errorStore.setError(fallback || t('errors.NOT_FOUND'));
            break;
          case 403:
            errorStore.setError(fallback || t('errors.FORBIDDEN'));
            break;
          case 409:
            errorStore.setError(fallback || t('errors.CONFLICT'));
            break;
          case 500:
          default:
            errorStore.setError(fallback || t('errors.INTERNAL_SERVER_ERROR'));
            break;
        }
      }
    }
    return Promise.reject(error);
  }
);

export default api;
