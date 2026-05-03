<script setup lang="ts">
defineProps<{
  id: string;
  label: string;
  modelValue: string | number | null;
  type?: string;
  required?: boolean;
  helpText?: string;
  error?: string;
}>();

defineEmits<{
  (e: 'update:modelValue', value: any): void;
}>();
</script>

<template>
  <div class="mb-3">
    <label :for="id" class="form-label">
      {{ label }} <span v-if="required">*</span>
      <small v-if="helpText" class="text-muted">({{ helpText }})</small>
    </label>
    <input
      :type="type || 'text'"
      class="form-control"
      :class="{ 'is-invalid': !!error }"
      :id="id"
      :value="modelValue"
      @input="$emit('update:modelValue', ($event.target as HTMLInputElement).value)"
      :required="required"
    >
    <div v-if="error" class="invalid-feedback">
      {{ error }}
    </div>
  </div>
</template>
