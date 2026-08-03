import { Link } from 'react-router-dom';
import useAuth from '../hooks/useAuth';

const ProfilePage = () => {
  const { customer } = useAuth();

  if (!customer) {
    return <p className="text-center text-slate-500">Profile not available.</p>;
  }

  return (
    <div className="space-y-6 rounded-3xl bg-white p-8 shadow-xl">
      <div>
        <p className="text-sm uppercase tracking-wide text-slate-400">Account</p>
        <h2 className="text-3xl font-semibold text-slate-900">Welcome, {customer.fullName}</h2>
        <p className="text-sm text-slate-500">Manage your credentials and security settings.</p>
      </div>
      <div className="grid gap-6 md:grid-cols-2">
        <div className="rounded-2xl border border-slate-100 p-6">
          <h3 className="text-lg font-semibold text-slate-900">Profile details</h3>
          <dl className="mt-4 space-y-3 text-sm text-slate-600">
            <div>
              <dt className="font-medium text-slate-500">Full Name</dt>
              <dd>{customer.fullName}</dd>
            </div>
            <div>
              <dt className="font-medium text-slate-500">Email</dt>
              <dd>{customer.email}</dd>
            </div>
            <div>
              <dt className="font-medium text-slate-500">Username</dt>
              <dd>{customer.username}</dd>
            </div>
          </dl>
          <Link
            to="/change-password"
            className="mt-6 inline-flex items-center rounded-full bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-500"
          >
            Change Password
          </Link>
        </div>
      </div>
    </div>
  );
};

export default ProfilePage;

