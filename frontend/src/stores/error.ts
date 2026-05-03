import { defineStore } from 'pinia';

export const useErrorStore = defineStore('error', {
  state: () => ({
    message: null as string | null,
    isNetworkError: false,
    isOffline: !navigator.onLine,
    timeoutId: null as number | null,
  }),
  actions: {
    setOffline(status: boolean) {
      this.isOffline = status;
      if (status) {
        this.isNetworkError = true;
      }
    },
    setError(message: string, isNetworkError = false) {
      this.message = message;
      this.isNetworkError = isNetworkError;

      // Clear existing timeout if any
      if (this.timeoutId) {
        clearTimeout(this.timeoutId);
      }

      // Set a new timeout to clear the error after 10 seconds
      this.timeoutId = window.setTimeout(() => {
        this.clearError();
      }, 10000);
    },
    clearError() {
      this.message = null;
      this.isNetworkError = false;

      // Clear timeout if error is cleared manually
      if (this.timeoutId) {
        clearTimeout(this.timeoutId);
        this.timeoutId = null;
      }
    }
  }
});
