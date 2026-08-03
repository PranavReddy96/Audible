import { Link, NavLink } from 'react-router-dom';
import useAuth from '../hooks/useAuth';
import useAppDispatch from '../hooks/useAppDispatch';
import { logout } from '../store/slices/authSlice';

const navLinkClass = ({ isActive }: { isActive: boolean }) =>
  `px-3 py-2 rounded-md text-sm font-medium ${isActive ? 'text-white bg-brand-600' : 'text-slate-600 hover:text-brand-600'}`;

const Navbar = () => {
  const { isAuthenticated } = useAuth();
  const dispatch = useAppDispatch();

  return (
    <header className="bg-white shadow-sm sticky top-0 z-50">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-4">
        <Link to="/" className="text-xl font-semibold tracking-tight text-brand-700">
          Audible
        </Link>
        <nav className="flex items-center gap-2">
          <NavLink to="/home" className={navLinkClass}>
            Home
          </NavLink>
          <NavLink to="/home#catalogue" className={navLinkClass}>
            Catalogue
          </NavLink>
          <NavLink to="/library" className={navLinkClass}>
            Library
          </NavLink>
          <NavLink to="/cart" className={navLinkClass}>
            Cart
          </NavLink>
          {isAuthenticated ? (
            <>
              <NavLink to="/profile" className={navLinkClass}>
                Profile
              </NavLink>
              <button
                type="button"
                onClick={() => dispatch(logout())}
                className="rounded-md border border-transparent bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800"
              >
                Log Out
              </button>
            </>
          ) : (
            <Link
              to="/login"
              className="rounded-md border border-brand-600 px-3 py-2 text-sm font-medium text-brand-600 hover:bg-brand-50"
            >
              Log In
            </Link>
          )}
        </nav>
      </div>
    </header>
  );
};

export default Navbar;

