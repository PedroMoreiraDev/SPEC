import React, { useState, useRef, useEffect } from 'react';
import { Gauge } from 'lucide-react';
import {
  AUDIO_SPEED_OPTIONS,
  AudioPlaybackSpeed,
  useAudioSettingsStore,
} from '../../store/audioSettingsStore';

interface AudioSpeedControlProps {
  variant?: 'compact' | 'segmented';
  /** Dark surface styling (e.g., cinema HUD / dark audio bar) */
  darkSurface?: boolean;
  /** Optional local override handler when a page also tracks local state */
  value?: number;
  onChange?: (speed: AudioPlaybackSpeed) => void;
  className?: string;
}

const SPEED_LABELS: Record<AudioPlaybackSpeed, string> = {
  0.75: '0.75x • Lento',
  0.9: '0.9x • Didático',
  1.0: '1.0x • Nativo',
  1.15: '1.15x • Fluente',
  1.25: '1.25x • Rápido',
};

export const AudioSpeedControl: React.FC<AudioSpeedControlProps> = ({
  variant = 'segmented',
  darkSurface = false,
  value,
  onChange,
  className = '',
}) => {
  const { playbackSpeed, setPlaybackSpeed } = useAudioSettingsStore();
  const activeSpeed = (value ?? playbackSpeed) as AudioPlaybackSpeed;
  const [open, setOpen] = useState(false);
  const containerRef = useRef<HTMLDivElement>(null);

  const handleSelect = (speed: AudioPlaybackSpeed) => {
    setPlaybackSpeed(speed);
    if (onChange) onChange(speed);
    setOpen(false);
  };

  useEffect(() => {
    if (!open) return;
    const handleOutsideClick = (e: MouseEvent) => {
      if (containerRef.current && !containerRef.current.contains(e.target as Node)) {
        setOpen(false);
      }
    };
    document.addEventListener('mousedown', handleOutsideClick);
    return () => document.removeEventListener('mousedown', handleOutsideClick);
  }, [open]);

  if (variant === 'compact') {
    return (
      <div ref={containerRef} className={`relative inline-flex ${className}`}>
        <button
          type="button"
          onClick={(e) => {
            e.stopPropagation();
            setOpen((prev) => !prev);
          }}
          title="Escolher velocidade do áudio"
          className={`inline-flex items-center gap-1 px-2.5 py-1.5 rounded-lg text-[11px] font-mono font-bold border transition-colors cursor-pointer ${
            darkSurface
              ? 'bg-black/55 hover:bg-black/75 text-[#E5A93C] border-white/15 backdrop-blur-md'
              : 'bg-[#ECEAE4]/80 dark:bg-[#13261F] hover:border-[#E5A93C] text-[#1B3029] dark:text-[#E5A93C] border-[#DFD9CC] dark:border-white/[0.1]'
          }`}
        >
          <Gauge className="h-3.5 w-3.5 shrink-0" />
          <span>{activeSpeed}x</span>
        </button>

        {open && (
          <div
            onClick={(e) => e.stopPropagation()}
            className="absolute right-0 top-full mt-1.5 z-50 min-w-[152px] rounded-xl bg-[#0B1612]/98 border border-white/15 shadow-xl p-1.5 backdrop-blur-md animate-fadeIn"
          >
            <div className="px-2 py-1 text-[10px] font-mono uppercase tracking-wider text-[#9FB0A8] border-b border-white/10 mb-1">
              Velocidade do Áudio
            </div>
            {AUDIO_SPEED_OPTIONS.map((spd) => {
              const selected = Math.abs(activeSpeed - spd) < 0.01;
              return (
                <button
                  key={spd}
                  type="button"
                  onClick={() => handleSelect(spd)}
                  className={`w-full text-left px-2.5 py-1.5 rounded-lg text-xs font-mono transition-colors flex items-center justify-between cursor-pointer ${
                    selected
                      ? 'bg-[#E5A93C] text-[#070E0B] font-bold'
                      : 'text-[#F4F5F0] hover:bg-white/10'
                  }`}
                >
                  <span>{SPEED_LABELS[spd]}</span>
                </button>
              );
            })}
          </div>
        )}
      </div>
    );
  }

  return (
    <div
      onClick={(e) => e.stopPropagation()}
      className={`inline-flex flex-wrap items-center gap-1 text-xs font-mono ${className}`}
    >
      <span
        className={`inline-flex items-center gap-1 text-[11px] mr-1 ${
          darkSurface ? 'text-[#A7D7C5]' : 'text-[#566760] dark:text-[#9FB0A8]'
        }`}
      >
        <Gauge className="h-3.5 w-3.5 text-[#E5A93C]" />
        <span className="hidden sm:inline">Velocidade:</span>
      </span>
      {AUDIO_SPEED_OPTIONS.map((spd) => {
        const selected = Math.abs(activeSpeed - spd) < 0.01;
        return (
          <button
            key={spd}
            type="button"
            title={SPEED_LABELS[spd]}
            onClick={() => handleSelect(spd)}
            className={`px-2 py-1 rounded-md text-[11px] font-bold transition-colors cursor-pointer ${
              selected
                ? 'bg-[#E5A93C] text-[#070E0B] shadow-xs'
                : darkSurface
                  ? 'bg-white/10 text-white/80 hover:bg-white/20'
                  : 'bg-[#ECEAE4]/80 dark:bg-[#13261F] text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-[#F4F5F0] border border-[#DFD9CC] dark:border-white/[0.08]'
            }`}
          >
            {spd}x
          </button>
        );
      })}
    </div>
  );
};
