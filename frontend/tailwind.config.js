/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        cinema: {
          obsidian: '#070E0B',
          jade: '#0E1A15',
          elevated: '#13221C',
          muted: '#182A23',
          border: '#20372E',
          ivory: '#F4F5F0',
          mist: '#9FB0A8',
        },
        brass: {
          DEFAULT: '#E5A93C',
          light: '#F3C86B',
          dark: '#B87F1E',
        },
        oxford: {
          canvas: '#F6F3EC',
          surface: '#FFFFFF',
          muted: '#ECE7DC',
          border: '#DFD9CC',
          hover: '#F1ECE2',
          pine: '#14251E',
          sage: '#4D5F57',
          racing: '#1C4F3C',
          amber: '#C98A1F',
        },
        noir: {
          canvas: '#070E0B',
          surface: '#0E1A15',
          muted: '#182A23',
          border: '#20372E',
          hover: '#1A2F27',
          text: '#F4F5F0',
          sage: '#9FB0A8',
          racing: '#2D7A5E',
          amber: '#E5A93C',
        },
        primary: {
          DEFAULT: '#245A46',
          hover: '#1C4737',
          light: '#E8F0EC',
          dark: '#2D7A5E',
        },
        accent: {
          DEFAULT: '#E5A93C',
          hover: '#F0BA54',
          light: '#FEF3C7',
          dark: '#E5A93C',
        },
        srs: {
          again: '#E05252',
          hard: '#E5A93C',
          good: '#2D8A68',
          easy: '#3A7CA5',
        },
      },
      fontFamily: {
        serif: ['"Playfair Display"', 'Georgia', 'serif'],
        sans: ['"Plus Jakarta Sans"', '-apple-system', 'BlinkMacSystemFont', 'sans-serif'],
        mono: ['"JetBrains Mono"', 'monospace'],
      },
      maxWidth: {
        zen: '768px',
      },
      keyframes: {
        fadeIn: {
          '0%': { opacity: '0', transform: 'translateY(10px)' },
          '100%': { opacity: '1', transform: 'translateY(0)' },
        },
        auraDrift: {
          '0%, 100%': { transform: 'translate3d(0, 0, 0) scale(1)' },
          '50%': { transform: 'translate3d(3%, -4%, 0) scale(1.08)' },
        },
        shimmerLine: {
          '0%': { transform: 'translateX(-100%)' },
          '100%': { transform: 'translateX(200%)' },
        },
      },
      animation: {
        fadeIn: 'fadeIn 0.45s cubic-bezier(0.22, 1, 0.36, 1) both',
        auraDrift: 'auraDrift 14s ease-in-out infinite',
        shimmerLine: 'shimmerLine 2.8s ease-in-out infinite',
      },
    },
  },
  plugins: [],
};
