<script setup lang="ts">
import { ref, watch } from 'vue';
import { debounce } from '@/utils/debounce';
import { useAuthStore } from '@/stores/auth';
import { useErrorStore } from '@/stores/error';
import { useRouter } from 'vue-router';
import { storeToRefs } from 'pinia';
import { useI18n } from 'vue-i18n';
import FormInput from '@/features/shared/components/FormInput.vue';
import ErrorAlert from '@/features/shared/components/ErrorAlert.vue';

const authStore = useAuthStore();
const errorStore = useErrorStore();
const { message: error } = storeToRefs(errorStore);
const router = useRouter();
const { t } = useI18n();

const email = ref('');
const password = ref('');
const emailError = ref('');

const validateEmail = (val: string) => {
  if (!val) {
    emailError.value = t('errors.FIELD_REQUIRED');
    return false;
  }
  const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!re.test(val)) {
    emailError.value = t('errors.INVALID_EMAIL');
    return false;
  }
  emailError.value = '';
  return true;
};

const debouncedValidateEmail = debounce(validateEmail, 500);

watch(email, (newVal) => {
  debouncedValidateEmail(newVal);
});

const handleLogin = async () => {
  errorStore.clearError();
  
  if (!validateEmail(email.value)) {
    return;
  }
  
  const success = await authStore.login({
    email: email.value,
    password: password.value
  });
  
  if (success) {
    router.push({ name: 'books' });
  }
};
</script>

<template>
  <div class="row justify-content-center mt-5">
    <div class="col-md-4">
      <div class="card shadow">
        <div class="card-body">
          <h3 class="card-title text-center mb-4">{{ $t('login.title') }}</h3>
          <ErrorAlert :message="error || ''" @close="errorStore.clearError()" />
          <form @submit.prevent="handleLogin">
            <FormInput
              id="email"
              :label="$t('login.emailLabel')"
              v-model="email"
              type="email"
              required
              :error="emailError"
            />
            <FormInput
              id="password"
              :label="$t('login.passwordLabel')"
              v-model="password"
              type="password"
              required
            />
            <div class="d-grid">
              <button type="submit" class="btn btn-primary">{{ $t('login.submitButton') }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>
