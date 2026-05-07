<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue';
import { debounce } from '@/utils/debounce';
import { BOOK_PAGE_SIZE as size } from '@/config/constants';
import type { CreateBookRequest, ApiError } from '@/types';
import { useAuthStore } from '@/stores/auth';
import { useErrorStore } from '@/stores/error';
import { useBookStore } from '@/stores/bookStore';
import { useCategoryStore } from '@/stores/categoryStore';
import { useI18n } from 'vue-i18n';
import BaseModal from '@/features/shared/components/BaseModal.vue';
import LoadingSpinner from '@/features/shared/components/LoadingSpinner.vue';
import SuccessAlert from '@/features/shared/components/SuccessAlert.vue';
import FormInput from '@/features/shared/components/FormInput.vue';
import FormSelect from '@/features/shared/components/FormSelect.vue';
import ConfirmModal from '@/features/shared/components/ConfirmModal.vue';

const authStore = useAuthStore();
const errorStore = useErrorStore();
const bookStore = useBookStore();
const categoryStore = useCategoryStore();
const { t } = useI18n();

const books = computed(() => bookStore.books);
const categories = computed(() => categoryStore.categories);
const loading = computed(() => bookStore.loading || categoryStore.loading);
const successMessage = ref('');

// Filter state
const filterTitle = ref('');
const filterAuthor = ref('');
const page = ref(1);

// Modal state
const showModal = ref(false);
const showDeleteModal = ref(false);
const isEditing = ref(false);
const currentBookId = ref<number | null>(null);

// Form errors
const errors = ref({
  title: '',
  author: ''
});

const validateTitle = (val: string) => {
  if (!val || !val.trim()) {
    errors.value.title = t('errors.FIELD_REQUIRED');
    return false;
  }
  errors.value.title = '';
  return true;
};

const validateAuthor = (val: string) => {
  if (!val || !val.trim()) {
    errors.value.author = t('errors.FIELD_REQUIRED');
    return false;
  }
  errors.value.author = '';
  return true;
};

// Form state
const form = ref<CreateBookRequest>({
  title: '',
  author: '',
  publisher: '',
  publishingYear: null,
  categoryId: 0
});

const debouncedValidateTitle = debounce(validateTitle, 500);
const debouncedValidateAuthor = debounce(validateAuthor, 500);

watch(() => form.value.title, debouncedValidateTitle);
watch(() => form.value.author, debouncedValidateAuthor);

const loadData = async () => {
  try {
    await Promise.all([
      bookStore.fetchAll({
        page: page.value,
        size: size,
        title: filterTitle.value || undefined,
        author: filterAuthor.value || undefined
      }),
      categoryStore.fetchAll()
    ]);
  } catch (error) {
    const apiError = error as ApiError;
    console.error('Error loading data:', apiError.message);
  }
};

const handleFilter = () => {
  page.value = 1;
  loadData();
};

const debouncedFilter = debounce(handleFilter, 300);

const nextPage = () => {
  page.value++;
  loadData();
};

const prevPage = () => {
  if (page.value > 1) {
    page.value--;
    loadData();
  }
};

onMounted(loadData);

const openCreateModal = () => {
  isEditing.value = false;
  currentBookId.value = null;
  form.value = {
    title: '',
    author: '',
    publisher: '',
    publishingYear: null,
    categoryId: categories.value.length > 0 ? categories.value[0].id : 0
  };
  errors.value = { title: '', author: '' };
  showModal.value = true;
  errorStore.clearError();
};

const openEditModal = (book: Book) => {
  isEditing.value = true;
  currentBookId.value = book.id;
  form.value = {
    title: book.title,
    author: book.author,
    publisher: book.publisher || '',
    publishingYear: book.publishingYear || null,
    categoryId: book.categoryId
  };
  errors.value = { title: '', author: '' };
  showModal.value = true;
  errorStore.clearError();
};

const handleSubmit = async () => {
  errorStore.clearError();
  
  const isTitleValid = validateTitle(form.value.title);
  const isAuthorValid = validateAuthor(form.value.author);
  
  if (!isTitleValid || !isAuthorValid) {
    return;
  }
  
  try {
    const payload: CreateBookRequest = {
      ...form.value,
      publisher: form.value.publisher?.trim() || null,
      publishingYear: form.value.publishingYear || null
    };
    
    if (isEditing.value && currentBookId.value) {
      await bookStore.updateBook(currentBookId.value, payload);
      successMessage.value = t('books.updateSuccess');
    } else {
      await bookStore.createBook(payload);
      successMessage.value = t('books.createSuccess');
    }
    showModal.value = false;
    setTimeout(() => (successMessage.value = ''), 3000);
  } catch (error) {
    const apiError = error as ApiError;
    console.error('Error saving book:', apiError.message);
  }
};

const deleteBook = async (id: number) => {
  currentBookId.value = id;
  showDeleteModal.value = true;
};

const confirmDelete = async () => {
  if (currentBookId.value) {
    try {
      await bookStore.deleteBook(currentBookId.value);
      successMessage.value = t('books.deleteSuccess');
      showDeleteModal.value = false;
      currentBookId.value = null;
      setTimeout(() => (successMessage.value = ''), 3000);
    } catch (error) {
      const apiError = error as ApiError;
      console.error('Error deleting book:', apiError.message);
    }
  }
};

