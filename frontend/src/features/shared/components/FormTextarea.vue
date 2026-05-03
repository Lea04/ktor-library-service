<script setup lang="ts">
defineProps<{
  id: string;
  label: string;
  modelValue: string | null;
  required?: boolean;
  helpText?: string;
  rows?: number;
}>();

defineEmits<{
  (e: 'update:modelValue', value: string): void;
}>();
</script>

<template>
  <div class="mb-3">
    <label :for="id" class="form-label">
      {{ label }} <span v-if="required">*</span>
      <small v-if="helpText" class="text-muted">({{ helpText }})</small>
    </label>
    <textarea
      class="form-control"
      :id="id"
      :value="modelValue || ''"
      @input="$emit('update:modelValue', ($event.target as HTMLTextAreaElement).value)"
      :required="required"
      :rows="rows || 3"
    ></textarea>
  </div>
</template>
