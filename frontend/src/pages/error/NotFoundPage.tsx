import React from 'react';
import { Link } from 'react-router-dom';
import { useAuthStore } from '../../store/authStore';
import { Compass, ArrowLeft, Sparkles } from 'lucide-react';
import { SpecLogo } from '../../components/brand/SpecLogo';

export const NotFoundPage: React.FC = () => {
  const { isAuthenticated } = useAuthStore();

  return (
    <div className="min-h-[100dvh] flex flex-col items-center justify-center p-6 bg-[#F6F3EC] dark:bg-[#070E0B] text-[#14251E] dark:text-[#F4F5F0]">
      <div className="noir-glass max-w-lg w-full rounded-3xl p-8 sm:p-10 text-center space-y-6">
        <div className="flex justify-center">
          <SpecLogo size={40} showText={true} />
        </div>

        <div className="space-y-2">
          <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-[#E5A93C]/15 border border-[#E5A93C]/30 text-[11px] font-mono font-bold text-[#B87F1E] dark:text-[#E5A93C]">
            <Compass className="h-3.5 w-3.5" />
            <span>ERRO 404 • CENA NÃO ENCONTRADA</span>
          </div>
          <h1 className="text-3xl sm:text-4xl font-serif font-bold tracking-tight">
            Esta página saiu de cartaz.
          </h1>
          <p className="text-sm text-[#4D5F57] dark:text-[#9FB0A8] leading-relaxed">
            O endereço acessado não existe ou foi movido. Retorne ao seu painel para continuar sua imersão em inglês.
          </p>
        </div>

        <div className="flex flex-col sm:flex-row items-center justify-center gap-3 pt-2">
          <Link
            to={isAuthenticated ? '/dashboard' : '/'}
            className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-xs font-bold transition-colors"
          >
            <Sparkles className="h-3.5 w-3.5" />
            <span>{isAuthenticated ? 'Ir para o Painel' : 'Ir para a Página Inicial'}</span>
          </Link>
          <Link
            to={isAuthenticated ? '/lessons' : '/login'}
            className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/15 text-xs font-semibold hover:bg-black/5 dark:hover:bg-white/5 transition-colors"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            <span>{isAuthenticated ? 'Ver Lições' : 'Fazer Login'}</span>
          </Link>
        </div>
      </div>
    </div>
  );
};