const getCategoryName = (categoryId: number) => {
  const cat = categories.value.find(c => c.id === categoryId);
  return cat ? cat.name : t('common.unknown');
};
</script>

<template>
  <div>
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2>{{ $t('books.management') }}</h2>
      <button v-if="authStore.isAuthenticated" class="btn btn-primary" @click="openCreateModal">
        {{ $t('books.newBook') }}
      </button>
    </div>

    <SuccessAlert :message="successMessage" @close="successMessage = ''" />

    <!-- Filters -->
    <div class="row g-3 mb-4">
      <div class="col-md-5">
        <input 
          v-model="filterTitle" 
          type="text" 
          class="form-control" 
          :placeholder="$t('books.bookTitle')"
          :aria-label="$t('books.searchByTitle')"
          @input="debouncedFilter"
        >
      </div>
      <div class="col-md-5">
        <input 
          v-model="filterAuthor" 
          type="text" 
          class="form-control" 
          :placeholder="$t('books.author')"
          :aria-label="$t('books.searchByAuthor')"
          @input="debouncedFilter"
        >
      </div>
      <div class="col-md-2 d-grid">
        <button class="btn btn-outline-secondary" @click="handleFilter" :aria-label="$t('common.search')">
          <i class="bi bi-search"></i>
        </button>
      </div>
    </div>

    <LoadingSpinner :loading="loading" />
    <template v-if="!loading">
      <div v-if="books.length > 0" class="row row-cols-1 row-cols-md-3 g-4">
        <div v-for="book in books" :key="book.id" class="col">
          <div class="card h-100 shadow-sm">
            <div class="card-body">
              <h5 class="card-title">
                <router-link :to="{ name: 'book-detail', params: { id: book.id } }" class="text-decoration-none">
                  {{ book.title }}
                </router-link>
              </h5>
              <p class="card-text mb-1"><strong>{{ $t('books.author') }}:</strong> {{ book.author }}</p>
              <p v-if="book.publisher || book.publishingYear" class="card-text mb-1">
                <small class="text-muted">
                  <template v-if="book.publisher">{{ book.publisher }}</template>
                  <template v-if="book.publisher && book.publishingYear"> (</template>
                  <template v-if="book.publishingYear">{{ book.publishingYear }}</template>
                  <template v-if="book.publisher && book.publishingYear">)</template>
                </small>
              </p>
              <div class="d-flex justify-content-between align-items-center mt-2">
                <span class="badge bg-info text-dark">{{ getCategoryName(book.categoryId) }}</span>
              </div>
            </div>
            <div v-if="authStore.isAuthenticated" class="card-footer bg-transparent border-top-0 d-flex gap-2">
              <button class="btn btn-outline-warning btn-sm" @click="openEditModal(book)">
                {{ $t('common.edit') }}
              </button>
              <button class="btn btn-outline-danger btn-sm" @click="deleteBook(book.id)">
                {{ $t('common.delete') }}
              </button>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="alert alert-info">
        {{ $t('books.noBooks') }}
      </div>
    </template>

    <!-- Pagination -->
    <div v-if="!loading && (books.length > 0 || page > 1)" class="d-flex justify-content-center mt-4">
      <nav>
        <ul class="pagination">
          <li class="page-item" :class="{ disabled: page === 1 }">
            <button class="page-link" @click="prevPage">{{ $t('common.previous') }}</button>
          </li>
          <li class="page-item disabled">
            <span class="page-link">{{ page }}</span>
          </li>
          <li class="page-item" :class="{ disabled: books.length < size }">
            <button class="page-link" @click="nextPage">{{ $t('common.next') }}</button>
          </li>
        </ul>
      </nav>
    </div>

    <!-- Modal -->
    <BaseModal
      :show="showModal"
      :title="isEditing ? $t('books.editTitle') : $t('books.newBook')"
      @close="showModal = false"
      @submit="handleSubmit"
    >
      <FormInput
        id="title"
        :label="$t('books.bookTitle')"
        v-model="form.title"
        required
        :error="errors.title"
      />
      <FormInput
        id="author"
        :label="$t('books.author')"
        v-model="form.author"
        required
        :error="errors.author"
      />
      <FormInput
        id="publisher"
        :label="$t('books.publisher')"
        :model-value="form.publisher || null"
        @update:model-value="form.publisher = $event"
      />
      <FormInput
        id="publishingYear"
        :label="$t('books.publishingYear')"
        :model-value="form.publishingYear || null"
        @update:model-value="form.publishingYear = $event"
        type="number"
      />
      <FormSelect
        id="category"
        :label="$t('books.category')"
        v-model="form.categoryId"
        :options="categories"
        required
      />
    </BaseModal>

    <!-- Delete Confirmation Modal -->
    <ConfirmModal
      :show="showDeleteModal"
      :title="$t('common.delete')"
      :message="$t('books.deleteConfirm')"
      @close="showDeleteModal = false"
      @confirm="confirmDelete"
    />
  </div>
</template>
