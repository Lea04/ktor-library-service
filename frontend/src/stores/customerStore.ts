import { defineStore } from 'pinia';
import { customerService } from '@/features/customers/services/customerService';
import type { Customer, CreateCustomerRequest, UpdateCustomerRequest } from '@/types';

export const useCustomerStore = defineStore('customers', {
  state: () => ({
    customers: [] as Customer[],
    currentCustomer: null as Customer | null,
    loading: false,
  }),
  actions: {
    async fetchAll(params?: { name?: string; email?: string }) {
      this.loading = true;
      try {
        this.customers = await customerService.getAll(params);
      } finally {
        this.loading = false;
      }
    },
    async fetchById(id: number) {
      this.loading = true;
      try {
        this.currentCustomer = await customerService.getById(id);
      } finally {
        this.loading = false;
      }
    },
    async createCustomer(data: CreateCustomerRequest) {
      const newCustomer = await customerService.create(data);
      this.customers.push(newCustomer);
      return newCustomer;
    },
    async updateCustomer(id: number, data: UpdateCustomerRequest) {
      const updatedCustomer = await customerService.update(id, data);
      const index = this.customers.findIndex(c => c.id === id);
      if (index !== -1) {
        this.customers[index] = updatedCustomer;
      }
      if (this.currentCustomer?.id === id) {
        this.currentCustomer = updatedCustomer;
      }
      return updatedCustomer;
    },
    async deleteCustomer(id: number) {
      await customerService.delete(id);
      this.customers = this.customers.filter(c => c.id !== id);
      if (this.currentCustomer?.id === id) {
        this.currentCustomer = null;
      }
    }
  }
});
