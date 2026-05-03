import { defineStore } from 'pinia';
import { bookService } from '@/features/books/services/bookService';
import type { Book, CreateBookRequest, UpdateBookRequest } from '@/types';

export const useBookStore = defineStore('books', {
  state: () => ({
    books: [] as Book[],
    currentBook: null as Book | null,
    loading: false,
  }),
  actions: {
    async fetchAll(params?: { page?: number; size?: number; title?: string; author?: string }) {
      this.loading = true;
      try {
        this.books = await bookService.getAll(params);
      } finally {
        this.loading = false;
      }
    },
    async fetchById(id: number) {
      this.loading = true;
      try {
        this.currentBook = await bookService.getById(id);
      } finally {
        this.loading = false;
      }
    },
    async createBook(data: CreateBookRequest) {
      const newBook = await bookService.create(data);
      this.books.push(newBook);
      return newBook;
    },
    async updateBook(id: number, data: UpdateBookRequest) {
      const updatedBook = await bookService.update(id, data);
      const index = this.books.findIndex(b => b.id === id);
      if (index !== -1) {
        this.books[index] = updatedBook;
      }
      if (this.currentBook?.id === id) {
        this.currentBook = updatedBook;
      }
      return updatedBook;
    },
    async deleteBook(id: number) {
      await bookService.delete(id);
      this.books = this.books.filter(b => b.id !== id);
      if (this.currentBook?.id === id) {
        this.currentBook = null;
      }
    }
  }
});
