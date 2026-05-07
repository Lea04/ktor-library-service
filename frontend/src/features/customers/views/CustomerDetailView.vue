<script setup lang="ts">
import { onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { useCustomerStore } from '@/stores/customerStore';
import type { ApiError } from '@/types';
import LoadingSpinner from '@/features/shared/components/LoadingSpinner.vue';

const route = useRoute();
const router = useRouter();
const { t } = useI18n();
const customerStore = useCustomerStore();

const customer = computed(() => customerStore.currentCustomer);
const loading = computed(() => customerStore.loading);

const loadCustomer = async () => {
  const id = Number(route.params.id);
  if (isNaN(id)) {
    router.push({ name: 'customers' });
    return;
  }

  try {
    await customerStore.fetchById(id);
  } catch (error) {
    const apiError = error as ApiError;
    console.error('Error loading customer:', apiError.message);
  }
};

onMounted(loadCustomer);
</script>

<template>
  <div class="container py-4">
    <div class="d-flex align-items-center mb-4">
      <button class="btn btn-outline-secondary me-3" @click="router.back()">
        <i class="bi bi-arrow-left"></i> {{ t('common.back') }}
      </button>
      <h2 v-if="customer">{{ customer.name }}</h2>
      <h2 v-else>{{ t('customers.details') }}</h2>
    </div>

    <LoadingSpinner :loading="loading" />

    <div v-if="!loading && customer" class="card shadow-sm overflow-hidden">
      <div class="row g-0">
        <div class="col-md-4 bg-light d-flex align-items-center justify-content-center p-5">
          <i class="bi bi-person-badge text-secondary" style="font-size: 8rem;"></i>
        </div>
        <div class="col-md-8">
          <div class="card-body p-4">
            <h3 class="card-title text-primary mb-4">{{ customer.name }}</h3>
            
            <div class="row g-4">
              <div class="col-sm-6">
                <label class="text-muted d-block small mb-1">{{ t('customers.email') }}</label>
                <div class="d-flex align-items-center">
                  <i class="bi bi-envelope me-2 text-secondary"></i>
                  <span class="fw-bold">{{ customer.email }}</span>
                </div>
              </div>
              
              <div class="col-sm-6">
                <label class="text-muted d-block small mb-1">ID</label>
                <div class="d-flex align-items-center">
                  <i class="bi bi-hash me-2 text-secondary"></i>
                  <span class="font-monospace text-secondary">#{{ customer.id }}</span>
                </div>
              </div>

            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-else-if="!loading && !customer" class="alert alert-warning shadow-sm d-flex align-items-center">
      <i class="bi bi-exclamation-triangle-fill me-3 fs-3"></i>
      <div>
        <h4 class="alert-heading mb-1">{{ t('errors.CUSTOMER_NOT_FOUND') }}</h4>
        <p class="mb-0">{{ t('errors.NOT_FOUND') }}</p>
      </div>
    </div>
  </div>
</template>
