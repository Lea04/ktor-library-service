<script setup lang="ts">
defineProps<{
  message: string;
}>();

defineEmits<{
  (e: 'close'): void;
}>();
</script>

<template>
  <div v-if="message" class="alert alert-success alert-dismissible fade show" role="alert">
    {{ message }}
    <button type="button" class="btn-close" @click="$emit('close')" :aria-label="$t('common.close')"></button>
  </div>
</template>
