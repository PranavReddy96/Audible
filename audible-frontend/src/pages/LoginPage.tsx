import type { FormEvent } from 'react';
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import useAppDispatch from '../hooks/useAppDispatch';
import useAppSelector from '../hooks/useAppSelector';
import { login } from '../store/slices/authSlice';

const LoginPage = () => {
  const dispatch = useAppDispatch();
  const navigate = useNavigate();
  const { status, error } = useAppSelector((state) => state.auth);
  const [form, setForm] = useState({ username: '', password: '' });

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    const result = await dispatch(login(form));
    if (login.fulfilled.match(result)) {
      navigate('/home');
    }
  };

  return (
    <div className="mx-auto max-w-lg rounded-3xl bg-white p-8 shadow-xl">
      <h2 className="text-2xl font-semibold text-slate-900">Welcome back</h2>
      <p className="mt-1 text-sm text-slate-500">
        Access your audiobooks with your username and password.
      </p>
      <form className="mt-6 space-y-5" onSubmit={handleSubmit}>
        <div>
          <label className="text-sm font-medium text-slate-600">Username</label>
          <input
            type="text"
            value={form.username}
            onChange={(e) => setForm((prev) => ({ ...prev, username: e.target.value }))}
            className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-slate-700 focus:border-brand-500 focus:outline-none"
            required
          />
        </div>
        <div>
          <label className="text-sm font-medium text-slate-600">Password</label>
          <input
            type="password"
            value={form.password}
            onChange={(e) => setForm((prev) => ({ ...prev, password: e.target.value }))}
            className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-slate-700 focus:border-brand-500 focus:outline-none"
            required
          />
        </div>
        {error && <p className="text-sm text-red-500">{error}</p>}
        <button
          type="submit"
          disabled={status === 'loading'}
          className="w-full rounded-xl bg-brand-600 py-3 font-semibold text-white hover:bg-brand-500 disabled:opacity-60"
        >
          {status === 'loading' ? 'Authenticating...' : 'Login'}
        </button>
      </form>
      <div className="mt-6 flex justify-between text-sm text-slate-500">
        <Link to="/forgot-password" className="text-brand-600 hover:underline">
          Forgot password?
        </Link>
        <Link to="/register" className="text-brand-600 hover:underline">
          Create account
        </Link>
      </div>
    </div>
  );
};

export default LoginPage;

