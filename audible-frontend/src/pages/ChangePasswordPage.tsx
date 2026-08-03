import React, { FormEvent, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import useAuth from '../hooks/useAuth';
import useAppDispatch from '../hooks/useAppDispatch';
import { logout } from '../store/slices/authSlice';
import { changePassword } from '../services/customerService';

const ChangePasswordPage = () => {
  const { customer } = useAuth();
  const dispatch = useAppDispatch();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    oldPassword: '',
    newPassword: '',
    confirmPassword: '',
  });
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [success, setSuccess] = useState(false);
  const [loading, setLoading] = useState(false);

  const validate = () => {
    const newErrors: Record<string, string> = {};

    if (!form.oldPassword) {
      newErrors.oldPassword = "Old password is required";
    }

    if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,16}$/.test(form.newPassword)) {
      newErrors.newPassword = "Password must be 8-16 chars with uppercase, lowercase, digit, and special char";
    }

    if (form.newPassword !== form.confirmPassword) {
      newErrors.confirmPassword = "Passwords do not match";
    }

    if (form.oldPassword === form.newPassword) {
      newErrors.newPassword = "New password must be different from old password";
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();

    if (!customer) {
      setErrors({ general: "Please login to change password" });
      return;
    }

    if (!validate()) return;

    setLoading(true);
    setErrors({});

    try {
      await changePassword({
        email: customer.email,
        username: customer.username,
        oldPassword: form.oldPassword,
        newPassword: form.newPassword,
        confirmPassword: form.confirmPassword,
      });

      setSuccess(true);

      // Logout after 2 seconds
      setTimeout(() => {
        dispatch(logout());
        navigate('/login');
      }, 2000);

    } catch (error: any) {
      const errorMessage = error.response?.data?.message || error.message || 'Failed to change password';
      setErrors({ general: errorMessage });
    } finally {
      setLoading(false);
    }
  };

  if (!customer) {
    return (
      <div className="mx-auto max-w-xl rounded-3xl bg-white p-8 shadow-xl">
        <p className="text-center text-red-500">Please login to change your password.</p>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-xl rounded-3xl bg-white p-8 shadow-xl">
      <h2 className="text-2xl font-semibold text-slate-900">Change password</h2>
      <p className="mt-2 text-sm text-slate-500">Enhance your account security by updating your password.</p>

      <form className="mt-6 space-y-4" onSubmit={handleSubmit}>
        {errors.general && (
          <div className="rounded-xl bg-red-50 p-4 text-sm text-red-600">
            {errors.general}
          </div>
        )}

        {success && (
          <div className="rounded-xl bg-green-50 p-4 text-sm text-green-600">
            ✅ Password updated successfully! Logging you out for security...
          </div>
        )}

        <div>
          <label className="text-sm font-medium text-slate-600">Old Password</label>
          <input
            type="password"
            value={form.oldPassword}
            onChange={(e) => setForm((prev) => ({ ...prev, oldPassword: e.target.value }))}
            className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-slate-700 focus:border-brand-500 focus:outline-none"
            required
            disabled={loading || success}
          />
          {errors.oldPassword && <p className="mt-1 text-sm text-red-500">{errors.oldPassword}</p>}
        </div>

        <div>
          <label className="text-sm font-medium text-slate-600">New Password</label>
          <input
            type="password"
            value={form.newPassword}
            onChange={(e) => setForm((prev) => ({ ...prev, newPassword: e.target.value }))}
            className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-slate-700 focus:border-brand-500 focus:outline-none"
            required
            disabled={loading || success}
          />
          {errors.newPassword && <p className="mt-1 text-sm text-red-500">{errors.newPassword}</p>}
          <p className="mt-1 text-xs text-slate-400">
            Must be 8-16 characters with uppercase, lowercase, digit, and special character
          </p>
        </div>

        <div>
          <label className="text-sm font-medium text-slate-600">Confirm New Password</label>
          <input
            type="password"
            value={form.confirmPassword}
            onChange={(e) => setForm((prev) => ({ ...prev, confirmPassword: e.target.value }))}
            className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-slate-700 focus:border-brand-500 focus:outline-none"
            required
            disabled={loading || success}
          />
          {errors.confirmPassword && <p className="mt-1 text-sm text-red-500">{errors.confirmPassword}</p>}
        </div>

        <button
          type="submit"
          className="w-full rounded-xl bg-brand-600 py-3 font-semibold text-white hover:bg-brand-500 disabled:opacity-60"
          disabled={loading || success}
        >
          {loading ? 'Changing Password...' : 'Save changes'}
        </button>
      </form>
    </div>
  );
};

export default ChangePasswordPage;

