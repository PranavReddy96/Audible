import { useRef, useState } from 'react';
import type { Audiobook } from '../models/types';

interface Props {
  book: Audiobook;
  autoPlay?: boolean;
}

const AudioPlayer = ({ book, autoPlay = false }: Props) => {
  const audioRef = useRef<HTMLAudioElement>(null);
  const [isPlaying, setIsPlaying] = useState(autoPlay);
  const [progress, setProgress] = useState(0);

  const togglePlayback = () => {
    const audio = audioRef.current;
    if (!audio) return;
    if (audio.paused) {
      audio.play();
      setIsPlaying(true);
    } else {
      audio.pause();
      setIsPlaying(false);
    }
  };

  const handleTimeUpdate = () => {
    const audio = audioRef.current;
    if (!audio) return;
    const percentage = (audio.currentTime / audio.duration) * 100;
    setProgress(Number.isFinite(percentage) ? percentage : 0);
  };

  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
      <div className="mb-4 flex items-center justify-between">
        <div>
          <p className="text-sm text-slate-500">Now Playing</p>
          <h4 className="text-lg font-semibold text-slate-900">{book.title}</h4>
          <p className="text-sm text-slate-500">{book.narrator}</p>
        </div>
        <button
          type="button"
          onClick={togglePlayback}
          className="rounded-full bg-brand-600 px-5 py-2 text-sm font-medium text-white hover:bg-brand-500"
        >
          {isPlaying ? 'Pause' : 'Play'}
        </button>
      </div>
      <div className="h-2 w-full rounded-full bg-slate-100">
        <div className="h-full rounded-full bg-brand-500 transition-all" style={{ width: `${progress}%` }} />
      </div>
      <audio
        ref={audioRef}
        src={book.sampleUrl || book.audioUrl}
        className="hidden"
        autoPlay={autoPlay}
        onTimeUpdate={handleTimeUpdate}
      />
    </div>
  );
};

export default AudioPlayer;

