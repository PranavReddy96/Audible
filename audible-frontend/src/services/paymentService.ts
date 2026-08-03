import api from '../config/api';
import type { PaymentCard, Audiobook } from '../models/types';

export interface PaymentRequest {
  cardToken: string;
  amount: number;
  cvv: number;
}

export const listCards = async (customerId: number) => {
  const { data } = await api.get<PaymentCard[]>(`/payment/viewcards/${customerId}`);
  return data;
};

export const addCard = async (customerId: number, card: PaymentCard) => {
  const { data } = await api.post<PaymentCard>(`/payment/addcard/${customerId}`, card);
  return data;
};

export const payForCart = async (customerId: number, amount: number, payload: PaymentRequest) => {
  const { data } = await api.post<number>(`/payment/pay/${customerId}/${amount}`, payload);
  return data;
};

export const getDiscountedPrice = async (customerId: number, amount: number) => {
  const { data } = await api.post<number>(`/payment/discounted-price/${customerId}`, { amount });
  return data;
};

export const orderedAudiobooks = async (customerId: number) => {
  const { data } = await api.get<Audiobook[]>(`/payment/ordered-audiobooks/${customerId}`);
  return data;
};

