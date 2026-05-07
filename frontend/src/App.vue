<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import { useErrorStore } from '@/stores/error';
import { useRouter, useRoute } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { computed, onMounted, onUnmounted } from 'vue';
import ErrorAlert from '@/features/shared/components/ErrorAlert.vue';

const authStore = useAuthStore();
const errorStore = useErrorStore();
const router = useRouter();
const route = useRoute();
const { locale, t } = useI18n();

const isLoginView = computed(() => route.name === 'login');

const updateOnlineStatus = () => {
  errorStore.setOffline(!navigator.onLine);
};

onMounted(() => {
  window.addEventListener('online', updateOnlineStatus);
  window.addEventListener('offline', updateOnlineStatus);
});

onUnmounted(() => {
  window.removeEventListener('online', updateOnlineStatus);
  window.removeEventListener('offline', updateOnlineStatus);
});

const logout = () => {
  authStore.logout();
  router.push({ name: 'login' });
};

const toggleLanguage = () => {
  const newLocale = locale.value === 'de' ? 'en' : 'de';
  locale.value = newLocale;
  localStorage.setItem('user-locale', newLocale);
};
</script>

<template>
  <a href="#main-content" class="skip-link btn btn-primary">{{ $t('common.skipToContent') }}</a>
  <nav class="navbar navbar-expand-lg navbar-dark bg-primary mb-4 shadow-sm">
    <div class="container">
      <RouterLink class="navbar-brand" to="/">
        <i class="bi bi-book-half me-2"></i>
        Library
      </RouterLink>

      <button 
        class="navbar-toggler" 
        type="button" 
        data-bs-toggle="collapse" 
        data-bs-target="#navbarNav" 
        aria-controls="navbarNav" 
        aria-expanded="false" 
        aria-label="Toggle navigation"
      >
        <span class="navbar-toggler-icon"></span>
      </button>

      <div class="collapse navbar-collapse" id="navbarNav">
        <ul class="navbar-nav me-auto">
          <li class="nav-item">
            <RouterLink class="nav-link" to="/">{{ $t('common.home') }}</RouterLink>
          </li>
          <li class="nav-item">
            <RouterLink class="nav-link" to="/books">{{ $t('common.books') }}</RouterLink>
          </li>
          <li class="nav-item">
            <RouterLink class="nav-link" to="/categories">{{ $t('common.categories') }}</RouterLink>
          </li>
          <li class="nav-item" v-if="authStore.isAuthenticated">
            <RouterLink class="nav-link" to="/customers">{{ $t('common.customers') }}</RouterLink>
          </li>
        </ul>
        <div class="d-flex align-items-center gap-3">
          <button v-if="!authStore.isAuthenticated" class="btn btn-outline-light btn-sm" @click="router.push({ name: 'login' })">
            <i class="bi bi-box-arrow-in-right me-1"></i>
            {{ $t('common.login') }}
          </button>
          <button v-if="authStore.isAuthenticated" class="btn btn-outline-light btn-sm" @click="logout">
            <i class="bi bi-box-arrow-right me-1"></i>
            {{ $t('common.logout') }}
          </button>
          <button class="btn btn-sm btn-outline-light" @click="toggleLanguage" :aria-label="$t('common.toggleLanguage')">
            {{ locale === 'de' ? 'EN' : 'DE' }}
          </button>
        </div>
      </div>
    </div>
  </nav>

  <div class="container">
    <div v-if="errorStore.isOffline" class="alert alert-warning d-flex align-items-center mb-3 shadow-sm border-0" role="alert">
      <i class="bi bi-wifi-off me-2 fs-5"></i>
      <div>
        <strong>{{ $t('common.offline') }}!</strong> {{ $t('errors.OFFLINE_MESSAGE') }}
      </div>
    </div>

    <ErrorAlert 
      v-if="!isLoginView"
      :message="errorStore.message" 
      :title="$t('common.error')" 
      @close="errorStore.clearError()" 
    />
    <main id="main-content" tabindex="-1">
      <RouterView />
    </main>
  </div>
</template>

<style lang="scss">
.nav-link.router-link-active {
  font-weight: bold;
  color: #fff !important;
  text-decoration: underline;
  text-underline-offset: 5px;
}

.skip-link {
  position: absolute;
  top: -100px;
  left: 0;
  z-index: 1050;
  transition: top 0.2s;
}

.skip-link:focus {
  top: 10px;
  left: 10px;
}

#main-content:focus {
  outline: none;
}

/* Improved focus indicators */
button:focus-visible,
a:focus-visible,
input:focus-visible,
select:focus-visible,
textarea:focus-visible,
.page-link:focus-visible {
  outline: 3px solid #ffc107 !important; /* Golden yellow for high contrast */
  outline-offset: 2px;
  box-shadow: none !important;
}
</style>
