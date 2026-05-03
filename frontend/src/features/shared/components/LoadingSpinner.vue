<script setup lang="ts">
defineProps<{
  loading: boolean;
}>();
</script>

<template>
  <div v-if="loading" class="text-center my-4">
    <div class="spinner-border text-primary" role="status">
      <span class="visually-hidden">{{ $t('common.loading') }}</span>
    </div>
  </div>
</template>
