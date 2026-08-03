import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';
import type { Audiobook } from '../../models/types';
import { fetchAudiobooks } from '../../services/audiobookService';

interface CatalogState {
  items: Audiobook[];
  isLoading: boolean;
  error?: string;
  searchTerm: string;
}

const initialState: CatalogState = {
  items: [],
  isLoading: false,
  searchTerm: '',
};

export const loadAudiobooks = createAsyncThunk('catalog/load', async () => {
  return fetchAudiobooks();
});

const catalogSlice = createSlice({
  name: 'catalog',
  initialState,
  reducers: {
    setSearchTerm(state, action) {
      state.searchTerm = action.payload;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(loadAudiobooks.pending, (state) => {
        state.isLoading = true;
      })
      .addCase(loadAudiobooks.fulfilled, (state, action) => {
        state.items = action.payload;
        state.isLoading = false;
      })
      .addCase(loadAudiobooks.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.error.message;
      });
  },
});

export const { setSearchTerm } = catalogSlice.actions;
export default catalogSlice.reducer;

