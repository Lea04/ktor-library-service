import api from '@/api/axios';

export interface LoginCredentials {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
}

export const authService = {
  login: (credentials: LoginCredentials) => 
    api.post<LoginResponse>('/login', credentials).then(res => res.data),
};
