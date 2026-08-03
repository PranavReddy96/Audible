import { Link } from 'react-router-dom';

const NotFoundPage = () => (
  <div className="mx-auto max-w-xl text-center">
    <p className="text-sm font-semibold uppercase tracking-wide text-brand-500">404</p>
    <h1 className="mt-3 text-4xl font-bold text-slate-900">Page not found</h1>
    <p className="mt-3 text-base text-slate-600">
      Sorry, we can&apos;t find the page you&apos;re looking for. Try returning to the home page or reaching out to support.
    </p>
    <div className="mt-6 flex justify-center gap-4">
      <Link to="/home" className="rounded-full bg-brand-600 px-6 py-3 text-sm font-semibold text-white hover:bg-brand-500">
        Go home
      </Link>
      <Link to="/support" className="rounded-full border border-slate-200 px-6 py-3 text-sm font-semibold text-slate-700">
        Contact Support
      </Link>
    </div>
  </div>
);

export default NotFoundPage;

