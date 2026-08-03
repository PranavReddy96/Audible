import { useState } from 'react';
import type { FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { forgotPassword } from '../store/slices/authSlice';
import useAppDispatch from '../hooks/useAppDispatch';
import useAppSelector from '../hooks/useAppSelector';

const ForgotPasswordPage = () => {
  const dispatch = useAppDispatch();
  const navigate = useNavigate();
  const { status, error } = useAppSelector((state: any) => state.auth);
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    username: '',
    newPassword: '',
    confirmPassword: '',
  });
  const [errors, setErrors] = useState<Record<string, string>>({});

  const validateForm = (): boolean => {
    const newErrors: Record<string, string> = {};

    if (!form.fullName.trim()) {
      newErrors.fullName = 'Full name is required';
    } else if (!/^[A-Z][a-z]*(?:\s+[A-Z][a-z]*)*$/.test(form.fullName)) {
      newErrors.fullName = 'First letter of each word should be capital';
    }

    if (!form.email) {
      newErrors.email = 'Email is required';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
      newErrors.email = 'Please enter a valid email';
    }

    if (!form.username) {
      newErrors.username = 'Username is required';
    } else if (!/^[a-z0-9_]+$/.test(form.username)) {
      newErrors.username = 'Only lowercase letters, numbers, and underscores';
    }

    if (!form.newPassword) {
      newErrors.newPassword = 'Password is required';
    } else if (form.newPassword.length < 8) {
      newErrors.newPassword = 'Password must be at least 8 characters';
    } else if (!/(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]/.test(form.newPassword)) {
      newErrors.newPassword = 'Must include uppercase, lowercase, number, and special character';
    }

    if (form.newPassword !== form.confirmPassword) {
      newErrors.confirmPassword = 'Passwords do not match';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    
    if (!validateForm()) return;

    try {
      await dispatch(forgotPassword({
        fullName: form.fullName,
        email: form.email,
        username: form.username,
        password: form.newPassword
      })).unwrap();

      // Show success message and redirect
      alert('Password reset successful! Please login with your new password.');
      navigate('/login');
    } catch (error) {
      // Error is handled by the auth slice
      console.error('Password reset failed:', error);
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setForm(prev => ({ ...prev, [name]: value }));
    
    // Clear error when user starts typing
    if (errors[name as keyof typeof errors]) {
      setErrors(prev => ({ ...prev, [name]: '' }));
    }
  };

  return (
    <div className="mx-auto max-w-2xl rounded-3xl bg-white p-8 shadow-xl">
      <h2 className="text-2xl font-semibold text-slate-900">Reset Password</h2>
      <p className="mt-2 text-sm text-slate-500">
        Please provide your details to reset your password.
      </p>

      {error && (
        <div className="mt-4 rounded-lg bg-red-50 p-4 text-red-600">
          {error}
        </div>
      )}

      <form className="mt-6 space-y-4" onSubmit={handleSubmit}>
        {[
          { name: 'fullName', type: 'text', label: 'Full Name' },
          { name: 'email', type: 'email', label: 'Email' },
          { name: 'username', type: 'text', label: 'Username' },
          { name: 'newPassword', type: 'password', label: 'New Password' },
          { name: 'confirmPassword', type: 'password', label: 'Confirm New Password' },
        ].map(({ name, type, label }) => (
          <div key={name}>
            <label className="text-sm font-medium text-slate-600">
              {label}
              {['newPassword', 'confirmPassword'].includes(name) && (
                <span className="ml-1 text-xs text-slate-400">
                  (min 8 chars, 1 uppercase, 1 lowercase, 1 number, 1 special char)
                </span>
              )}
            </label>
            <input
              type={type}
              name={name}
              value={form[name as keyof typeof form]}
              onChange={handleChange}
              className={`mt-1 w-full rounded-xl border ${
                errors[name] ? 'border-red-500' : 'border-slate-200'
              } px-4 py-3 text-slate-700 focus:border-brand-500 focus:outline-none`}
              required
            />
            {errors[name] && (
              <p className="mt-1 text-sm text-red-600">{errors[name]}</p>
            )}
          </div>
        ))}

        <div className="pt-2">
          <button
            type="submit"
            disabled={status === 'loading'}
            className="w-full rounded-xl bg-brand-600 py-3 font-medium text-white hover:bg-brand-700 focus:outline-none focus:ring-2 focus:ring-brand-500 focus:ring-offset-2 disabled:opacity-50"
          >
            {status === 'loading' ? 'Resetting Password...' : 'Reset Password'}
          </button>
        </div>
      </form>

      <div className="mt-6 text-center text-sm">
        <button
          onClick={() => navigate('/login')}
          className="font-medium text-brand-600 hover:text-brand-500"
        >
          Back to Login
        </button>
      </div>
    </div>
  );
};

export default ForgotPasswordPage;