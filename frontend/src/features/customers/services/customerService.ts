import api from '@/api/axios';
import type { Customer, CreateCustomerRequest, UpdateCustomerRequest } from '@/types';

export const customerService = {
  getAll: (params?: { page?: number; size?: number; email?: string; name?: string }) =>
    api.get<Customer[]>('/customers', { params }).then((res) => res.data),
  getById: (id: number) => api.get<Customer>(`/customers/${id}`).then(res => res.data),
  create: (data: CreateCustomerRequest) => api.post<Customer>('/customers', data).then(res => res.data),
  update: (id: number, data: UpdateCustomerRequest) => api.put<Customer>(`/customers/${id}`, data).then(res => res.data),
  delete: (id: number) => api.delete(`/customers/${id}`)
};
