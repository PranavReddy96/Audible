import api from '../config/api';
import type { Cart } from '../models/types';

export const fetchCart = async (customerId: number) => {
  const { data } = await api.get<Cart>(`/cart/viewcart/${customerId}`);
  return data;
};

export const addToCart = async (customerId: number, audioId: number) => {
  const { data } = await api.post<Cart>(`/cart/addtocart/${customerId}/${audioId}`);
  return data;
};

export const removeFromCart = async (customerId: number, audioId: number) => {
  const { data } = await api.delete<Cart>(`/cart/delete/${customerId}/${audioId}`);
  return data;
};

export const clearCart = async (customerId: number) => {
  await api.delete(`/cart/clear/${customerId}`);
};

