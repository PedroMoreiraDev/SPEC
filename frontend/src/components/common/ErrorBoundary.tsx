import React from 'react';
import { AlertTriangle, RotateCcw, Home } from 'lucide-react';

interface ErrorBoundaryState {
  hasError: boolean;
  errorMessage?: string;
}

export class ErrorBoundary extends React.Component<
  { children: React.ReactNode },
  ErrorBoundaryState
> {
  constructor(props: { children: React.ReactNode }) {
    super(props);
    this.state = { hasError: false };
  }

  static getDerivedStateFromError(error: Error): ErrorBoundaryState {
    return {
      hasError: true,
      errorMessage: error?.message || 'Erro inesperado de renderização.',
    };
  }

  componentDidCatch(error: Error, info: React.ErrorInfo) {
    console.error('SPEC Global ErrorBoundary capturou erro:', error, info.componentStack);
  }

  render() {
    if (!this.state.hasError) {
      return this.props.children;
    }

    return (
      <div className="min-h-[100dvh] flex items-center justify-center p-6 bg-[#070E0B] text-[#F4F5F0]">
        <div className="max-w-md w-full rounded-3xl bg-[#0E1A15]/95 border border-white/10 p-8 text-center space-y-5 shadow-2xl">
          <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E05252]/15 border border-[#E05252]/35 text-[#E05252]">
            <AlertTriangle className="h-7 w-7" />
          </div>

          <div className="space-y-2">
            <span className="text-[11px] font-mono uppercase tracking-widest text-[#E5A93C]">
              Recuperação Segura • SPEC
            </span>
            <h1 className="text-2xl font-serif font-bold">Algo saiu do roteiro</h1>
            <p className="text-xs text-[#9FB0A8] leading-relaxed">
              Ocorreu uma falha inesperada ao exibir esta tela. Seu progresso salvo no servidor permanece seguro.
            </p>
          </div>

          <div className="flex flex-col sm:flex-row items-center justify-center gap-3 pt-2">
            <button
              type="button"
              onClick={() => window.location.reload()}
              className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-xs font-bold cursor-pointer"
            >
              <RotateCcw className="h-3.5 w-3.5" />
              <span>Recarregar Tela</span>
            </button>
            <button
              type="button"
              onClick={() => {
                window.location.href = '/';
              }}
              className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-xl border border-white/15 hover:bg-white/5 text-xs font-semibold cursor-pointer"
            >
              <Home className="h-3.5 w-3.5" />
              <span>Voltar ao Início</span>
            </button>
          </div>
        </div>
      </div>
    );
  }
}
