<script setup lang="ts">
import { onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { useBookStore } from '@/stores/bookStore';
import { useCategoryStore } from '@/stores/categoryStore';
import type { ApiError } from '@/types';
import LoadingSpinner from '@/features/shared/components/LoadingSpinner.vue';

const route = useRoute();
const router = useRouter();
const { t } = useI18n();
const bookStore = useBookStore();
const categoryStore = useCategoryStore();

const book = computed(() => bookStore.currentBook);
const category = computed(() => {
  if (!book.value) return null;
  return categoryStore.categories.find(c => c.id === book.value?.categoryId) || null;
});
const loading = computed(() => bookStore.loading || categoryStore.loading);

const loadBook = async () => {
  const id = Number(route.params.id);
  if (isNaN(id)) {
    router.push({ name: 'books' });
    return;
  }

  try {
    await bookStore.fetchById(id);
    if (bookStore.currentBook && categoryStore.categories.length === 0) {
      await categoryStore.fetchAll();
    }
  } catch (error) {
    const apiError = error as ApiError;
    console.error('Error loading book:', apiError.message);
  }
};

onMounted(loadBook);
</script>

<template>
  <div class="container py-4">
    <div class="d-flex align-items-center mb-4">
      <button class="btn btn-outline-secondary me-3" @click="router.back()">
        <i class="bi bi-arrow-left"></i> {{ t('common.back') }}
      </button>
      <h2 v-if="book">{{ book.title }}</h2>
      <h2 v-else>{{ t('books.details') }}</h2>
    </div>

    <LoadingSpinner :loading="loading" />

    <div v-if="!loading && book" class="card shadow-sm">
      <div class="card-body">
        <div class="row">
          <div class="col-md-8">
            <h3 class="card-title text-primary mb-3">{{ book.title }}</h3>
            <p class="fs-5"><strong>{{ t('books.author') }}:</strong> {{ book.author }}</p>
            
            <hr />
            
            <div class="row g-3">
              <div v-if="book.publisher" class="col-sm-6">
                <p class="mb-1 text-muted">{{ t('books.publisher') }}</p>
                <p class="fw-bold">{{ book.publisher }}</p>
              </div>
              <div v-if="book.publishingYear" class="col-sm-6">
                <p class="mb-1 text-muted">{{ t('books.publishingYear') }}</p>
                <p class="fw-bold">{{ book.publishingYear }}</p>
              </div>
              <div class="col-sm-6">
                <p class="mb-1 text-muted">{{ t('categories.category') }}</p>
                <p>
                  <span class="badge bg-info text-dark fs-6">{{ category?.name || t('common.unknown') }}</span>
                </p>
              </div>
              <div class="col-sm-6">
                <p class="mb-1 text-muted">ID</p>
                <p class="font-monospace text-secondary">#{{ book.id }}</p>
              </div>
            </div>
          </div>
          <div class="col-md-4 d-flex align-items-center justify-content-center bg-light rounded p-4">
            <i class="bi bi-book text-secondary" style="font-size: 8rem;"></i>
          </div>
        </div>
      </div>
    </div>

    <div v-else-if="!loading && !book" class="alert alert-warning shadow-sm d-flex align-items-center">
      <i class="bi bi-exclamation-triangle-fill me-3 fs-3"></i>
      <div>
        <h4 class="alert-heading mb-1">{{ t('errors.BOOK_NOT_FOUND') }}</h4>
        <p class="mb-0">{{ t('errors.NOT_FOUND') }}</p>
      </div>
    </div>
  </div>
</template>
