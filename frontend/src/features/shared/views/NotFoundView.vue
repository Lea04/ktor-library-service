<script setup lang="ts">
import { useRouter } from 'vue-router';

const router = useRouter();
</script>

<template>
  <div class="container text-center py-5">
    <div class="row justify-content-center">
      <div class="col-md-6">
        <div class="display-1 text-muted mb-4">404</div>
        <i class="bi bi-exclamation-triangle display-4 text-warning mb-4" aria-hidden="true"></i>
        <h1 class="h2 mb-3">{{ $t('common.pageNotFound') }}</h1>
        <p class="lead text-muted mb-5">
          {{ $t('common.pageNotFoundDescription') }}
        </p>
        <button class="btn btn-primary" @click="router.push('/')">
          <i class="bi bi-house-door me-2" aria-hidden="true"></i>
          {{ $t('common.backToHome') }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.display-1 {
  font-weight: 700;
  letter-spacing: -2px;
}
</style>
