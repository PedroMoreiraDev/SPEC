import React, { useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { api } from '../../api/client';
import { useThemeStore } from '../../store/themeStore';
import { SrsCard, SrsRating } from '../../types';
import {
  RotateCcw,
  ArrowLeft,
  CheckCircle2,
  Brain,
  Sun,
  Moon,
  Volume2,
  Sparkles,
  Layers,
  AlertCircle,
  Check
} from 'lucide-react';
import { useSpeech } from '../../hooks/useSpeech';
import { AudioSpeedControl } from '../../components/audio/AudioSpeedControl';

type ReviewMode = 'CLASSIC' | 'CLOZE';

function escapeRegex(value: string): string {
  return value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

function normalizeAnswer(value: string): string {
  return value
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9'\s-]/g, '')
    .replace(/\s+/g, ' ');
}

export const SrsReviewPage: React.FC = () => {
  const [currentIndex, setCurrentIndex] = useState(0);
  const [isFlipped, setIsFlipped] = useState(false);
  const [isSessionFinished, setIsSessionFinished] = useState(false);
  const [reviewMode, setReviewMode] = useState<ReviewMode>('CLOZE');
  const [clozeInput, setClozeInput] = useState('');
  const [clozeChecked, setClozeChecked] = useState<'CORRECT' | 'INCORRECT' | null>(null);

  const { theme, toggleTheme } = useThemeStore();
  const queryClient = useQueryClient();
  const navigate = useNavigate();
  const { speak } = useSpeech();

  const { data: dueCards = [], isLoading } = useQuery<SrsCard[]>({
    queryKey: ['srs-due-cards'],
    queryFn: () => api.get<SrsCard[]>('/srs/cards/due?limit=20'),
  });

  const reviewMutation = useMutation({
    mutationFn: ({ cardId, rating }: { cardId: string; rating: SrsRating }) =>
      api.post(`/srs/cards/${cardId}/review`, { rating }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['srs-stats'] });
      setIsFlipped(false);
      setClozeInput('');
      setClozeChecked(null);
      if (currentIndex + 1 < dueCards.length) {
        setCurrentIndex((prev) => prev + 1);
      } else {
        setIsSessionFinished(true);
      }
    },
  });

  const currentCard = dueCards[currentIndex];

  const clozeData = useMemo(() => {
    if (!currentCard) {
      return { before: '', after: '', hasInlineMatch: false };
    }
    const expr = (currentCard.expression || '').trim();
    const ctx = (currentCard.contextSentence || '').trim();
    if (expr && ctx) {
      const regex = new RegExp(escapeRegex(expr), 'i');
      const match = regex.exec(ctx);
      if (match && match.index !== undefined) {
        return {
          before: ctx.slice(0, match.index),
          after: ctx.slice(match.index + match[0].length),
          hasInlineMatch: true,
        };
      }
    }
    return { before: ctx, after: '', hasInlineMatch: false };
  }, [currentCard]);

  const handleRate = (rating: SrsRating) => {
    if (!currentCard) return;
    reviewMutation.mutate({ cardId: currentCard.id, rating });
  };

  const handleCheckCloze = (e?: React.FormEvent) => {
    if (e) e.preventDefault();
    if (!currentCard) return;
    const expected = normalizeAnswer(currentCard.expression);
    const actual = normalizeAnswer(clozeInput);
    const isMatch = actual.length > 0 && (actual === expected || expected.includes(actual) && actual.length >= Math.max(4, expected.length - 3));
    setClozeChecked(isMatch ? 'CORRECT' : 'INCORRECT');
    setIsFlipped(true);
    speak(currentCard.contextSentence || currentCard.expression);
  };

  const switchMode = (mode: ReviewMode) => {
    setReviewMode(mode);
    setIsFlipped(false);
    setClozeInput('');
    setClozeChecked(null);
  };

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-[#F6F3EC] dark:bg-[#070E0B] transition-colors">
        <div className="text-center space-y-3">
          <Brain className="h-8 w-8 text-[#245A46] dark:text-[#388A6B] animate-pulse mx-auto" />
          <p className="text-sm font-semibold text-[#1B3029] dark:text-[#F4F5F0]">Carregando cartões para revisão...</p>
        </div>
      </div>
    );
  }

  if (dueCards.length === 0 || isSessionFinished) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-[#F6F3EC] dark:bg-[#070E0B] px-4 transition-colors">
        <div className="max-w-md w-full bg-white dark:bg-[#0E1A15]/90 rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] p-8 text-center space-y-6 shadow-xs">
          <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-2xl bg-[#E8F0EC] dark:bg-[#1D352B] text-[#245A46] dark:text-[#388A6B] border border-[#DFD9CC] dark:border-white/[0.08]">
            <CheckCircle2 className="h-8 w-8 text-[#245A46] dark:text-[#388A6B]" />
          </div>
          <div>
            <h2 className="text-2xl font-bold font-serif text-[#1B3029] dark:text-[#F4F5F0]">Revisão Concluída!</h2>
            <p className="text-sm text-[#566760] dark:text-[#9FB0A8] mt-1">
              Todos os cartões previstos para hoje pelo algoritmo FSRS foram revisados com sucesso.
            </p>
          </div>
          <button
            onClick={() => navigate('/dashboard')}
            className="w-full py-2.5 px-4 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] font-bold text-sm active:scale-[0.99] transition-all shadow-xs cursor-pointer"
          >
            Voltar ao Painel Principal
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#F6F3EC] dark:bg-[#070E0B] flex flex-col justify-between py-6 px-4 transition-colors duration-150">
      {/* Top Header */}
      <div className="mx-auto w-full max-w-zen flex flex-wrap items-center justify-between gap-3 pb-4 border-b border-[#DFD9CC] dark:border-white/[0.08]">
        <button
          onClick={() => navigate('/dashboard')}
          className="flex items-center gap-1.5 text-xs font-semibold text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-[#F3F4F1] transition-colors cursor-pointer"
        >
          <ArrowLeft className="h-4 w-4 text-[#245A46] dark:text-[#388A6B]" />
          Voltar ao Painel
        </button>

        {/* Seletor de Modo: Cloze Contextual vs Clássico */}
        <div className="inline-flex items-center p-1 rounded-xl bg-[#ECEAE4] dark:bg-[#13261F] border border-[#DFD9CC] dark:border-white/[0.08]">
          <button
            type="button"
            onClick={() => switchMode('CLOZE')}
            className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-bold transition-colors cursor-pointer ${
              reviewMode === 'CLOZE'
                ? 'bg-[#E5A93C] text-[#070E0B] shadow-2xs'
                : 'text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-white'
            }`}
          >
            <Sparkles className="h-3.5 w-3.5" />
            <span>Cloze Contextual</span>
          </button>
          <button
            type="button"
            onClick={() => switchMode('CLASSIC')}
            className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-bold transition-colors cursor-pointer ${
              reviewMode === 'CLASSIC'
                ? 'bg-[#E5A93C] text-[#070E0B] shadow-2xs'
                : 'text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-white'
            }`}
          >
            <Layers className="h-3.5 w-3.5" />
            <span>Clássico</span>
          </button>
        </div>

        <div className="flex items-center gap-2.5">
          <AudioSpeedControl variant="compact" />
          <span className="text-xs font-mono font-bold text-[#1B3029] dark:text-[#F4F5F0] px-2.5 py-1 rounded-md bg-[#ECEAE4] dark:bg-[#1F312B] border border-[#DFD9CC] dark:border-white/[0.08]">
            Cartão {currentIndex + 1} de {dueCards.length}
          </span>
          <button
            onClick={toggleTheme}
            type="button"
            title="Alternar tema"
            className="p-1 rounded-md text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-[#F3F4F1] cursor-pointer"
          >
            {theme === 'dark' ? <Sun className="h-4 w-4 text-[#E5A93C]" /> : <Moon className="h-4 w-4 text-[#245A46]" />}
          </button>
        </div>
      </div>

      {/* Área Principal do Flashcard */}
      <div className="mx-auto w-full max-w-zen flex-1 flex flex-col items-center justify-center py-6">
        {reviewMode === 'CLOZE' ? (
          /* ================================================================
             MODO CLOZE CONTEXTUAL (EVOCAÇÃO ATIVA NA FRASE REAL)
          ================================================================ */
          <div className="w-full rounded-3xl bg-white dark:bg-[#0E1A15]/95 border border-[#DFD9CC] dark:border-white/[0.1] p-6 sm:p-9 shadow-sm space-y-6">
            <div className="flex items-center justify-between text-xs text-[#566760] dark:text-[#9FB0A8] font-mono">
              <span>MODO CLOZE • {currentCard.state}</span>
              <span>FSRS STABILITY: {currentCard.stability.toFixed(1)}d</span>
            </div>

            {/* Pista Semântica em PT-BR */}
            <div className="p-3.5 rounded-2xl bg-[#E8F0EC] dark:bg-[#13261F] border border-[#379472]/25 text-center">
              <span className="text-[10px] font-mono font-bold uppercase tracking-widest text-[#1C4F3C] dark:text-[#49B58C] block mb-1">
                Significado Alvo (Evocação Ativa)
              </span>
              <p className="text-base sm:text-lg font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                {currentCard.translationPt}
              </p>
            </div>

            {/* Frase Contextual com Lacuna */}
            <div className="text-center py-2 space-y-3">
              <p className="text-lg sm:text-2xl font-serif leading-relaxed text-[#1B3029] dark:text-[#F4F5F0]">
                {clozeData.hasInlineMatch ? (
                  <>
                    &ldquo;{clozeData.before}
                    <span
                      className={`inline-block mx-1 px-3 py-0.5 rounded-xl font-sans font-bold border-b-2 transition-colors ${
                        isFlipped
                          ? 'bg-[#379472]/20 text-[#1C4F3C] dark:text-[#49B58C] border-[#379472]'
                          : 'bg-[#E5A93C]/20 text-[#B87F1E] dark:text-[#E5A93C] border-[#E5A93C]'
                      }`}
                    >
                      {isFlipped ? currentCard.expression : '________'}
                    </span>
                    {clozeData.after}&rdquo;
                  </>
                ) : (
                  <>
                    <span className="block text-sm text-[#566760] dark:text-[#9FB0A8] mb-2">
                      Complete a expressão em inglês correspondente:
                    </span>
                    <span
                      className={`inline-block px-4 py-1 rounded-xl font-sans font-bold border-b-2 ${
                        isFlipped
                          ? 'bg-[#379472]/20 text-[#1C4F3C] dark:text-[#49B58C] border-[#379472]'
                          : 'bg-[#E5A93C]/20 text-[#B87F1E] dark:text-[#E5A93C] border-[#E5A93C]'
                      }`}
                    >
                      {isFlipped ? currentCard.expression : '________'}
                    </span>
                  </>
                )}
              </p>

              {isFlipped && (
                <div className="flex items-center justify-center gap-2 pt-1">
                  <button
                    type="button"
                    onClick={() => speak(currentCard.expression)}
                    className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-[#E8F0EC] dark:bg-[#13261F] text-[#1C4F3C] dark:text-[#E5A93C] text-xs font-bold cursor-pointer"
                  >
                    <Volume2 className="h-3.5 w-3.5" />
                    <span>Ouvir Expressão</span>
                  </button>
                  {currentCard.contextSentence && (
                    <button
                      type="button"
                      onClick={() => speak(currentCard.contextSentence)}
                      className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-[#ECEAE4] dark:bg-[#1F312B] text-[#1B3029] dark:text-[#F4F5F0] text-xs font-semibold cursor-pointer"
                    >
                      <Volume2 className="h-3.5 w-3.5" />
                      <span>Ouvir Frase</span>
                    </button>
                  )}
                </div>
              )}
            </div>

            {/* Campo de Evocação Ativa antes de revelar */}
            {!isFlipped ? (
              <form onSubmit={handleCheckCloze} className="space-y-3">
                <div className="flex flex-col sm:flex-row gap-2.5">
                  <input
                    type="text"
                    value={clozeInput}
                    onChange={(e) => setClozeInput(e.target.value)}
                    placeholder="Digite o chunk em inglês que preenche a lacuna..."
                    autoFocus
                    className="flex-1 px-4 py-3 rounded-xl border border-[#DFD9CC] dark:border-white/[0.12] bg-[#F6F3EC]/60 dark:bg-[#070E0B] text-sm text-[#1B3029] dark:text-[#F4F5F0] focus:outline-hidden focus:ring-2 focus:ring-[#E5A93C]"
                  />
                  <button
                    type="submit"
                    className="px-5 py-3 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-xs font-bold shadow-xs transition-colors cursor-pointer shrink-0"
                  >
                    Verificar &amp; Revelar
                  </button>
                </div>

                <div className="flex items-center justify-between text-xs text-[#566760] dark:text-[#9FB0A8]">
                  <span>Pressione Enter para conferir ou revele diretamente.</span>
                  <button
                    type="button"
                    onClick={() => {
                      setIsFlipped(true);
                      speak(currentCard.expression);
                    }}
                    className="font-semibold text-[#B87F1E] dark:text-[#E5A93C] hover:underline cursor-pointer"
                  >
                    Apenas revelar resposta
                  </button>
                </div>
              </form>
            ) : (
              <div className="space-y-3 animate-fadeIn">
                {clozeChecked && (
                  <div
                    className={`p-3.5 rounded-xl border text-xs flex items-center gap-2.5 ${
                      clozeChecked === 'CORRECT'
                        ? 'bg-emerald-500/10 border-emerald-500/35 text-emerald-900 dark:text-emerald-200'
                        : 'bg-amber-500/10 border-amber-500/35 text-amber-900 dark:text-amber-200'
                    }`}
                  >
                    {clozeChecked === 'CORRECT' ? (
                      <Check className="h-4 w-4 text-emerald-500 shrink-0" />
                    ) : (
                      <AlertCircle className="h-4 w-4 text-amber-500 shrink-0" />
                    )}
                    <span>
                      {clozeChecked === 'CORRECT' ? (
                        <>
                          <strong>Na mosca!</strong> Você evocou <strong>“{currentCard.expression}”</strong> no contexto real.
                        </>
                      ) : (
                        <>
                          Você digitou <em>“{clozeInput || '(em branco)'}”</em>. A forma exata é{' '}
                          <strong>“{currentCard.expression}”</strong>.
                        </>
                      )}
                    </span>
                  </div>
                )}

                {currentCard.notes && (
                  <p className="text-xs text-[#566760] dark:text-[#9FB0A8] text-center italic">
                    💡 {currentCard.notes}
                  </p>
                )}
              </div>
            )}
          </div>
        ) : (
          /* ================================================================
             MODO CLÁSSICO 3D FLIP
          ================================================================ */
          <div
            onClick={() => setIsFlipped(!isFlipped)}
            className="relative w-full h-80 sm:h-96 cursor-pointer select-none perspective-1000"
          >
            <div
              className={`w-full h-full duration-500 transform-style-3d transition-transform ${
                isFlipped ? 'rotate-y-180' : ''
              }`}
            >
              {/* Frente do Cartão */}
              <div className="absolute inset-0 backface-hidden bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC] dark:border-white/[0.08] rounded-2xl p-8 flex flex-col justify-between shadow-xs hover:border-[#245A46] dark:hover:border-[#388A6B] transition-colors">
                <div className="flex items-center justify-between text-xs text-[#566760] dark:text-[#9FB0A8] font-mono">
                  <span>ESTADO: {currentCard.state}</span>
                  <span>FSRS STABILITY: {currentCard.stability.toFixed(1)}d</span>
                </div>

                <div className="text-center space-y-4">
                  <div className="flex items-center justify-center gap-3">
                    <h3 className="text-3xl font-bold tracking-tight text-[#1B3029] dark:text-[#F4F5F0]">
                      {currentCard.expression}
                    </h3>
                    <button
                      type="button"
                      title="Ouvir pronúncia da expressão"
                      onClick={(e) => {
                        e.stopPropagation();
                        speak(currentCard.expression);
                      }}
                      className="p-2 rounded-full bg-[#E8F0EC] dark:bg-[#1D352B] text-[#245A46] dark:text-[#388A6B] hover:bg-[#D5E5DD] dark:hover:bg-[#254538] transition-colors shadow-xs"
                    >
                      <Volume2 className="h-5 w-5" />
                    </button>
                  </div>
                  <div className="flex items-center justify-center gap-2 max-w-md mx-auto">
                    <p className="text-sm text-[#566760] dark:text-[#9FB0A8] italic leading-relaxed">
                      "{currentCard.contextSentence}"
                    </p>
                    <button
                      type="button"
                      title="Ouvir frase completa"
                      onClick={(e) => {
                        e.stopPropagation();
                        speak(currentCard.contextSentence);
                      }}
                      className="p-1 rounded-md text-[#566760] dark:text-[#9FB0A8] hover:text-[#245A46] dark:hover:text-[#388A6B] transition-colors shrink-0"
                    >
                      <Volume2 className="h-3.5 w-3.5" />
                    </button>
                  </div>
                </div>

                <div className="flex items-center justify-center gap-2 text-xs text-[#566760] dark:text-[#9FB0A8]">
                  <RotateCcw className="h-3.5 w-3.5 text-[#245A46] dark:text-[#388A6B]" />
                  <span>Toque no cartão para revelar o significado e autoavaliar</span>
                </div>
              </div>

              {/* Verso do Cartão */}
              <div className="absolute inset-0 backface-hidden rotate-y-180 bg-[#1B3029] dark:bg-[#1F312B] text-white rounded-2xl p-8 flex flex-col justify-between shadow-lg border border-[#DFD9CC] dark:border-white/[0.08]">
                <div className="flex items-center justify-between text-xs text-[#A7D7C5] font-mono">
                  <span>SIGNIFICADO CONTEXTUAL</span>
                  <span className="text-[#E5A93C] font-semibold">REPS: {currentCard.reps}</span>
                </div>

                <div className="text-center space-y-3">
                  <div className="flex items-center justify-center gap-2">
                    <h4 className="text-2xl font-bold text-white">
                      {currentCard.translationPt}
                    </h4>
                    <button
                      type="button"
                      title="Ouvir em inglês novamente"
                      onClick={(e) => {
                        e.stopPropagation();
                        speak(currentCard.expression);
                      }}
                      className="p-1.5 rounded-full bg-[#245A46] text-white hover:bg-[#2D7359] transition-colors"
                    >
                      <Volume2 className="h-4 w-4" />
                    </button>
                  </div>
                  {currentCard.notes && (
                    <p className="text-xs text-[#E8F0EC] dark:text-[#9FB0A8] max-w-md mx-auto">
                      {currentCard.notes}
                    </p>
                  )}
                </div>

                <div className="text-center text-xs text-[#A7D7C5]">
                  Selecione o grau de facilidade com que você se lembrou:
                </div>
              </div>
            </div>
          </div>
        )}

        {/* 4 Botões FSRS abaixo do Card */}
        {isFlipped && (
          <div className="w-full max-w-zen mt-6 grid grid-cols-4 gap-2 sm:gap-3">
            <button
              onClick={() => handleRate('AGAIN')}
              disabled={reviewMutation.isPending}
              className="py-3 px-2 rounded-xl bg-[#DC2626] text-white text-xs font-bold hover:bg-[#B91C1C] transition-all shadow-xs text-center cursor-pointer"
            >
              <div>Errei</div>
              <div className="text-[10px] font-normal opacity-80 mt-0.5">&lt; 1 dia</div>
            </button>

            <button
              onClick={() => handleRate('HARD')}
              disabled={reviewMutation.isPending}
              className="py-3 px-2 rounded-xl bg-[#D97706] text-white text-xs font-bold hover:bg-[#B45309] transition-all shadow-xs text-center cursor-pointer"
            >
              <div>Difícil</div>
              <div className="text-[10px] font-normal opacity-80 mt-0.5">~ 1-2 dias</div>
            </button>

            <button
              onClick={() => handleRate('GOOD')}
              disabled={reviewMutation.isPending}
              className="py-3 px-2 rounded-xl bg-[#245A46] dark:bg-[#2D7359] text-white text-xs font-bold hover:bg-[#1C4737] dark:hover:bg-[#388A6B] transition-all shadow-xs text-center cursor-pointer"
            >
              <div>Bom</div>
              <div className="text-[10px] font-normal opacity-80 mt-0.5">~ 3-4 dias</div>
            </button>

            <button
              onClick={() => handleRate('EASY')}
              disabled={reviewMutation.isPending}
              className="py-3 px-2 rounded-xl bg-[#2B5773] dark:bg-[#38BDF8] text-white dark:text-slate-950 text-xs font-bold hover:bg-[#204258] dark:hover:bg-[#7DD3FC] transition-all shadow-xs text-center cursor-pointer"
            >
              <div>Fácil</div>
              <div className="text-[10px] font-normal opacity-80 mt-0.5">&gt; 6 dias</div>
            </button>
          </div>
        )}
      </div>

      <div />
    </div>
  );
};
