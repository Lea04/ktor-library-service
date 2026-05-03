<script setup lang="ts">
defineProps<{
  id: string;
  label: string;
  modelValue: string | number | null;
  options: { id: string | number; name: string }[];
  required?: boolean;
  helpText?: string;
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
    <select
      class="form-select"
      :id="id"
      :value="modelValue"
      @change="$emit('update:modelValue', ($event.target as HTMLSelectElement).value)"
      :required="required"
    >
      <option v-for="option in options" :key="option.id" :value="option.id">
        {{ option.name }}
      </option>
    </select>
  </div>
</template>
