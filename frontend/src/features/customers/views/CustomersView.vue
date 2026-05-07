<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue';
import { debounce } from '@/utils/debounce';
import { CUSTOMER_PAGE_SIZE as size } from '@/config/constants';
import type { Customer, CreateCustomerRequest, UpdateCustomerRequest, ApiError } from '@/types';
import { useAuthStore } from '@/stores/auth';
import { useErrorStore } from '@/stores/error';
import { useCustomerStore } from '@/stores/customerStore';
import { useI18n } from 'vue-i18n';
import BaseModal from '@/features/shared/components/BaseModal.vue';
import LoadingSpinner from '@/features/shared/components/LoadingSpinner.vue';
import SuccessAlert from '@/features/shared/components/SuccessAlert.vue';
import FormInput from '@/features/shared/components/FormInput.vue';
import ConfirmModal from '@/features/shared/components/ConfirmModal.vue';

const authStore = useAuthStore();
const errorStore = useErrorStore();
const customerStore = useCustomerStore();
const { t } = useI18n();

const customers = computed(() => customerStore.customers);
const loading = computed(() => customerStore.loading);
const successMessage = ref('');

// Filter state
const filterName = ref('');
const filterEmail = ref('');
const page = ref(1);

// Modal state
const showModal = ref(false);
const showDeleteModal = ref(false);
const isEditing = ref(false);
const currentCustomerId = ref<number | null>(null);

// Form state
const form = ref<CreateCustomerRequest>({
  name: '',
  email: '',
  password: ''
});

const emailError = ref('');

const validateEmail = (email: string) => {
  if (!email) {
    emailError.value = t('errors.FIELD_REQUIRED');
    return false;
  }
  const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!re.test(email)) {
    emailError.value = t('errors.INVALID_EMAIL');
    return false;
  }
  emailError.value = '';
  return true;
};

const debouncedValidateEmail = debounce(validateEmail, 500);

watch(() => form.value.email, (newEmail) => {
  if (newEmail !== undefined) {
    debouncedValidateEmail(newEmail);
  }
});

const loadCustomers = async () => {
  try {
    await customerStore.fetchAll({
      page: page.value,
      size: size,
      name: filterName.value || undefined,
      email: filterEmail.value || undefined
    });
  } catch (error) {
    const apiError = error as ApiError;
    console.error('Error loading customers:', apiError.message);
  }
};

const handleFilter = () => {
  page.value = 1;
  loadCustomers();
};

const debouncedFilter = debounce(handleFilter, 300);

const nextPage = () => {
  page.value++;
  loadCustomers();
};

const prevPage = () => {
  if (page.value > 1) {
    page.value--;
    loadCustomers();
  }
};

onMounted(loadCustomers);

const openCreateModal = () => {
  isEditing.value = false;
  currentCustomerId.value = null;
  form.value = { name: '', email: '', password: '' };
  emailError.value = '';
  showModal.value = true;
  errorStore.clearError();
};

const openEditModal = (customer: Customer) => {
  isEditing.value = true;
  currentCustomerId.value = customer.id;
  form.value = {
    name: customer.name,
    email: customer.email,
    password: '' // Keep empty for update unless changed
  };
  emailError.value = '';
  showModal.value = true;
  errorStore.clearError();
};

const closeModal = () => {
  showModal.value = false;
};

const handleSubmit = async () => {
  errorStore.clearError();
  successMessage.value = '';
  
  if (!validateEmail(form.value.email)) {
    return;
  }
  
  try {
    if (isEditing.value && currentCustomerId.value) {
      // Update
      const updateData: UpdateCustomerRequest = {
        name: form.value.name,
        email: form.value.email
      };
      if (form.value.password) {
        updateData.password = form.value.password;
      }
      await customerStore.updateCustomer(currentCustomerId.value, updateData);
      successMessage.value = t('customers.updateSuccess');
    } else {
      // Create
      await customerStore.createCustomer(form.value);
      successMessage.value = t('customers.createSuccess');
    }
    
    closeModal();
    
    // Clear success message after 3 seconds
    setTimeout(() => {
      successMessage.value = '';
    }, 3000);
  } catch (error) {
    const apiError = error as ApiError;
    console.error('Operation failed:', apiError.message);
  }
};

const deleteCustomer = async (id: number) => {
  currentCustomerId.value = id;
  showDeleteModal.value = true;
};

