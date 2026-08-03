import { useEffect, useState } from 'react';
import type { Audiobook } from '../models/types';
import { orderedAudiobooks } from '../services/paymentService';
import useAuth from '../hooks/useAuth';
import AudioPlayer from '../components/AudioPlayer';

const LibraryPage = () => {
  const { customer } = useAuth();
  const [library, setLibrary] = useState<Audiobook[]>([]);
  const [error, setError] = useState<string>();

  useEffect(() => {
    if (!customer) return;
    orderedAudiobooks(customer.id)
      .then(setLibrary)
      .catch(() => setError('Unable to load library'));
  }, [customer]);

  if (!customer) {
    return <p className="text-center text-slate-500">Login to access your library.</p>;
  }

  if (error) {
    return <p className="text-center text-red-500">{error}</p>;
  }

  if (library.length === 0) {
    return <p className="text-center text-slate-500">You have not purchased any audiobooks yet.</p>;
  }

  return (
    <div className="space-y-6">
      <h2 className="text-3xl font-bold text-slate-900">My Library</h2>
      <div className="grid gap-6 md:grid-cols-2">
        {library.map((book) => (
          <div key={book.id} className="rounded-3xl bg-white p-6 shadow-lg">
            <div className="flex flex-col gap-4 md:flex-row">
              <img
                src={book.coverImageUrl || 'https://via.placeholder.com/200x300'}
                alt={book.title}
                className="h-48 w-36 rounded-2xl object-cover"
              />
              <div className="flex-1">
                <h3 className="text-2xl font-semibold text-slate-900">{book.title}</h3>
                <p className="text-sm text-slate-500">{book.author} • {book.narrator}</p>
                <p className="mt-3 text-sm text-slate-600 line-clamp-3">{book.description}</p>
                <button type="button" className="mt-4 text-sm font-semibold text-brand-600">
                  Delete from library
                </button>
              </div>
            </div>
            <div className="mt-5">
              <AudioPlayer book={book} />
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default LibraryPage;

