<script setup lang="ts">
defineProps<{
  message: string | null;
  title?: string;
}>();

defineEmits<{
  (e: 'close'): void;
}>();
</script>

<template>
  <div v-if="message" class="alert alert-danger alert-dismissible fade show" role="alert">
    <strong v-if="title">{{ title }}:</strong>
    {{ message }}
    <button type="button" class="btn-close" @click="$emit('close')" :aria-label="$t('common.close')"></button>
  </div>
</template>
