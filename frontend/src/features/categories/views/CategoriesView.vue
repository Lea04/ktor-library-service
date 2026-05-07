<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue';
import { debounce } from '@/utils/debounce';
import { CATEGORY_PAGE_SIZE as size } from '@/config/constants';
import type { Category, CreateCategoryRequest, ApiError } from '@/types';
import { useAuthStore } from '@/stores/auth';
import { useErrorStore } from '@/stores/error';
import { useCategoryStore } from '@/stores/categoryStore';
import { useI18n } from 'vue-i18n';
import BaseModal from '@/features/shared/components/BaseModal.vue';
import LoadingSpinner from '@/features/shared/components/LoadingSpinner.vue';
import SuccessAlert from '@/features/shared/components/SuccessAlert.vue';
import FormInput from '@/features/shared/components/FormInput.vue';
import FormTextarea from '@/features/shared/components/FormTextarea.vue';
import ConfirmModal from '@/features/shared/components/ConfirmModal.vue';

const authStore = useAuthStore();
const errorStore = useErrorStore();
const categoryStore = useCategoryStore();
const { t } = useI18n();

const categories = computed(() => categoryStore.categories);
const loading = computed(() => categoryStore.loading);
const successMessage = ref('');

// Filter state
const filterName = ref('');
const page = ref(1);

// Modal state
const showModal = ref(false);
const showDeleteModal = ref(false);
const isEditing = ref(false);
const currentCategoryId = ref<number | null>(null);

// Form errors
const nameError = ref('');

const validateName = (val: string) => {
  if (!val || !val.trim()) {
    nameError.value = t('errors.FIELD_REQUIRED');
    return false;
  }
  nameError.value = '';
  return true;
};

// Form state
const form = ref<CreateCategoryRequest>({
  name: '',
  description: ''
});

const debouncedValidateName = debounce(validateName, 500);

watch(() => form.value.name, debouncedValidateName);

const loadCategories = async () => {
  try {
    await categoryStore.fetchAll({
      page: page.value,
      size: size,
      name: filterName.value || undefined
    });
  } catch (error) {
    const apiError = error as ApiError;
    console.error('Error loading categories:', apiError.message);
  }
};

const handleFilter = () => {
  page.value = 1;
  loadCategories();
};

const debouncedFilter = debounce(handleFilter, 300);

const nextPage = () => {
  page.value++;
  loadCategories();
};

const prevPage = () => {
  if (page.value > 1) {
    page.value--;
    loadCategories();
  }
};

onMounted(loadCategories);

const openCreateModal = () => {
  isEditing.value = false;
  currentCategoryId.value = null;
  form.value = { name: '', description: '' };
  nameError.value = '';
  showModal.value = true;
  errorStore.clearError();
};

const openEditModal = (category: Category) => {
  isEditing.value = true;
  currentCategoryId.value = category.id;
  form.value = {
    name: category.name,
    description: category.description || ''
  };
  nameError.value = '';
  showModal.value = true;
  errorStore.clearError();
};

const handleSubmit = async () => {
  errorStore.clearError();
  
  if (!validateName(form.value.name)) {
    return;
  }
  
  try {
    const payload: CreateCategoryRequest = {
      ...form.value,
      description: form.value.description?.trim() || null
    };

    if (isEditing.value && currentCategoryId.value) {
      await categoryStore.updateCategory(currentCategoryId.value, payload);
      successMessage.value = t('categories.updateSuccess');
    } else {
      await categoryStore.createCategory(payload);
      successMessage.value = t('categories.createSuccess');
    }
    showModal.value = false;
    setTimeout(() => (successMessage.value = ''), 3000);
  } catch (error) {
    const apiError = error as ApiError;
    console.error('Error saving category:', apiError.message);
  }
};

const deleteCategory = async (id: number) => {
  currentCategoryId.value = id;
  showDeleteModal.value = true;
};

const confirmDelete = async () => {
  if (currentCategoryId.value) {
    try {
      await categoryStore.deleteCategory(currentCategoryId.value);
      successMessage.value = t('categories.deleteSuccess');
      showDeleteModal.value = false;
      currentCategoryId.value = null;
      setTimeout(() => (successMessage.value = ''), 3000);
    } catch (error) {
      const apiError = error as ApiError;
      console.error('Error deleting category:', apiError.message);
    }
  }
};
</script>

<template>
  <div>
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2>{{ $t('categories.title') }}</h2>
      <button v-if="authStore.isAuthenticated" class="btn btn-primary" @click="openCreateModal">
        {{ $t('categories.newCategory') }}
      </button>
    </div>

    <SuccessAlert :message="successMessage" @close="successMessage = ''" />

    <!-- Filters -->
    <div class="row g-3 mb-4">
      <div class="col-md-10">
        <input 
          v-model="filterName" 
          type="text" 
          class="form-control" 
          :placeholder="$t('categories.name')"
          :aria-label="$t('categories.searchByName')"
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
      <div v-if="categories.length > 0" class="row row-cols-1 row-cols-md-3 g-4">
        <div v-for="category in categories" :key="category.id" class="col">
          <div class="card h-100 shadow-sm">
            <div class="card-body">
              <h5 class="card-title">
                <router-link :to="{ name: 'category-detail', params: { id: category.id } }" class="text-decoration-none">
                  {{ category.name }}
                </router-link>
              </h5>
              <p v-if="category.description" class="card-text">{{ category.description }}</p>
              <p class="card-text text-muted">
                <small>{{ $t('categories.bookCount', { count: category.bookCount || 0 }) }}</small>
              </p>
            </div>
            <div v-if="authStore.isAuthenticated" class="card-footer bg-transparent border-top-0 d-flex gap-2">
              <button class="btn btn-outline-warning btn-sm" @click="openEditModal(category)">
                {{ $t('common.edit') }}
              </button>
              <button class="btn btn-outline-danger btn-sm" @click="deleteCategory(category.id)">
                {{ $t('common.delete') }}
              </button>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="alert alert-info">
        {{ $t('categories.noCategories') }}
      </div>
    </template>

    <!-- Pagination -->
    <div v-if="!loading && (categories.length > 0 || page > 1)" class="d-flex justify-content-center mt-4">
      <nav>
        <ul class="pagination">
          <li class="page-item" :class="{ disabled: page === 1 }">
            <button class="page-link" @click="prevPage">{{ $t('common.previous') }}</button>
          </li>
          <li class="page-item disabled">
            <span class="page-link">{{ page }}</span>
          </li>
          <li class="page-item" :class="{ disabled: categories.length < size }">
            <button class="page-link" @click="nextPage">{{ $t('common.next') }}</button>
          </li>
        </ul>
      </nav>
    </div>

    <!-- Modal -->
    <BaseModal
      :show="showModal"
      :title="isEditing ? $t('categories.editTitle') : $t('categories.newCategory')"
      @close="showModal = false"
      @submit="handleSubmit"
    >
      <FormInput
        id="name"
        :label="$t('categories.name')"
        v-model="form.name"
        required
        :error="nameError"
      />
      <FormTextarea
        id="description"
        :label="$t('categories.description')"
        :model-value="form.description || null"
        @update:model-value="form.description = $event"
      />
    </BaseModal>

    <!-- Delete Confirmation Modal -->
    <ConfirmModal
      :show="showDeleteModal"
      :title="$t('common.delete')"
      :message="$t('categories.deleteConfirm')"
      @close="showDeleteModal = false"
      @confirm="confirmDelete"
    />
  </div>
</template>
