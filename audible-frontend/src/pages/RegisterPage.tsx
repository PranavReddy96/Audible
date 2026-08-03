import React, { FormEvent } from 'react';
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { loginCustomer, registerCustomer, forgotPassword as forgotPasswordService, checkUsernameAvailability } from '../services/customerService';
import useAppDispatch from '../hooks/useAppDispatch';
import { register } from '../store/slices/authSlice';

const RegisterPage = () => {
  const dispatch = useAppDispatch();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    username: '',
    password: '',
    confirmPassword: '',
  });
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [isCheckingUsername, setIsCheckingUsername] = useState(false);

  const validate = async () => {
    const newErrors: Record<string, string> = {};

    if (form.fullName.length < 3 || form.fullName.length > 50) {
      newErrors.fullName = "Full name must be 3-50 characters";
    }
    if (!/^[a-zA-Z ]+$/.test(form.fullName)) {
      newErrors.fullName = "Full name can only contain letters and spaces";
    }

    if (!/^[a-zA-Z0-9_]{3,30}$/.test(form.username)) {
      newErrors.username = "Username must be 3-30 alphanumeric characters or underscores";
    } else {
      // Only check username availability if format is valid
      try {
        setIsCheckingUsername(true);
        const { available, message } = await checkUsernameAvailability(form.username);
        if (!available) {
          newErrors.username = message || 'Username is already taken';
        }
      } catch (error) {
        console.error('Error checking username:', error);
        newErrors.username = 'Error checking username availability';
      } finally {
        setIsCheckingUsername(false);
      }
    }

    if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,16}$/.test(form.password)) {
      newErrors.password = "Password must be 8-16 chars with uppercase, lowercase, digit, and special char";
    }

    if (form.password !== form.confirmPassword) {
      newErrors.confirmPassword = "Passwords do not match";
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    const isValid = await validate();
    if (!isValid) return;

    const result = await dispatch(register(form));
    if (register.fulfilled.match(result)) {
      navigate('/login');
    }
  };

  return (
    <div className="mx-auto max-w-2xl rounded-3xl bg-white p-8 shadow-xl">
      <h2 className="text-2xl font-semibold text-slate-900">Create your Audible account</h2>
      <p className="mt-2 text-sm text-slate-500">Register to explore, purchase, and listen to audiobooks.</p>

      <form className="mt-6 grid gap-5 md:grid-cols-2" onSubmit={handleSubmit}>
        <div className="md:col-span-2">
          <label className="text-sm font-medium text-slate-600">Full Name</label>
          <input
            type="text"
            value={form.fullName}
            onChange={(e) => setForm((prev) => ({ ...prev, fullName: e.target.value }))}
            className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-slate-700 focus:border-brand-500 focus:outline-none"
            required
          />
          {errors.fullName && <p className="mt-1 text-sm text-red-500">{errors.fullName}</p>}
        </div>
        <div>
          <label className="text-sm font-medium text-slate-600">Email</label>
          <input
            type="email"
            value={form.email}
            onChange={(e) => setForm((prev) => ({ ...prev, email: e.target.value }))}
            className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-slate-700 focus:border-brand-500 focus:outline-none"
            required
          />
          {errors.email && <p className="mt-1 text-sm text-red-500">{errors.email}</p>}
        </div>
        <div>
          <label className="text-sm font-medium text-slate-600">Username</label>
          <div className="relative">
            <input
              type="text"
              value={form.username}
              onChange={(e) => setForm((prev) => ({ ...prev, username: e.target.value }))}
              className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-slate-700 focus:border-brand-500 focus:outline-none"
              required
              disabled={isCheckingUsername}
            />
            {isCheckingUsername && (
              <div className="absolute right-3 top-1/2 -translate-y-1/2">
                <div className="h-5 w-5 animate-spin rounded-full border-2 border-brand-500 border-t-transparent"></div>
              </div>
            )}
          </div>
          {errors.username && <p className="mt-1 text-sm text-red-500">{errors.username}</p>}
        </div>
        <div className="md:col-span-2">
          <label className="text-sm font-medium text-slate-600">Password</label>
          <input
            type="password"
            value={form.password}
            onChange={(e) => setForm((prev) => ({ ...prev, password: e.target.value }))}
            className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-slate-700 focus:border-brand-500 focus:outline-none"
            required
          />
          {errors.password && <p className="mt-1 text-sm text-red-500">{errors.password}</p>}
        </div>
        <div className="md:col-span-2">
          <label className="text-sm font-medium text-slate-600">Confirm Password</label>
          <input
            type="password"
            value={form.confirmPassword}
            onChange={(e) => setForm((prev) => ({ ...prev, confirmPassword: e.target.value }))}
            className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-slate-700 focus:border-brand-500 focus:outline-none"
            required
          />
          {errors.confirmPassword && <p className="mt-1 text-sm text-red-500">{errors.confirmPassword}</p>}
        </div>
        <button
          type="submit"
          className="md:col-span-2 rounded-xl bg-brand-600 py-3 text-center text-base font-semibold text-white hover:bg-brand-500"
        >
          Register
        </button>
      </form>

      <p className="mt-6 text-center text-sm text-slate-500">
        Already have an account?{' '}
        <Link to="/login" className="text-brand-600 hover:underline">
          Sign in
        </Link>
      </p>
    </div>
  );
};

export default RegisterPage;

