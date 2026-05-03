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
      errorStore.setError(t('errors.serverUnreachable'), true);
    } else {
      const status = error.response.status;
      const errorCode = error.response.data.code;

      switch (status) {
        case 400:
          if (errorCode === 'CATEGORY_NOT_FOUND') {
            errorStore.setError(t('errors.categoryNotFound'));
          } else if (errorCode === 'VALIDATION_ERROR') {
            errorStore.setError(t('errors.validationError', { details: error.response.data.message }));
          } else if (errorCode === 'INVALID_ID') {
            errorStore.setError(t('errors.invalidId'));
          } else {
            errorStore.setError(t('errors.badRequest'));
          }
          break;
        case 401:
          if (errorCode === 'INVALID_CREDENTIALS') {
            errorStore.setError(t('errors.invalidCredentials'));
          } else {
            errorStore.setError(t('errors.unauthorized'));
          }
          const authStore = useAuthStore();
          authStore.logout();
          router.push({ name: 'login' });
          break;
        case 404:
          if (errorCode === 'BOOK_NOT_FOUND') {
            errorStore.setError(t('errors.bookNotFound'));
          } else if (errorCode === 'CUSTOMER_NOT_FOUND') {
            errorStore.setError(t('errors.customerNotFound'));
          } else if (errorCode === 'CATEGORY_NOT_FOUND') {
            errorStore.setError(t('errors.categoryNotFound'));
          } else {
            errorStore.setError(t('errors.notFound'));
          }
          break;
        case 409:
          if (errorCode === 'EMAIL_ALREADY_IN_USE') {
            errorStore.setError(t('errors.emailAlreadyInUse'));
          } else if (errorCode === 'CATEGORY_ALREADY_EXISTS') {
            errorStore.setError(t('errors.categoryAlreadyExists'));
          } else if (errorCode === 'CATEGORY_IN_USE') {
            errorStore.setError(t('errors.categoryInUse'));
          } else if (errorCode === 'BOOK_ALREADY_EXISTS') {
            errorStore.setError(t('errors.bookAlreadyExists'));
          } else if (errorCode === 'CONFLICT') {
            errorStore.setError(t('errors.conflict'));
          } else {
            errorStore.setError(t('errors.conflict'));
          }
          break;
        case 500:
          errorStore.setError(t('errors.internalServerError'));
          break;
        default:
          if (status >= 500) {
            errorStore.setError(t('errors.internalServerError'));
          }
      }
    }
    return Promise.reject(error);
  }
);

export default api;
