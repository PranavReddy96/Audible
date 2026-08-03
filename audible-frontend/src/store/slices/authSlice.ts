import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import type { Customer } from '../../models/types';
import {
  loginCustomer,
  registerCustomer,
  forgotPassword as forgotPasswordService
} from '../../services/customerService';
import type { 
  LoginPayload, 
  RegisterPayload, 
  ForgotPasswordPayload 
} from '../../services/customerService';

interface AuthState {
  customer: Customer | null;
  token: string | null;
  status: 'idle' | 'loading' | 'succeeded' | 'failed';
  error?: string;
}

const initialState: AuthState = {
  customer: null,
  token: localStorage.getItem('audible_token'),
  status: 'idle',
};

export const register = createAsyncThunk(
  'auth/register',
  async (payload: RegisterPayload, { rejectWithValue }) => {
    try {
      return await registerCustomer(payload);
    } catch (err: any) {
      const message = err.response?.data?.message || 'Registration failed';
      return rejectWithValue(message);
    }
  }
);

export const login = createAsyncThunk(
  'auth/login',
  async (payload: LoginPayload, { rejectWithValue }) => {
    try {
      const response = await loginCustomer(payload);
      return response;
    } catch (err: any) {
      const message = err.response?.data?.message || 'Invalid username or password';
      return rejectWithValue(message);
    }
  }
);

export const forgotPassword = createAsyncThunk(
  'auth/forgotPassword',
  async (payload: ForgotPasswordPayload, { rejectWithValue }) => {
    try {
      return await forgotPasswordService(payload);
    } catch (err: any) {
      const message = err.response?.data?.message || 'Failed to process password reset';
      return rejectWithValue(message);
    }
  }
);

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    logout(state) {
      state.customer = null;
      state.token = null;
      state.status = 'idle';
      state.error = undefined;
      localStorage.removeItem('audible_token');
    },
    restoreSession(state, action) {
      state.customer = action.payload.customer;
      state.token = action.payload.token;
      state.status = 'succeeded';
    },
    clearError(state) {
      state.error = undefined;
    }
  },
  extraReducers: (builder) => {
    // Register
    builder.addCase(register.pending, (state) => {
      state.status = 'loading';
      state.error = undefined;
    })
    .addCase(register.fulfilled, (state, action) => {
      state.status = 'succeeded';
      state.customer = action.payload;
    })
    .addCase(register.rejected, (state, action) => {
      state.status = 'failed';
      state.error = action.payload as string;
    })

    // Login
    .addCase(login.pending, (state) => {
      state.status = 'loading';
      state.error = undefined;
    })
    .addCase(login.fulfilled, (state, action) => {
      state.status = 'succeeded';
      state.customer = action.payload.customer;
      state.token = action.payload.token;
      localStorage.setItem('audible_token', action.payload.token);
    })
    .addCase(login.rejected, (state, action) => {
      state.status = 'failed';
      state.error = action.payload as string;
    })

    // Forgot Password
    .addCase(forgotPassword.pending, (state) => {
      state.status = 'loading';
      state.error = undefined;
    })
    .addCase(forgotPassword.fulfilled, (state) => {
      state.status = 'succeeded';
    })
    .addCase(forgotPassword.rejected, (state, action) => {
      state.status = 'failed';
      state.error = action.payload as string;
    });
  }
});

export const { logout, restoreSession, clearError } = authSlice.actions;
export default authSlice.reducer;