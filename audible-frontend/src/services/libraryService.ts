import api from '../config/api';
import type { Audiobook } from '../models/types';

export const fetchLibrary = async (customerId: number) => {
    const { data } = await api.get<Audiobook[]>(`/library/${customerId}`);
    return data;
};

export const addToLibrary = async (customerId: number, audioId: number) => {
    await api.post(`/library/add/${customerId}/${audioId}`);
};

export const addCartToLibrary = async (customerId: number) => {
    await api.post(`/library/add-cart/${customerId}`);
};

export const removeFromLibrary = async (customerId: number, audioId: number) => {
    await api.delete(`/library/delete/${customerId}/${audioId}`);
};
