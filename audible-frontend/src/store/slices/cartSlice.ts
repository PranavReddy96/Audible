import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';
import type { Cart } from '../../models/types';
import { addToCart, fetchCart, removeFromCart } from '../../services/cartService';

interface CartState {
  data: Cart | null;
  isLoading: boolean;
  error?: string;
}

const initialState: CartState = {
  data: null,
  isLoading: false,
};

export const loadCart = createAsyncThunk('cart/load', async (customerId: number) => {
  return fetchCart(customerId);
});

export const addCartItem = createAsyncThunk(
  'cart/add',
  async ({ customerId, audioId }: { customerId: number; audioId: number }) => addToCart(customerId, audioId),
);

export const removeCartItem = createAsyncThunk(
  'cart/remove',
  async ({ customerId, audioId }: { customerId: number; audioId: number }) => removeFromCart(customerId, audioId),
);

const cartSlice = createSlice({
  name: 'cart',
  initialState,
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(loadCart.pending, (state) => {
        state.isLoading = true;
      })
      .addCase(loadCart.fulfilled, (state, action) => {
        state.data = action.payload;
        state.isLoading = false;
      })
      .addCase(loadCart.rejected, (state, action) => {
        state.isLoading = false;
        state.error = action.error.message;
      })
      .addCase(addCartItem.fulfilled, (state, action) => {
        state.data = action.payload;
      })
      .addCase(removeCartItem.fulfilled, (state, action) => {
        state.data = action.payload;
      });
  },
});

export default cartSlice.reducer;

