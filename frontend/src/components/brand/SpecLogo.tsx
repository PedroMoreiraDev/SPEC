import React from 'react';

interface SpecLogoProps {
  className?: string;
  size?: number;
  showText?: boolean;
}

export const SpecLogo: React.FC<SpecLogoProps> = ({
  className = '',
  size = 40,
  showText = false
}) => {
  return (
    <div className={`inline-flex items-center gap-3 ${className}`}>
      {/* Brasão Vetorial SVG com Transparência Nativa e Adaptação Dinâmica ao Tema */}
      <svg
        width={size}
        height={size}
        viewBox="0 0 100 100"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        className="shrink-0 transition-transform duration-300 group-hover:scale-105 drop-shadow-xs"
        aria-label="SPEC Academic Crest"
      >
        <defs>
          {/* Gradiente Esmeralda do Escudo */}
          <linearGradient id="specShieldGrad" x1="50" y1="8" x2="50" y2="86" gradientUnits="userSpaceOnUse">
            <stop offset="0%" stopColor="#245A46" />
            <stop offset="60%" stopColor="#1C4737" />
            <stop offset="100%" stopColor="#143327" />
          </linearGradient>

          {/* Gradiente Dourado Nobre das Bordas e Detalhes */}
          <linearGradient id="specGoldGrad" x1="20" y1="10" x2="80" y2="85" gradientUnits="userSpaceOnUse">
            <stop offset="0%" stopColor="#F5D061" />
            <stop offset="50%" stopColor="#D4AF37" />
            <stop offset="100%" stopColor="#AA820A" />
          </linearGradient>

          {/* Gradiente do Livro Aberto */}
          <linearGradient id="specBookGrad" x1="50" y1="52" x2="50" y2="72" gradientUnits="userSpaceOnUse">
            <stop offset="0%" stopColor="#FAF8F5" />
            <stop offset="100%" stopColor="#E6E2D8" />
          </linearGradient>

          {/* Sombra sutil */}
          <filter id="specGlow" x="-10%" y="-10%" width="120%" height="120%">
            <feDropShadow dx="0" dy="1" stdDeviation="1" floodColor="#000000" floodOpacity="0.15" />
          </filter>
        </defs>

        {/* 1. Forma do Escudo Principal */}
        <path
          d="M 22 14 Q 50 16 78 14 C 78 46 72 70 50 86 C 28 70 22 46 22 14 Z"
          fill="url(#specShieldGrad)"
          filter="url(#specGlow)"
        />

        {/* 2. Borda Externa em Ouro Duplo */}
        <path
          d="M 22 14 Q 50 16 78 14 C 78 46 72 70 50 86 C 28 70 22 46 22 14 Z"
          stroke="url(#specGoldGrad)"
          strokeWidth="2.5"
          strokeLinejoin="round"
        />
        <path
          d="M 26 18 Q 50 19.5 74 18 C 74 44 68 66 50 80 C 32 66 26 44 26 18 Z"
          stroke="url(#specGoldGrad)"
          strokeWidth="1"
          strokeOpacity="0.65"
          strokeLinejoin="round"
        />

        {/* 3. Rede Neural / Geometria de Inteligência (LIE Constellation) */}
        <g stroke="url(#specGoldGrad)" strokeWidth="0.8" strokeOpacity="0.75">
          <line x1="50" y1="23" x2="36" y2="31" />
          <line x1="50" y1="23" x2="64" y2="31" />
          <line x1="36" y1="31" x2="42" y2="40" />
          <line x1="64" y1="31" x2="58" y2="40" />
          <line x1="36" y1="31" x2="50" y2="35" />
          <line x1="64" y1="31" x2="50" y2="35" />
          <line x1="42" y1="40" x2="50" y2="35" />
          <line x1="58" y1="40" x2="50" y2="35" />
          
          {/* Pontos nodais da rede neural */}
          <circle cx="50" cy="23" r="1.5" fill="#F5D061" />
          <circle cx="36" cy="31" r="1.3" fill="#D4AF37" />
          <circle cx="64" cy="31" r="1.3" fill="#D4AF37" />
          <circle cx="50" cy="35" r="1.5" fill="#F5D061" />
          <circle cx="42" cy="40" r="1.2" fill="#D4AF37" />
          <circle cx="58" cy="40" r="1.2" fill="#D4AF37" />
        </g>

        {/* 4. O Livro de Conhecimento Aberto na Base */}
        <path
          d="M 33 60 C 40 56 48 57 50 60 C 52 57 60 56 67 60 L 67 69 C 60 65 52 66 50 69 C 48 66 40 65 33 69 Z"
          fill="url(#specBookGrad)"
          stroke="url(#specGoldGrad)"
          strokeWidth="1.2"
          strokeLinejoin="round"
        />
        {/* Lombada central do livro */}
        <line x1="50" y1="60" x2="50" y2="69" stroke="url(#specGoldGrad)" strokeWidth="1.4" />

        {/* 5. Monograma Escultural 'S' Central em Ouro */}
        <path
          d="M 57 38 C 55 35 46 34.5 44 38 C 42.5 40.5 45 43 49 44.5 C 55 47 58 50 57 54 C 55.5 59 45 59.5 42 56 M 45 36.5 C 47.5 35 53 35 56 37.5 M 43 56 C 45 58 52 58 55 55.5"
          stroke="url(#specGoldGrad)"
          strokeWidth="3.2"
          strokeLinecap="round"
          strokeLinejoin="round"
        />

        {/* Detalhe de acento central do S */}
        <circle cx="50" cy="46" r="1" fill="#F5D061" />
      </svg>

      {/* Tipografia Oficial (Opcional) */}
      {showText && (
        <div className="flex flex-col">
          <span className="text-base font-bold text-[#1B3029] dark:text-[#F3F4F1] leading-tight tracking-wider font-serif">
            SPEC
          </span>
          <span className="text-[10px] font-semibold tracking-widest uppercase text-[#245A46] dark:text-[#388A6B]">
            Learning Intelligence
          </span>
        </div>
      )}
    </div>
  );
};
