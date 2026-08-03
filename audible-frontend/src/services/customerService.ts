import api from '../config/api';
import type {
  Customer,
} from '../models/types';

export interface RegisterPayload {
  fullName: string;
  email: string;
  username: string;
  password: string;
  confirmPassword: string;
}

export interface LoginPayload {
  username: string;
  password: string;
}

export interface ForgotPasswordPayload {
  fullName: string;
  email: string;
  username: string;
  password: string;
}

export interface ChangePasswordPayload {
  email: string;
  username: string;
  oldPassword: string;
  newPassword: string;
  confirmPassword: string;
}

export const registerCustomer = async (payload: RegisterPayload) => {
  const { data } = await api.post<Customer>('/customer/register', payload);
  return data;
};

export const loginCustomer = async (payload: LoginPayload) => {
  const { data } = await api.post('/customer/login', payload);
  return data;
};

export const fetchProfile = async (customerId: number) => {
  const { data } = await api.get<Customer>(`/customer/view-profile/${customerId}`);
  return data;
};

export const forgotPassword = async (payload: ForgotPasswordPayload) => {
  const { data } = await api.post('/customer/forgot-password', payload);
  return data;
};

export const changePassword = async (payload: ChangePasswordPayload) => {
  const { data } = await api.put('/customer/change-password', payload);
  return data;
};

export const checkUsernameAvailability = async (username: string) => {
  try {
    await api.get(`/customer/check-username?username=${encodeURIComponent(username)}`);
    return { available: true };
  } catch (error: any) {
    if (error.response?.status === 409) {
      return { available: false, message: 'Username is already taken' };
    }
    throw error;
  }
};

