import { create } from 'zustand';

interface ThemeState {
  theme: 'light' | 'dark';
  toggleTheme: () => void;
  setTheme: (theme: 'light' | 'dark') => void;
}

// Noir Cinematográfico é Dark-First por padrão (Light Mode permanece disponível)
const getInitialTheme = (): 'light' | 'dark' => {
  if (typeof window === 'undefined') return 'dark';
  const saved = localStorage.getItem('spec-theme');
  if (saved === 'light' || saved === 'dark') return saved;
  return 'dark';
};

const applyThemeToDocument = (theme: 'light' | 'dark') => {
  if (typeof window === 'undefined') return;
  const root = document.documentElement;
  if (theme === 'dark') {
    root.classList.add('dark');
  } else {
    root.classList.remove('dark');
  }
  localStorage.setItem('spec-theme', theme);
};

export const useThemeStore = create<ThemeState>((set, get) => {
  const initialTheme = getInitialTheme();
  applyThemeToDocument(initialTheme);

  return {
    theme: initialTheme,
    toggleTheme: () => {
      const nextTheme = get().theme === 'light' ? 'dark' : 'light';
      applyThemeToDocument(nextTheme);
      set({ theme: nextTheme });
    },
    setTheme: (theme: 'light' | 'dark') => {
      applyThemeToDocument(theme);
      set({ theme });
    },
  };
});
