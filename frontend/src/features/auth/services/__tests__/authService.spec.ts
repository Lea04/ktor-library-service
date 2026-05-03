import { describe, it, expect, vi } from 'vitest';
import { authService } from '../authService';
import api from '@/api/axios';

// Mock axios instance
vi.mock('@/api/axios', () => ({
  default: {
    post: vi.fn()
  }
}));

describe('authService', () => {
  it('should execute login successfully and return data', async () => {
    const mockResponse = { token: 'fake-token-123' };
    (api.post as any).mockResolvedValue({ data: mockResponse });

    const credentials = { email: 'test@example.com', password: 'password123' };
    const result = await authService.login(credentials);

    expect(api.post).toHaveBeenCalledWith('/login', credentials);
    expect(result).toEqual(mockResponse);
  });

  it('should throw an error if the API call fails', async () => {
    const mockError = new Error('Network Error');
    (api.post as any).mockRejectedValue(mockError);

    const credentials = { email: 'test@example.com', password: 'password123' };
    
    await expect(authService.login(credentials)).rejects.toThrow('Network Error');
  });
});
