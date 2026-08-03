import api from '../config/api';
import type { Audiobook } from '../models/types';

export const fetchAudiobooks = async () => {
  const { data } = await api.get<Audiobook[]>('/audiobook/all-audiobooks');
  return data;
};

export const searchAudiobooks = async (query: string) => {
  const { data } = await api.get<Audiobook[]>('/audiobook/search', {
    params: { query },
  });
  return data;
};

export const fetchAudiobook = async (id: number) => {
  const { data } = await api.get<Audiobook>(`/audiobook/view-audio/${id}`);
  return data;
};

