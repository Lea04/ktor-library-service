import api from '@/api/axios';
import type { Category, CreateCategoryRequest, UpdateCategoryRequest } from '@/types';

export const categoryService = {
  getAll: (params?: { page?: number; size?: number; name?: string }) =>
    api.get<Category[]>('/categories', { params }).then((res) => res.data),
  getById: (id: number) => api.get<Category>(`/categories/${id}`).then(res => res.data),
  create: (data: CreateCategoryRequest) => api.post<Category>('/categories', data).then(res => res.data),
  update: (id: number, data: UpdateCategoryRequest) => api.put<Category>(`/categories/${id}`, data).then(res => res.data),
  delete: (id: number) => api.delete(`/categories/${id}`)
};
