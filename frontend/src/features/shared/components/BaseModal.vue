<script setup lang="ts">
import { useErrorStore } from '@/stores/error';
import ErrorAlert from './ErrorAlert.vue';
import { ref, watch, nextTick, onMounted, onUnmounted } from 'vue';

const props = defineProps<{
  show: boolean;
  title: string;
}>();

const emit = defineEmits<{
  (e: 'close'): void;
  (e: 'submit'): void;
}>();

const errorStore = useErrorStore();
const modalRef = ref<HTMLElement | null>(null);
const firstFocusable = ref<HTMLElement | null>(null);
const lastFocusable = ref<HTMLElement | null>(null);
let previouslyFocusedElement: HTMLElement | null = null;

const handleClose = () => {
  errorStore.clearError();
  emit('close');
};

const focusTrap = (e: KeyboardEvent) => {
  if (e.key === 'Tab') {
    if (e.shiftKey) { // Shift + Tab
      if (document.activeElement === firstFocusable.value) {
        lastFocusable.value?.focus();
        e.preventDefault();
      }
    } else { // Tab
      if (document.activeElement === lastFocusable.value) {
        firstFocusable.value?.focus();
        e.preventDefault();
      }
    }
  } else if (e.key === 'Escape') {
    handleClose();
  }
};

watch(() => props.show, async (isVisible) => {
  if (isVisible) {
    previouslyFocusedElement = document.activeElement as HTMLElement;
    await nextTick();
    if (modalRef.value) {
      const focusableElements = modalRef.value.querySelectorAll(
        'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'
      );
      if (focusableElements.length > 0) {
        firstFocusable.value = focusableElements[0] as HTMLElement;
        lastFocusable.value = focusableElements[focusableElements.length - 1] as HTMLElement;
        firstFocusable.value.focus();
      }
    }
    window.addEventListener('keydown', focusTrap);
  } else {
    window.removeEventListener('keydown', focusTrap);
    if (previouslyFocusedElement) {
      previouslyFocusedElement.focus();
    }
  }
});

onUnmounted(() => {
  window.removeEventListener('keydown', focusTrap);
});
</script>

<template>
  <div v-if="show" class="modal fade show d-block" tabindex="-1" style="background: rgba(0,0,0,0.5)" @click.self="handleClose" ref="modalRef" role="dialog" aria-modal="true">
    <div class="modal-dialog">
      <div class="modal-content shadow-lg">
        <div class="modal-header">
          <h5 class="modal-title">{{ title }}</h5>
          <button type="button" class="btn-close" @click="handleClose" :aria-label="$t('common.close')"></button>
        </div>
        <form @submit.prevent="$emit('submit')">
          <div class="modal-body">
            <ErrorAlert 
              :message="errorStore.message" 
              :title="$t('common.error')" 
              @close="errorStore.clearError()" 
              class="mb-3"
            />
            <slot></slot>
          </div>
          <div class="modal-footer">
            <slot name="footer">
              <button type="button" class="btn btn-secondary" @click="handleClose">
                {{ $t('common.cancel') }}
              </button>
              <button type="submit" class="btn btn-primary">
                {{ $t('common.save') }}
              </button>
            </slot>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<style scoped>
.modal {
  overflow-y: auto;
}
</style>
