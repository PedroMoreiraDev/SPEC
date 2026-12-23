import { create } from 'zustand';

export const AUDIO_SPEED_OPTIONS = [0.75, 0.9, 1.0, 1.15, 1.25] as const;
export type AudioPlaybackSpeed = (typeof AUDIO_SPEED_OPTIONS)[number];

const STORAGE_KEY = 'spec_audio_playback_speed_v1';

function loadSavedSpeed(): AudioPlaybackSpeed {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return 1.0;
    const parsed = Number(raw);
    if ((AUDIO_SPEED_OPTIONS as readonly number[]).includes(parsed)) {
      return parsed as AudioPlaybackSpeed;
    }
  } catch {
    // Ignore storage errors
  }
  return 1.0;
}

interface AudioSettingsState {
  playbackSpeed: AudioPlaybackSpeed;
  setPlaybackSpeed: (speed: AudioPlaybackSpeed) => void;
  cyclePlaybackSpeed: () => void;
}

export const useAudioSettingsStore = create<AudioSettingsState>((set, get) => ({
  playbackSpeed: loadSavedSpeed(),
  setPlaybackSpeed: (speed) => {
    try {
      localStorage.setItem(STORAGE_KEY, String(speed));
    } catch {
      // Ignore storage errors
    }
    set({ playbackSpeed: speed });
  },
  cyclePlaybackSpeed: () => {
    const current = get().playbackSpeed;
    const idx = AUDIO_SPEED_OPTIONS.indexOf(current);
    const next = AUDIO_SPEED_OPTIONS[(idx + 1) % AUDIO_SPEED_OPTIONS.length];
    get().setPlaybackSpeed(next);
  },
}));
