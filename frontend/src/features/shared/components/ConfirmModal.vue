<script setup lang="ts">
import BaseModal from './BaseModal.vue';

defineProps<{
  show: boolean;
  title: string;
  message: string;
  confirmVariant?: string;
}>();

defineEmits<{
  (e: 'close'): void;
  (e: 'confirm'): void;
}>();
</script>

<template>
  <BaseModal
    :show="show"
    :title="title"
    @close="$emit('close')"
    @submit="$emit('confirm')"
  >
    <p>{{ message }}</p>
    
    <template #footer>
      <button type="button" class="btn btn-secondary" @click="$emit('close')">{{ $t('common.cancel') }}</button>
      <button type="button" :class="['btn', `btn-${confirmVariant || 'danger'}`]" @click="$emit('confirm')">
        {{ $t('common.confirm') }}
      </button>
    </template>
  </BaseModal>
</template>
