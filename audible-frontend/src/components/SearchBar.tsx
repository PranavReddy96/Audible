import React, { ChangeEvent } from 'react';

interface Props {
  value: string;
  placeholder?: string;
  onChange: (term: string) => void;
  onSubmit?: () => void;
}

const SearchBar = ({ value, placeholder = 'Search by title, author, narrator', onChange, onSubmit }: Props) => {
  const handleInput = (event: ChangeEvent<HTMLInputElement>) => {
    onChange(event.target.value);
  };

  return (
    <div className="flex w-full max-w-3xl items-center gap-3 rounded-full border border-slate-200 bg-white px-5 py-3 shadow-sm">
      <svg
        className="h-5 w-5 text-slate-400"
        fill="none"
        stroke="currentColor"
        strokeWidth="2"
        viewBox="0 0 24 24"
      >
        <path strokeLinecap="round" strokeLinejoin="round" d="m21 21-4.35-4.35m0-6.65a7 7 0 1 1-14 0 7 7 0 0 1 14 0Z" />
      </svg>
      <input
        type="text"
        value={value}
        onChange={handleInput}
        placeholder={placeholder}
        className="flex-1 border-0 bg-transparent text-base text-slate-700 placeholder:text-slate-400 focus:outline-none"
      />
      <button
        type="button"
        onClick={onSubmit}
        className="rounded-full bg-brand-600 px-5 py-2 text-sm font-semibold text-white hover:bg-brand-500"
      >
        Search
      </button>
    </div>
  );
};

export default SearchBar;

