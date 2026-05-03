export interface Book {
  id: number;
  title: string;
  author: string;
  publisher?: string | null;
  publishingYear?: number | null;
  categoryId: number;
  categoryName?: string;
}

export interface CreateBookRequest {
  title: string;
  author: string;
  publisher?: string | null;
  publishingYear?: number | null;
  categoryId: number;
}

export type UpdateBookRequest = CreateBookRequest;

export interface Category {
  id: number;
  name: string;
  description?: string | null;
  bookCount?: number;
}

export interface CreateCategoryRequest {
  name: string;
  description?: string | null;
}

export type UpdateCategoryRequest = CreateCategoryRequest;

export interface Customer {
  id: number;
  name: string;
  email: string;
}

export interface User {
  id: number;
  name: string;
  email: string;
}

export interface CreateCustomerRequest {
  name: string;
  email: string;
  password: string;
}

export interface UpdateCustomerRequest {
  name?: string | null;
  email: string;
  password?: string | null;
}

export interface ApiError {
  response?: {
    status: number;
    data: {
      code: string;
      message: string;
    };
  };
  message: string;
}
