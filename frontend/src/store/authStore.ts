import { create } from 'zustand';
import { UserSummary } from '../types';

const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api/v1';

// Limpeza defensiva de tokens legados em localStorage (mitigação XSS)
try {
  localStorage.removeItem('token');
} catch {
  // Ignora erro de storage
}

interface AuthState {
  /** Access JWT mantido exclusivamente em memória (nunca persistido em localStorage). */
  token: string | null;
  user: UserSummary | null;
  isAuthenticated: boolean;
  sessionChecked: boolean;
  setAuth: (token: string, user: UserSummary) => void;
  bootstrapSession: () => Promise<void>;
  clearSession: () => void;
  logout: () => void;
  updateUserLevel: (level: UserSummary['currentCefrLevel']) => void;
  updateDailyGoal: (minutes: number) => void;
  updateUserProfile: (patch: Partial<Pick<UserSummary, 'fullName' | 'dailyGoalMinutes'>>) => void;
}

let bootstrapPromise: Promise<void> | null = null;

export const useAuthStore = create<AuthState>((set, get) => ({
  token: null,
  user: null,
  isAuthenticated: false,
  sessionChecked: false,

  setAuth: (token, user) => {
    try {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
    } catch {
      // Ignora erro de storage
    }
    set({ token, user, isAuthenticated: true, sessionChecked: true });
  },

  bootstrapSession: async () => {
    if (get().sessionChecked) return;
    if (!bootstrapPromise) {
      bootstrapPromise = (async () => {
        try {
          const res = await fetch(`${API_BASE}/auth/refresh`, {
            method: 'POST',
            credentials: 'include',
            headers: { 'Content-Type': 'application/json' },
          });
          if (res.ok) {
            const data = await res.json();
            if (data?.accessToken && data?.user) {
              set({
                token: data.accessToken,
                user: data.user,
                isAuthenticated: true,
                sessionChecked: true,
              });
              return;
            }
          }
        } catch {
          // Sessão ausente ou backend reiniciando
        }
        set({ token: null, user: null, isAuthenticated: false, sessionChecked: true });
      })().finally(() => {
        bootstrapPromise = null;
      });
    }
    return bootstrapPromise;
  },

  clearSession: () => {
    set({ token: null, user: null, isAuthenticated: false, sessionChecked: true });
  },

  logout: () => {
    fetch(`${API_BASE}/auth/logout`, {
      method: 'POST',
      credentials: 'include',
    }).catch(() => {});
    try {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
    } catch {
      // Ignora erro de storage
    }
    set({ token: null, user: null, isAuthenticated: false, sessionChecked: true });
  },

  updateUserLevel: (level) => {
    set((state) => {
      if (!state.user) return state;
      return { user: { ...state.user, currentCefrLevel: level } };
    });
  },

  updateDailyGoal: (minutes) => {
    set((state) => {
      if (!state.user) return state;
      return { user: { ...state.user, dailyGoalMinutes: minutes } };
    });
  },

  updateUserProfile: (patch) => {
    set((state) => {
      if (!state.user) return state;
      return { user: { ...state.user, ...patch } };
    });
  },
}));
