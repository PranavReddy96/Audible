import { useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import BookCard from '../components/BookCard';
import SearchBar from '../components/SearchBar';
import useAppDispatch from '../hooks/useAppDispatch';
import useAppSelector from '../hooks/useAppSelector';
import { loadAudiobooks, setSearchTerm } from '../store/slices/catalogSlice';
import { addCartItem } from '../store/slices/cartSlice';
import useAuth from '../hooks/useAuth';

const HomePage = () => {
  const dispatch = useAppDispatch();
  const navigate = useNavigate();
  const { isAuthenticated, customer } = useAuth();
  const { items, isLoading, searchTerm, error } = useAppSelector((state) => state.catalog);
  const location = useLocation();

  useEffect(() => {
    dispatch(loadAudiobooks());
  }, [dispatch]);

  useEffect(() => {
    if (location.hash === '#catalogue') {
      document.getElementById('catalogue')?.scrollIntoView({ behavior: 'smooth' });
    }
  }, [location]);

  const filtered = items.filter((book) => {
    const term = searchTerm.toLowerCase();
    const title = book.title?.toLowerCase() || '';
    const author = book.author?.toLowerCase() || '';
    const narrator = book.narrator?.toLowerCase() || '';
    return title.includes(term) || author.includes(term) || narrator.includes(term);
  });

  return (
    <section className="space-y-8">
      <div className="rounded-3xl bg-gradient-to-r from-brand-500 to-brand-700 p-10 text-white shadow-lg">
        <p className="text-sm uppercase tracking-wide text-white/70">Listen smarter</p>
        <h1 className="mt-2 text-4xl font-bold">Discover your next audiobook obsession</h1>
        <p className="mt-3 max-w-2xl text-white/80">
          Browse thousands of immersive audiobooks, curated playlists, and exclusive releases. Search, sort, and start listening instantly.
        </p>
        <div className="mt-6 flex flex-wrap gap-4">
          <button
            type="button"
            onClick={() => document.getElementById('catalogue')?.scrollIntoView({ behavior: 'smooth' })}
            className="rounded-full bg-white px-6 py-3 text-sm font-semibold text-brand-600 shadow hover:bg-slate-50"
          >
            Explore Catalogue
          </button>
          <button
            type="button"
            onClick={() => navigate('/library')}
            className="rounded-full border border-white/60 px-6 py-3 text-sm font-semibold text-white hover:bg-white/10"
          >
            View Library
          </button>
        </div>
      </div>

      <div id="catalogue" className="flex flex-col items-center gap-4 md:flex-row md:justify-between">
        <SearchBar
          value={searchTerm}
          onChange={(term) => dispatch(setSearchTerm(term))}
          onSubmit={() => undefined}
        />
      </div>

      {error && (
        <div className="rounded-xl bg-red-50 p-4 text-center text-red-600">
          <p>Failed to load audiobooks: {error}</p>
          <button
            onClick={() => dispatch(loadAudiobooks())}
            className="mt-2 text-sm font-semibold underline"
          >
            Retry
          </button>
        </div>
      )}

      {isLoading ? (
        <p className="text-center text-slate-500">Loading audiobooks...</p>
      ) : (
        <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
          {filtered.length > 0 ? (
            filtered.map((book) => (
              <BookCard
                key={book.id}
                book={book}
                onAddToCart={() => {
                  if (isAuthenticated && customer) {
                    dispatch(addCartItem({ customerId: customer.id, audioId: book.id }));
                  } else {
                    navigate('/login');
                  }
                }}
                onViewDetails={(id) => navigate(`/books/${id}`)}
              />
            ))
          ) : (
            <p className="col-span-full text-center text-slate-500">No audiobooks found matching your search.</p>
          )}
        </div>
      )}
    </section>
  );
};

export default HomePage;

