import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import AudioPlayer from '../components/AudioPlayer';
import { fetchAudiobook } from '../services/audiobookService';
import type { Audiobook } from '../models/types';
import useAuth from '../hooks/useAuth';
import useAppDispatch from '../hooks/useAppDispatch';
import { addCartItem } from '../store/slices/cartSlice';

const BookDetailPage = () => {
  const { id } = useParams();
  const [book, setBook] = useState<Audiobook | null>(null);
  const [error, setError] = useState<string>();
  const navigate = useNavigate();
  const dispatch = useAppDispatch();
  const { isAuthenticated, customer } = useAuth();

  useEffect(() => {
    if (!id) return;
    fetchAudiobook(Number(id))
      .then(setBook)
      .catch(() => setError('Unable to load audiobook'));
  }, [id]);

  if (error) {
    return <p className="text-center text-red-500">{error}</p>;
  }

  if (!book) {
    return <p className="text-center text-slate-500">Loading audiobook...</p>;
  }

  return (
    <div className="grid gap-8 lg:grid-cols-2">
      <div className="space-y-6">
        <img src={book.coverImageUrl || 'https://via.placeholder.com/600x600'} alt={book.title} className="w-full rounded-3xl shadow-lg" />
        <AudioPlayer book={book} />
      </div>
      <div className="space-y-6">
        <div>
          <p className="text-sm uppercase tracking-wide text-slate-400">Audiobook</p>
          <h1 className="text-4xl font-bold text-slate-900">{book.title}</h1>
          <p className="mt-2 text-slate-600">By {book.author} • Narrated by {book.narrator}</p>
        </div>
        <p className="text-base leading-relaxed text-slate-600">{book.description}</p>
        <div className="flex items-center gap-4">
          <span className="text-3xl font-semibold text-brand-700">${book.price.toFixed(2)}</span>
          <span className="rounded-full bg-amber-50 px-4 py-1 text-sm font-medium text-amber-600">
            ⭐ {book.rating.toFixed(1)}
          </span>
        </div>
        <div className="flex flex-wrap gap-4">
          <button
            type="button"
            className="rounded-full bg-brand-600 px-6 py-3 text-sm font-semibold text-white hover:bg-brand-500"
            onClick={() => {
              if (isAuthenticated && customer) {
                dispatch(addCartItem({ customerId: customer.id, audioId: book.id }));
              } else {
                navigate('/login');
              }
            }}
          >
            Add to Cart
          </button>
          <button
            type="button"
            className="rounded-full border border-slate-300 px-6 py-3 text-sm font-semibold text-slate-700 hover:bg-slate-50"
            onClick={async () => {
              if (isAuthenticated && customer && book) {
                try {
                  const { addToLibrary } = await import('../services/libraryService');
                  await addToLibrary(customer.id, book.id);
                  navigate('/library');
                } catch (err) {
                  console.error('Failed to add to library', err);
                  alert('Failed to add to library. You might already own this book.');
                }
              } else {
                navigate('/login');
              }
            }}
          >
            Add to Library
          </button>
        </div>
      </div>
    </div>
  );
};

export default BookDetailPage;

