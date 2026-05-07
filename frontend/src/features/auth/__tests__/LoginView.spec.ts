import { describe, it, expect, vi, beforeEach } from 'vitest';
import { mount } from '@vue/test-utils';
import { createPinia, setActivePinia } from 'pinia';
import { createRouter, createWebHistory } from 'vue-router';
import { createI18n } from 'vue-i18n';
import LoginView from '../views/LoginView.vue';
import { useAuthStore } from '@/stores/auth';

// Mock debounce to execute immediately
vi.mock('@/utils/debounce', () => ({
  debounce: (fn: Function) => fn,
}));

describe('LoginView.vue', () => {
  let router: any;
  let i18n: any;

  beforeEach(() => {
    setActivePinia(createPinia());
    
    router = createRouter({
      history: createWebHistory(),
      routes: [{ path: '/books', name: 'books', component: { template: '<div>Books</div>' } }]
    });

    i18n = createI18n({
      legacy: false,
      locale: 'en',
      messages: {
        en: {
          errors: {
            FIELD_REQUIRED: 'errors.FIELD_REQUIRED',
            INVALID_EMAIL: 'errors.INVALID_EMAIL'
          },
          login: {
            title: 'login.title',
            emailLabel: 'login.emailLabel',
            passwordLabel: 'login.passwordLabel',
            submitButton: 'login.submitButton'
          }
        }
      }
    });
  });

  it('should show validation error for invalid email', async () => {
    const wrapper = mount(LoginView, {
      global: {
        plugins: [router, i18n]
      }
    });

    const emailInput = wrapper.find('input[type="email"]');
    await emailInput.setValue('invalid-email');
    
    // In the view, validateEmail is called via watcher or directly during login.
    // Since we mocked debounce, it should happen immediately.
    expect(wrapper.text()).toContain('errors.INVALID_EMAIL');
  });

  it('should call the login process in the store', async () => {
    const authStore = useAuthStore();
    const loginSpy = vi.spyOn(authStore, 'login').mockResolvedValue(true);
    
    const wrapper = mount(LoginView, {
      global: {
        plugins: [router, i18n]
      }
    });

    await wrapper.find('input[type="email"]').setValue('test@example.com');
    await wrapper.find('input[type="password"]').setValue('password123');
    
    await wrapper.find('form').trigger('submit.prevent');

    expect(loginSpy).toHaveBeenCalledWith({
      email: 'test@example.com',
      password: 'password123'
    });
  });
});
