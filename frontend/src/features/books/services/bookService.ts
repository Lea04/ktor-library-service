import api from '@/api/axios';
import type { Book, CreateBookRequest, UpdateBookRequest } from '@/types';

export const bookService = {
  getAll: (params?: { page?: number; size?: number; title?: string; author?: string }) =>
    api.get<Book[]>('/books', { params }).then((res) => res.data),
  getById: (id: number) => api.get<Book>(`/books/${id}`).then(res => res.data),
  create: (data: CreateBookRequest) => api.post<Book>('/books', data).then(res => res.data),
  update: (id: number, data: UpdateBookRequest) => api.put<Book>(`/books/${id}`, data).then(res => res.data),
  delete: (id: number) => api.delete(`/books/${id}`)
};
