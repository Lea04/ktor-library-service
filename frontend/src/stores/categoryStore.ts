import { defineStore } from 'pinia';
import { categoryService } from '@/features/categories/services/categoryService';
import type { Category, CreateCategoryRequest } from '@/types';

export const useCategoryStore = defineStore('categories', {
  state: () => ({
    categories: [] as Category[],
    currentCategory: null as Category | null,
    loading: false,
  }),
  actions: {
    async fetchAll(params?: { name?: string; page?: number; size?: number }) {
      this.loading = true;
      try {
        this.categories = await categoryService.getAll(params);
      } finally {
        this.loading = false;
      }
    },
    async fetchById(id: number) {
      this.loading = true;
      try {
        this.currentCategory = await categoryService.getById(id);
      } finally {
        this.loading = false;
      }
    },
    async createCategory(data: CreateCategoryRequest) {
      const newCategory = await categoryService.create(data);
      this.categories.push(newCategory);
      return newCategory;
    },
    async updateCategory(id: number, data: CreateCategoryRequest) {
      const updatedCategory = await categoryService.update(id, data);
      const index = this.categories.findIndex(c => c.id === id);
      if (index !== -1) {
        this.categories[index] = updatedCategory;
      }
      return updatedCategory;
    },
    async deleteCategory(id: number) {
      await categoryService.delete(id);
      this.categories = this.categories.filter(c => c.id !== id);
    }
  }
});
