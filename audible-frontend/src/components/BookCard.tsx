import type { Audiobook } from '../models/types';

interface Props {
  book: Audiobook;
  onAddToCart?: (book: Audiobook) => void;
  onViewDetails?: (id: number) => void;
}

const BookCard = ({ book, onAddToCart, onViewDetails }: Props) => (
  <div className="flex flex-col rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
    <div className="aspect-[3/4] overflow-hidden rounded-lg bg-slate-100">
      {book.coverImageUrl ? (
        <img src={book.coverImageUrl} alt={book.title} className="h-full w-full object-cover" />
      ) : (
        <div className="flex h-full w-full items-center justify-center text-slate-400">Cover</div>
      )}
    </div>
    <div className="mt-4 flex flex-1 flex-col">
      <h3 className="text-lg font-semibold text-slate-900">{book.title}</h3>
      <p className="text-sm text-slate-500">{book.author}</p>
      <p className="mt-2 text-sm text-slate-600 line-clamp-3">{book.description}</p>
      <div className="mt-4 flex flex-wrap items-center justify-between gap-2">
        <span className="text-xl font-semibold text-brand-700">${book.price.toFixed(2)}</span>
        <span className="text-sm text-amber-500">⭐ {book.rating.toFixed(1)}</span>
      </div>
      <div className="mt-4 flex flex-col gap-2">
        <button
          type="button"
          className="rounded-md bg-brand-600 px-4 py-2 text-sm font-medium text-white hover:bg-brand-500"
          onClick={() => onAddToCart?.(book)}
        >
          Add to Cart
        </button>
        <button
          type="button"
          className="rounded-md border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:border-brand-400"
          onClick={() => onViewDetails?.(book.id)}
        >
          View Details
        </button>
      </div>
    </div>
  </div>
);

export default BookCard;