const confirmDelete = async () => {
  if (currentCustomerId.value) {
    try {
      await customerStore.deleteCustomer(currentCustomerId.value);
      successMessage.value = t('customers.deleteSuccess');
      showDeleteModal.value = false;
      currentCustomerId.value = null;
      setTimeout(() => {
        successMessage.value = '';
      }, 3000);
    } catch (error) {
      const apiError = error as ApiError;
      console.error('Delete failed:', apiError.message);
    }
  }
};
</script>

<template>
  <div>
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2>{{ $t('customers.title') }}</h2>
      <button v-if="authStore.isAuthenticated" class="btn btn-primary" @click="openCreateModal">
        {{ $t('customers.newCustomer') }}
      </button>
    </div>

    <SuccessAlert :message="successMessage" @close="successMessage = ''" />

    <!-- Filters -->
    <div class="row g-3 mb-4">
      <div class="col-md-5">
        <input 
          v-model="filterName" 
          type="text" 
          class="form-control" 
          :placeholder="$t('customers.name')"
          :aria-label="$t('customers.searchByName')"
          @input="debouncedFilter"
        >
      </div>
      <div class="col-md-5">
        <input 
          v-model="filterEmail" 
          type="text" 
          class="form-control" 
          :placeholder="$t('customers.email')"
          :aria-label="$t('customers.email')"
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
      <div v-if="customers.length > 0" class="table-responsive">
        <table class="table table-hover shadow-sm">
          <thead class="table-light">
            <tr>
              <th>{{ $t('customers.name') }}</th>
              <th>{{ $t('customers.email') }}</th>
              <th v-if="authStore.isAuthenticated">{{ $t('common.actions') }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="customer in customers" :key="customer.id">
              <td>
                <router-link :to="{ name: 'customer-detail', params: { id: customer.id } }" class="text-decoration-none fw-bold">
                  {{ customer.name }}
                </router-link>
              </td>
              <td>{{ customer.email }}</td>
              <td v-if="authStore.isAuthenticated">
                <div class="btn-group btn-group-sm">
                  <button class="btn btn-outline-warning" @click="openEditModal(customer)">
                    {{ $t('common.edit') }}
                  </button>
                  <button class="btn btn-outline-danger" @click="deleteCustomer(customer.id)">
                    {{ $t('common.delete') }}
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div v-else class="alert alert-info">
        {{ $t('customers.noCustomers') }}
      </div>
    </template>

    <!-- Pagination -->
    <div v-if="!loading && (customers.length > 0 || page > 1)" class="d-flex justify-content-center mt-4">
      <nav>
        <ul class="pagination">
          <li class="page-item" :class="{ disabled: page === 1 }">
            <button class="page-link" @click="prevPage">{{ $t('common.previous') }}</button>
          </li>
          <li class="page-item disabled">
            <span class="page-link">{{ page }}</span>
          </li>
          <li class="page-item" :class="{ disabled: customers.length < size }">
            <button class="page-link" @click="nextPage">{{ $t('common.next') }}</button>
          </li>
        </ul>
      </nav>
    </div>

    <!-- Modal -->
    <BaseModal
      :show="showModal"
      :title="isEditing ? $t('customers.editTitle') : $t('customers.newCustomer')"
      @close="closeModal"
      @submit="handleSubmit"
    >
      <FormInput
        id="name"
        :label="$t('customers.name')"
        v-model="form.name"
        required
      />
      <FormInput
        id="email"
        :label="$t('customers.email')"
        v-model="form.email"
        type="email"
        required
        :error="emailError"
      />
      <FormInput
        id="password"
        :label="$t('login.passwordLabel')"
        v-model="form.password"
        type="password"
        :required="!isEditing"
        :help-text="isEditing ? $t('customers.passwordHelp') : undefined"
      />
    </BaseModal>

    <!-- Delete Confirmation Modal -->
    <ConfirmModal
      :show="showDeleteModal"
      :title="$t('common.delete')"
      :message="$t('customers.deleteConfirm')"
      @close="showDeleteModal = false"
      @confirm="confirmDelete"
    />
  </div>
</template>

<style scoped>
.table th {
  font-weight: 600;
}

/* Optimization of the email column for narrow screens */
td {
  vertical-align: middle;
  word-break: break-word;
}

/* Prevents the action column from becoming too narrow */
.btn-group {
  white-space: nowrap;
}

@media (max-width: 576px) {
  .table {
    font-size: 0.9rem;
  }
  
  .btn-group-sm > .btn {
    padding: 0.25rem 0.4rem;
  }
}
</style>
