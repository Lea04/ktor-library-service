<script setup lang="ts">
import { onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { useCategoryStore } from '@/stores/categoryStore';
import { useBookStore } from '@/stores/bookStore';
import type { ApiError } from '@/types';
import LoadingSpinner from '@/features/shared/components/LoadingSpinner.vue';

const route = useRoute();
const router = useRouter();
const { t } = useI18n();
const categoryStore = useCategoryStore();
const bookStore = useBookStore();

const category = computed(() => categoryStore.currentCategory || null);
const books = computed(() => bookStore.books.filter(b => b.categoryId === category.value?.id));
const loading = computed(() => categoryStore.loading || bookStore.loading);

const loadCategoryData = async () => {
  const id = Number(route.params.id);
  if (isNaN(id)) {
    router.push({ name: 'categories' });
    return;
  }

  try {
    await categoryStore.fetchById(id);
    // Load books for this category
    await bookStore.fetchAll({ size: 100 });
  } catch (error) {
    const apiError = error as ApiError;
    console.error('Error loading category:', apiError.message);
  }
};

onMounted(loadCategoryData);
</script>

<template>
  <div class="container py-4">
    <div class="d-flex align-items-center mb-4">
      <button class="btn btn-outline-secondary me-3" @click="router.back()">
        <i class="bi bi-arrow-left"></i> {{ t('common.back') }}
      </button>
      <h2 v-if="category">{{ category.name }}</h2>
      <h2 v-else>{{ t('categories.details') }}</h2>
    </div>

    <LoadingSpinner :loading="loading" />

    <div v-if="!loading && category" class="row g-4">
      <div class="col-md-4">
        <div class="card shadow-sm h-100">
          <div class="card-body">
            <h4 class="card-title text-primary mb-3">{{ t('categories.details') }}</h4>
            <div class="mb-3">
              <label class="text-muted d-block small">{{ t('categories.name') }}</label>
              <span class="fw-bold fs-5">{{ category.name }}</span>
            </div>
            <div v-if="category.description" class="mb-3">
              <label class="text-muted d-block small">{{ t('categories.description') }}</label>
              <p class="mb-0">{{ category.description }}</p>
            </div>
            <div class="mb-3">
              <label class="text-muted d-block small">ID</label>
              <code class="text-secondary">#{{ category.id }}</code>
            </div>
          </div>
          <div class="card-footer bg-light d-flex align-items-center justify-content-center py-4">
            <i class="bi bi-tags text-secondary" style="font-size: 5rem;"></i>
          </div>
        </div>
      </div>

      <div class="col-md-8">
        <div class="card shadow-sm">
          <div class="card-header bg-white py-3">
            <h4 class="card-title mb-0">{{ t('books.title') }}</h4>
          </div>
          <div class="card-body">
            <div v-if="books.length > 0" class="list-group list-group-flush">
              <router-link 
                v-for="book in books" 
                :key="book.id"
                :to="{ name: 'book-detail', params: { id: book.id } }"
                class="list-group-item list-group-item-action d-flex justify-content-between align-items-center py-3"
              >
                <div>
                  <h6 class="mb-1 fw-bold">{{ book.title }}</h6>
                  <small class="text-muted">{{ book.author }}</small>
                </div>
                <i class="bi bi-chevron-right text-muted"></i>
              </router-link>
            </div>
            <div v-else class="text-center py-4">
              <p class="text-muted mb-0">{{ t('categories.noBooksInCategory') }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-else-if="!loading && !category" class="alert alert-warning shadow-sm d-flex align-items-center">
      <i class="bi bi-exclamation-triangle-fill me-3 fs-3"></i>
      <div>
        <h4 class="alert-heading mb-1">{{ t('errors.CATEGORY_NOT_FOUND') }}</h4>
        <p class="mb-0">{{ t('errors.NOT_FOUND') }}</p>
      </div>
    </div>
  </div>
</template>
