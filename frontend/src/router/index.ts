import { createRouter, createWebHistory } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL || '/'),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('@/features/home/views/HomeView.vue')
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../features/auth/views/LoginView.vue')
    },
    {
      path: '/books',
      name: 'books',
      component: () => import('../features/books/views/BooksView.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/books/:id',
      name: 'book-detail',
      component: () => import('../features/books/views/BookDetailView.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/categories',
      name: 'categories',
      component: () => import('../features/categories/views/CategoriesView.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/categories/:id',
      name: 'category-detail',
      component: () => import('../features/categories/views/CategoryDetailView.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/customers',
      name: 'customers',
      component: () => import('../features/customers/views/CustomersView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/customers/:id',
      name: 'customer-detail',
      component: () => import('../features/customers/views/CustomerDetailView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('../features/shared/views/NotFoundView.vue')
    }
  ]
});

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore();
  
  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    // If token exists but is expired, clean up directly
    if (authStore.token && authStore.isTokenExpired) {
      authStore.logout();
    }
    next({ name: 'login' });
  } else {
    next();
  }
});

export default router;
