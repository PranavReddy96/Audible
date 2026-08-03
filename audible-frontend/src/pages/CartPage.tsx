import { useEffect } from 'react';
import { Link } from 'react-router-dom';
import useAuth from '../hooks/useAuth';
import useAppSelector from '../hooks/useAppSelector';
import useAppDispatch from '../hooks/useAppDispatch';
import { loadCart, removeCartItem } from '../store/slices/cartSlice';

const CartPage = () => {
  const { customer } = useAuth();
  const dispatch = useAppDispatch();
  const { data, isLoading } = useAppSelector((state) => state.cart);

  useEffect(() => {
    if (customer) {
      dispatch(loadCart(customer.id));
    }
  }, [dispatch, customer]);

  if (!customer) {
    return <p className="text-center text-slate-500">Login to view your cart.</p>;
  }

  if (isLoading) {
    return <p className="text-center text-slate-500">Loading cart...</p>;
  }

  if (!data || data.items.length === 0) {
    return (
      <div className="text-center">
        <p className="text-slate-500">Your cart is empty.</p>
        <Link to="/home" className="mt-4 inline-block rounded-full bg-brand-600 px-6 py-3 text-sm font-semibold text-white hover:bg-brand-500">
          Explore audiobooks
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <h2 className="text-3xl font-bold text-slate-900">Your Cart</h2>
      <div className="grid gap-4">
        {data.items.map((item) => (
          <div key={item.id} className="flex flex-wrap items-center justify-between rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
            <div>
              <p className="text-lg font-semibold text-slate-900">{item.audiobook.title}</p>
              <p className="text-sm text-slate-500">{item.audiobook.author}</p>
            </div>
            <div className="flex items-center gap-4">
              <span className="text-xl font-semibold text-slate-900">${item.priceSnapshot.toFixed(2)}</span>
              <button
                type="button"
                className="text-sm font-semibold text-red-500"
                onClick={() => dispatch(removeCartItem({ customerId: customer.id, audioId: item.audiobook.id }))}
              >
                Remove
              </button>
            </div>
          </div>
        ))}
      </div>
      <div className="flex flex-wrap items-center justify-between rounded-2xl bg-white p-6 shadow-md">
        <p className="text-lg text-slate-600">
          Total:{' '}
          <span className="text-2xl font-bold text-slate-900">${data.total.toFixed(2)}</span>
        </p>
        <Link
          to="/payment"
          className="rounded-full bg-brand-600 px-6 py-3 text-sm font-semibold text-white hover:bg-brand-500"
        >
          Proceed to payment
        </Link>
      </div>
    </div>
  );
};

export default CartPage;

