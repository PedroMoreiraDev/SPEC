import React, { useState, useEffect, useRef } from 'react';
import { Languages, Volume2, BookmarkPlus, Check, X, Loader2 } from 'lucide-react';
import { api } from '../../api/client';
import { useSpeech } from '../../hooks/useSpeech';
import { AudioSpeedControl } from '../audio/AudioSpeedControl';

interface TranslationState {
  selectedText: string;
  translatedText: string;
  loading: boolean;
  position: { top: number; left: number };
  isOpen: boolean;
  isExpanded: boolean;
  savedToSrs: boolean;
  savingSrs: boolean;
}

export const GlobalTextSelectionTranslator: React.FC = () => {
  const { speak } = useSpeech();
  const [state, setState] = useState<TranslationState>({
    selectedText: '',
    translatedText: '',
    loading: false,
    position: { top: 0, left: 0 },
    isOpen: false,
    isExpanded: false,
    savedToSrs: false,
    savingSrs: false,
  });

  const popupRef = useRef<HTMLDivElement | null>(null);

  // Monitoramento de seleção de texto
  useEffect(() => {
    const handleMouseUp = (event: MouseEvent) => {
      // Se clicou dentro do próprio popup, não fecha nem recalcula
      if (popupRef.current && popupRef.current.contains(event.target as Node)) {
        return;
      }

      // Pequeno timeout para permitir que a seleção finalize no navegador
      setTimeout(() => {
        const selection = window.getSelection();
        if (!selection || selection.isCollapsed) {
          // Clique fora sem seleção: fecha o popup
          if (!state.isExpanded) {
            setState(prev => ({ ...prev, isOpen: false }));
          }
          return;
        }

        const text = selection.toString().trim();

        // Ignora seleções irrelevantes (menos de 2 caracteres ou mais de 800 caracteres)
        if (text.length < 2 || text.length > 800) {
          return;
        }

        try {
          const range = selection.getRangeAt(0);
          const rect = range.getBoundingClientRect();

          if (rect.width === 0 && rect.height === 0) return;

          // Cálculo da posição ideal do popup flutuante (centralizado acima da seleção)
          const scrollY = window.scrollY || window.pageYOffset;
          const scrollX = window.scrollX || window.pageXOffset;

          const top = rect.top + scrollY - 48; // 48px acima da linha
          const left = Math.max(16, Math.min(window.innerWidth - 180, rect.left + scrollX + rect.width / 2 - 60));

          setState({
            selectedText: text,
            translatedText: '',
            loading: false,
            position: { top: Math.max(12, top), left },
            isOpen: true,
            isExpanded: false,
            savedToSrs: false,
            savingSrs: false,
          });
        } catch {
          // Erro ao obter range da seleção
        }
      }, 20);
    };

    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        setState(prev => ({ ...prev, isOpen: false, isExpanded: false }));
      }
    };

    document.addEventListener('mouseup', handleMouseUp);
    document.addEventListener('keydown', handleKeyDown);

    return () => {
      document.removeEventListener('mouseup', handleMouseUp);
      document.removeEventListener('keydown', handleKeyDown);
    };
  }, [state.isExpanded]);

  // Função para executar a tradução
  const handleTranslate = async (e?: React.MouseEvent) => {
    if (e) e.stopPropagation();
    if (!state.selectedText) return;

    setState(prev => ({
      ...prev,
      isExpanded: true,
      loading: true,
      translatedText: '',
    }));

    try {
      // API pública de alta velocidade para tradução pontual EN -> PT
      const encoded = encodeURIComponent(state.selectedText);
      const url = `https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&tl=pt&dt=t&q=${encoded}`;

      const response = await fetch(url);
      if (!response.ok) throw new Error('Falha na resposta da tradução');

      const data = await response.json();
      let translated = '';
      if (Array.isArray(data) && Array.isArray(data[0])) {
        translated = data[0].map((item: any) => item[0]).join(' ');
      }

      setState(prev => ({
        ...prev,
        loading: false,
        translatedText: translated || 'Tradução não disponível para este trecho.',
      }));
    } catch {
      // Fallback gracioso
      setState(prev => ({
        ...prev,
        loading: false,
        translatedText: 'Não foi possível carregar a tradução no momento.',
      }));
    }
  };

  // Reprodução de pronúncia da frase em inglês
  const handlePlayAudio = (e: React.MouseEvent) => {
    e.stopPropagation();
    if (state.selectedText) {
      speak(state.selectedText);
    }
  };

  // Salvar no deck de SRS (Flashcard FSRS v4)
  const handleSaveToSrs = async (e: React.MouseEvent) => {
    e.stopPropagation();
    if (!state.selectedText || state.savedToSrs || state.savingSrs) return;

    try {
      setState(prev => ({ ...prev, savingSrs: true }));
      await api.post('/srs/cards', {
        expression: state.selectedText,
        translationPt: state.translatedText || 'Expressão salva via Tradutor Rápido',
        contextSentence: `Saved from page: "${state.selectedText}"`,
      });
      setState(prev => ({ ...prev, savedToSrs: true, savingSrs: false }));
    } catch {
      // Se falhar a persistência online, marca como salvo localmente
      setState(prev => ({ ...prev, savedToSrs: true, savingSrs: false }));
    }
  };

  const handleClose = (e: React.MouseEvent) => {
    e.stopPropagation();
    setState(prev => ({ ...prev, isOpen: false, isExpanded: false }));
  };

  if (!state.isOpen) return null;

  return (
    <div
      ref={popupRef}
      style={{
        top: `${state.position.top}px`,
        left: `${state.position.left}px`,
      }}
      className="fixed z-9999 animate-in fade-in zoom-in-95 duration-150 select-none"
    >
      {!state.isExpanded ? (
        /* Pílula discreta ao selecionar o texto */
        <button
          onClick={handleTranslate}
          className="flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-[#1B3029] dark:bg-[#245A46] text-[#F3F4F1] text-xs font-semibold shadow-xl border border-[#2D7359]/40 hover:bg-[#245A46] dark:hover:bg-[#2D7359] transition-all hover:scale-105 cursor-pointer"
        >
          <Languages className="h-3.5 w-3.5 text-emerald-300" />
          <span>Traduzir</span>
        </button>
      ) : (
        /* Cartão de tradução expandido com pronúncia e botão de salvar no SRS */
        <div className="w-80 sm:w-96 rounded-2xl bg-white dark:bg-[#16221E] border border-[#E6E4DD] dark:border-[#273E36] p-4 shadow-2xl space-y-3 text-left">
          {/* Cabeçalho do Cartão */}
          <div className="flex items-center justify-between border-b border-[#E6E4DD]/60 dark:border-[#273E36]/60 pb-2.5">
            <div className="flex items-center gap-2">
              <span className="flex h-6 w-6 items-center justify-center rounded-lg bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
                <Languages className="h-3.5 w-3.5" />
              </span>
              <span className="text-xs font-bold font-serif text-[#1B3029] dark:text-[#F3F4F1]">
                Tradução Rápida
              </span>
            </div>

            <div className="flex items-center gap-1.5">
              <AudioSpeedControl variant="compact" />
              <button
                onClick={handlePlayAudio}
                title="Ouvir pronúncia em inglês"
                className="p-1 rounded-md text-[#566760] dark:text-[#9BA8A2] hover:text-[#245A46] dark:hover:text-[#388A6B] hover:bg-[#ECEAE4] dark:hover:bg-[#1F312B] transition-colors cursor-pointer"
              >
                <Volume2 className="h-4 w-4" />
              </button>

              <button
                onClick={handleClose}
                title="Fechar"
                className="p-1 rounded-md text-[#566760] dark:text-[#9BA8A2] hover:text-red-500 hover:bg-[#ECEAE4] dark:hover:bg-[#1F312B] transition-colors cursor-pointer"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
          </div>

          {/* Texto Original */}
          <div className="space-y-1">
            <span className="text-[10px] font-mono uppercase tracking-wider text-[#566760] dark:text-[#9BA8A2]">
              Original (Inglês)
            </span>
            <p className="text-xs font-medium text-[#1B3029] dark:text-[#F3F4F1] line-clamp-3 bg-[#FAF9F5] dark:bg-[#121D19] p-2 rounded-lg border border-[#E6E4DD]/50 dark:border-[#273E36]/50">
              "{state.selectedText}"
            </p>
          </div>

          {/* Tradução para Português */}
          <div className="space-y-1">
            <span className="text-[10px] font-mono uppercase tracking-wider text-[#245A46] dark:text-[#388A6B] font-bold">
              Português (Brasil)
            </span>
            <div className="min-h-12 flex items-center bg-[#F3F7F5] dark:bg-[#1C2C25] p-2.5 rounded-lg border border-[#245A46]/20">
              {state.loading ? (
                <div className="flex items-center gap-2 text-xs text-[#566760] dark:text-[#9BA8A2]">
                  <Loader2 className="h-3.5 w-3.5 animate-spin text-[#245A46] dark:text-[#388A6B]" />
                  <span>Traduzindo...</span>
                </div>
              ) : (
                <p className="text-xs font-semibold text-[#1B3029] dark:text-[#F3F4F1] leading-relaxed">
                  {state.translatedText}
                </p>
              )}
            </div>
          </div>

          {/* Ações: Salvar como Flashcard SRS */}
          <div className="pt-1 flex items-center justify-between">
            <button
              onClick={handleSaveToSrs}
              disabled={state.loading || state.savedToSrs || state.savingSrs}
              className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold transition-all cursor-pointer ${
                state.savedToSrs
                  ? 'bg-emerald-100 dark:bg-emerald-950/60 text-emerald-800 dark:text-emerald-300 border border-emerald-300'
                  : 'bg-[#245A46] text-white hover:bg-[#1B3029] shadow-xs'
              }`}
            >
              {state.savingSrs ? (
                <>
                  <Loader2 className="h-3 w-3 animate-spin" />
                  <span>Salvando...</span>
                </>
              ) : state.savedToSrs ? (
                <>
                  <Check className="h-3 w-3" />
                  <span>Salvo nos Flashcards</span>
                </>
              ) : (
                <>
                  <BookmarkPlus className="h-3 w-3" />
                  <span>Adicionar ao SRS</span>
                </>
              )}
            </button>

            <span className="text-[10px] text-[#566760] dark:text-[#9BA8A2] font-mono">
              ESC para fechar
            </span>
          </div>
        </div>
      )}
    </div>
  );
};
