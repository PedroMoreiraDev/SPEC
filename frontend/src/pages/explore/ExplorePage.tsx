import React, { useState, useEffect, useRef } from 'react';
import { api } from '../../api/client';
import { useAuthStore } from '../../store/authStore';
import { CefrLevel, ImmersionContent, VocabularyChunk } from '../../types';
import {
  Compass,
  Search,
  Sparkles,
  Clock,
  BookMarked,
  CheckCircle2,
  XCircle,
  Plus,
  Check,
  Lightbulb,
  ChevronRight,
  AlertCircle,
  Highlighter,
  Volume2
} from 'lucide-react';
import { useSpeech } from '../../hooks/useSpeech';
import { AudioSpeedControl } from '../../components/audio/AudioSpeedControl';

export const ExplorePage: React.FC = () => {
  const { user } = useAuthStore();
  const { speak } = useSpeech();
  const [topic, setTopic] = useState('');
  const [targetCefr, setTargetCefr] = useState<CefrLevel>(user?.currentCefrLevel || 'B1');
  const [isLoading, setIsLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [content, setContent] = useState<ImmersionContent | null>(null);
  const [trendingTopics, setTrendingTopics] = useState<string[]>([]);

  // Estado para vocabulário selecionado / popover
  const [selectedWord, setSelectedWord] = useState<VocabularyChunk | null>(null);
  const [savingCard, setSavingCard] = useState(false);
  const [savedCardSuccess, setSavedCardSuccess] = useState(false);
  const [saveCardError, setSaveCardError] = useState<string | null>(null);

  // Estado para seleção livre de texto com o cursor
  const [selectionTooltip, setSelectionTooltip] = useState<{
    text: string;
    context: string;
    x: number;
    y: number;
  } | null>(null);
  const [isLookingUp, setIsLookingUp] = useState(false);

  // Estado para os exercícios
  const [userAnswers, setUserAnswers] = useState<Record<string, number>>({});
  const [showExplanations, setShowExplanations] = useState<Record<string, boolean>>({});

  const articleContainerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    // Buscar trending topics
    api.get<string[]>('/immersion/trending')
      .then(data => {
        if (Array.isArray(data) && data.length > 0) {
          setTrendingTopics(data);
        } else {
          setTrendingTopics(['GTA 6', 'Formula 1', 'SpaceX', 'Artificial Intelligence', 'Tokyo Street Food']);
        }
      })
      .catch(() => {
        setTrendingTopics(['GTA 6', 'Formula 1', 'SpaceX', 'Artificial Intelligence', 'Tokyo Street Food']);
      });
  }, []);

  // Monitora clique fora para fechar o floating tooltip de seleção
  useEffect(() => {
    const handleClickOutside = (e: MouseEvent) => {
      const target = e.target as HTMLElement;
      if (!target.closest('#selection-lookup-pill')) {
        setSelectionTooltip(null);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const handleGenerate = async (customTopic?: string) => {
    const topicToSearch = (customTopic || topic).trim();
    if (!topicToSearch) return;

    if (customTopic) {
      setTopic(customTopic);
    }

    setIsLoading(true);
    setErrorMessage(null);
    setSelectedWord(null);
    setSelectionTooltip(null);
    setUserAnswers({});
    setShowExplanations({});

    try {
      const data = await api.post<ImmersionContent>('/immersion/generate', {
        topic: topicToSearch,
        targetCefr: targetCefr
      });

      if (!data || !data.title) {
        throw new Error('Resposta inválida do servidor ao gerar conteúdo.');
      }

      setContent(data);
    } catch (err: any) {
      console.error('Erro ao gerar imersão:', err);
      setErrorMessage(
        err?.message || 'Não foi possível gerar a imersão agora. Verifique a conexão com o servidor e tente novamente.'
      );
    } finally {
      setIsLoading(false);
    }
  };

  const handleSaveToSrs = async (vocab: VocabularyChunk) => {
    setSavingCard(true);
    setSavedCardSuccess(false);
    try {
      await api.post('/srs/cards', {
        expression: vocab.expression,
        translationPt: vocab.translationPt,
        contextSentence: vocab.contextSentence,
        notes: vocab.explanation || `Salvo da Imersão Livre: ${content?.topic || 'Tópico de interesse'}`
      });
      setSavedCardSuccess(true);
      setSaveCardError(null);
      setTimeout(() => setSavedCardSuccess(false), 3000);
    } catch (err: any) {
      console.error('Erro ao salvar no SRS:', err);
      setSaveCardError('Faça login na plataforma para salvar expressões no seu deck.');
      setTimeout(() => setSaveCardError(null), 4000);
    } finally {
      setSavingCard(false);
    }
  };

  const handleSelectOption = (exerciseId: string, optionIndex: number) => {
    setUserAnswers(prev => ({ ...prev, [exerciseId]: optionIndex }));
    setShowExplanations(prev => ({ ...prev, [exerciseId]: true }));
  };

  // Captura seleção de qualquer trecho com o mouse no texto
  const handleTextMouseUp = () => {
    const selection = window.getSelection();
    if (!selection || selection.isCollapsed) {
      return;
    }

    const selectedText = selection.toString().trim();
    if (selectedText.length < 2 || selectedText.length > 120) {
      return;
    }

    const range = selection.getRangeAt(0);
    const rect = range.getBoundingClientRect();

    // Encontra a frase de contexto completa
    let sentenceContext = selectedText;
    const anchorNode = selection.anchorNode;
    if (anchorNode && anchorNode.textContent) {
      const fullParagraph = anchorNode.textContent;
      const index = fullParagraph.indexOf(selectedText);
      if (index !== -1) {
        const start = Math.max(0, fullParagraph.lastIndexOf('.', index) + 1);
        let end = fullParagraph.indexOf('.', index + selectedText.length);
        if (end === -1) end = fullParagraph.length;
        sentenceContext = fullParagraph.substring(start, end + 1).trim();
      }
    }

    setSelectionTooltip({
      text: selectedText,
      context: sentenceContext || selectedText,
      x: rect.left + rect.width / 2,
      y: rect.top + window.scrollY - 10
    });
  };

  // Executa o lookup da expressão selecionada
  const handleLookupSelection = async () => {
    if (!selectionTooltip) return;

    setIsLookingUp(true);
    try {
      const result = await api.post<VocabularyChunk>('/immersion/lookup', {
        expression: selectionTooltip.text,
        contextSentence: selectionTooltip.context
      });

      setSelectedWord(result);
      setSavedCardSuccess(false);

      // Adiciona na lista de vocabulário do artigo se ainda não estiver
      if (content) {
        const exists = content.highlightedVocabulary.some(
          v => v.expression.toLowerCase() === result.expression.toLowerCase()
        );
        if (!exists) {
          setContent({
            ...content,
            highlightedVocabulary: [result, ...content.highlightedVocabulary]
          });
        }
      }

      setSelectionTooltip(null);
      // Limpa a seleção do navegador
      window.getSelection()?.removeAllRanges();
    } catch (err) {
      console.error('Erro no lookup da expressão:', err);
    } finally {
      setIsLookingUp(false);
    }
  };

  // Renderiza parágrafos com destaque interativo para as expressões
  const renderInteractiveParagraphs = (paragraphs: string[], vocabList: VocabularyChunk[]) => {
    if (!paragraphs || paragraphs.length === 0) return null;

    return (
      <div
        ref={articleContainerRef}
        onMouseUp={handleTextMouseUp}
        className="space-y-5 text-base md:text-lg leading-relaxed text-[#263B36] dark:text-[#E2E8E5] select-text"
      >
        {paragraphs.map((p, pIdx) => {
          let segments: { text: string; vocab?: VocabularyChunk }[] = [{ text: p }];

          if (vocabList && vocabList.length > 0) {
            vocabList.forEach((chunk) => {
              if (!chunk.expression) return;
              const newSegments: { text: string; vocab?: VocabularyChunk }[] = [];
              segments.forEach((seg) => {
                if (seg.vocab) {
                  newSegments.push(seg);
                  return;
                }

                const lowerText = seg.text.toLowerCase();
                const lowerExpr = chunk.expression.toLowerCase();
                const foundIdx = lowerText.indexOf(lowerExpr);

                if (foundIdx !== -1) {
                  const before = seg.text.substring(0, foundIdx);
                  const match = seg.text.substring(foundIdx, foundIdx + chunk.expression.length);
                  const after = seg.text.substring(foundIdx + chunk.expression.length);

                  if (before) newSegments.push({ text: before });
                  newSegments.push({ text: match, vocab: chunk });
                  if (after) newSegments.push({ text: after });
                } else {
                  newSegments.push(seg);
                }
              });
              segments = newSegments;
            });
          }

          return (
            <p key={pIdx} className="font-serif">
              {segments.map((seg, sIdx) => {
                if (seg.vocab) {
                  const isSelected = selectedWord?.expression.toLowerCase() === seg.vocab.expression.toLowerCase();
                  return (
                    <button
                      key={sIdx}
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        setSelectedWord(seg.vocab!);
                        setSavedCardSuccess(false);
                      }}
                      className={`inline-block px-1.5 py-0.5 mx-0.5 rounded transition-all cursor-pointer border-b-2 font-medium ${isSelected
                        ? 'bg-[#245A46] text-white border-[#1B3029] dark:bg-[#2D7359] dark:border-[#388A6B]'
                        : 'bg-[#FEF3C7] dark:bg-[#33230A] text-[#92400E] dark:text-[#FBBF24] border-[#F59E0B] hover:bg-[#FDE68A] dark:hover:bg-[#45300F]'
                        }`}
                    >
                      {seg.text}
                    </button>
                  );
                }
                return <span key={sIdx}>{seg.text}</span>;
              })}
            </p>
          );
        })}
      </div>
    );
  };

  return (
    <div className="min-h-screen py-8 px-4 sm:px-6 lg:px-8 max-w-7xl mx-auto relative">
      {/* Floating Selection Lookup Pill */}
      {selectionTooltip && (
        <div
          id="selection-lookup-pill"
          style={{
            position: 'absolute',
            left: `${selectionTooltip.x}px`,
            top: `${selectionTooltip.y}px`,
            transform: 'translate(-50%, -100%)',
            zIndex: 50
          }}
          className="animate-in fade-in zoom-in-95 duration-150"
        >
          <div className="flex items-center gap-1.5 shadow-xl rounded-full bg-[#1B3029] dark:bg-[#2D7359] p-1 border border-[#245A46] dark:border-[#388A6B]">
            <button
              type="button"
              title="Ouvir pronúncia"
              onClick={(e) => {
                e.stopPropagation();
                speak(selectionTooltip.text);
              }}
              className="p-1.5 rounded-full bg-white/10 hover:bg-white/20 text-white transition-colors cursor-pointer"
            >
              <Volume2 className="h-3.5 w-3.5" />
            </button>
            <button
              onClick={handleLookupSelection}
              disabled={isLookingUp}
              className="flex items-center gap-2 pr-3 py-1.5 text-white text-xs font-semibold hover:opacity-90 transition-opacity cursor-pointer"
            >
              {isLookingUp ? (
                <>
                  <div className="w-3.5 h-3.5 border-2 border-white border-t-transparent rounded-full animate-spin" />
                  <span>Traduzindo...</span>
                </>
              ) : (
                <>
                  <Sparkles className="h-3.5 w-3.5 text-[#FBBF24]" />
                  <span>Traduzir e Salvar: "{selectionTooltip.text.length > 20 ? selectionTooltip.text.substring(0, 20) + '...' : selectionTooltip.text}"</span>
                </>
              )}
            </button>
          </div>
        </div>
      )}

      {/* Top Banner / Hero */}
      <div className="mb-8">
        <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-[#245A46] dark:text-[#388A6B] mb-2">
          <Compass className="h-4 w-4" />
          <span>Imersão Livre Personalizada</span>
        </div>
        <h1 className="text-3xl sm:text-4xl font-extrabold tracking-tight text-[#1B3029] dark:text-[#F4F5F0]">
          Aprenda Inglês com o que Você Ama
        </h1>
        <p className="mt-2 text-base text-[#566760] dark:text-[#9FB0A8] max-w-3xl">
          Digite qualquer assunto do seu interesse para gerar artigos adaptados ao seu nível CEFR, assistir a conteúdos reais e salvar qualquer expressão ou trecho selecionado com 1 clique no seu deck de repetição espaçada (FSRS).
        </p>

        {/* Input Bar */}
        <div className="mt-6 flex flex-col sm:flex-row gap-3 items-stretch">
          <div className="relative flex-1">
            <Search className="absolute left-3.5 top-1/2 -translate-y-1/2 h-5 w-5 text-[#566760] dark:text-[#9FB0A8]" />
            <input
              type="text"
              value={topic}
              onChange={(e) => setTopic(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === 'Enter') {
                  e.preventDefault();
                  handleGenerate();
                }
              }}
              placeholder="Ex: GTA 6, Formula 1, Elden Ring, The Last of Us, Cinema Noir..."
              className="w-full pl-11 pr-4 py-3 rounded-xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 text-[#1B3029] dark:text-[#F4F5F0] placeholder-[#8F9E97] dark:placeholder-[#64746D] focus:outline-hidden focus:ring-2 focus:ring-[#245A46] dark:focus:ring-[#2D7359] shadow-xs text-base"
            />
          </div>

          <div className="flex gap-2">
            <select
              value={targetCefr}
              onChange={(e) => setTargetCefr(e.target.value as CefrLevel)}
              className="px-3 py-3 rounded-xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 text-[#1B3029] dark:text-[#F4F5F0] font-mono text-sm font-semibold focus:outline-hidden focus:ring-2 focus:ring-[#245A46] shadow-xs cursor-pointer"
            >
              <option value="A1">A1 - Iniciante</option>
              <option value="A2">A2 - Básico</option>
              <option value="B1">B1 - Intermediário</option>
              <option value="B2">B2 - Independente</option>
              <option value="C1">C1 - Avançado</option>
            </select>

            <button
              onClick={() => handleGenerate()}
              disabled={isLoading || !topic.trim()}
              className="px-6 py-3 rounded-xl bg-[#245A46] hover:bg-[#1B4334] dark:bg-[#2D7359] dark:hover:bg-[#235844] text-white font-semibold flex items-center justify-center gap-2 transition-all shadow-xs disabled:opacity-50 disabled:cursor-not-allowed shrink-0 cursor-pointer"
            >
              {isLoading ? (
                <>
                  <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                  <span>Gerando...</span>
                </>
              ) : (
                <>
                  <Sparkles className="h-4 w-4" />
                  <span>Explorar Tema</span>
                </>
              )}
            </button>
          </div>
        </div>

        {/* Mensagem de Erro (se houver) */}
        {errorMessage && (
          <div className="mt-4 p-4 rounded-xl border border-red-200 dark:border-red-900/50 bg-red-50 dark:bg-red-950/20 text-red-700 dark:text-red-400 flex items-center gap-3 text-sm">
            <AlertCircle className="h-5 w-5 shrink-0" />
            <span>{errorMessage}</span>
          </div>
        )}

        {/* Trending Suggestions */}
        <div className="mt-4 flex items-center gap-2 flex-wrap">
          <span className="text-xs font-medium text-[#566760] dark:text-[#9FB0A8]">Tópicos em alta:</span>
          {trendingTopics.map((t) => {
            const label = t.split(':')[0] || t;
            return (
              <button
                key={t}
                onClick={() => handleGenerate(label)}
                className="text-xs px-2.5 py-1 rounded-full bg-[#ECEAE4] hover:bg-[#E0DDD5] dark:bg-[#1F312B] dark:hover:bg-[#273E36] text-[#1B3029] dark:text-[#F4F5F0] transition-colors border border-[#DFD9CC] dark:border-white/[0.08] cursor-pointer"
              >
                {label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Main Content Display */}
      {content ? (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
          {/* Coluna Esquerda: Artigo & Vídeo & Exercícios */}
          <div className="lg:col-span-8 space-y-8">
            {/* Header do Artigo */}
            <div className="p-6 sm:p-8 rounded-2xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC] dark:border-white/[0.08] shadow-xs">
              <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
                <div className="flex flex-wrap items-center gap-2.5">
                  <span className="px-2.5 py-0.5 rounded-md bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B] text-xs font-mono font-bold uppercase tracking-wider">
                    Nível {content.cefrLevel || 'B1'}
                  </span>
                  {content.poweredByAi && (
                    <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-md bg-[#E5A93C]/15 text-[#B87F1E] dark:text-[#E5A93C] border border-[#E5A93C]/35 text-[11px] font-mono font-bold">
                      <Sparkles className="h-3 w-3" />
                      <span>Gemini AI • Sob Demanda</span>
                    </span>
                  )}
                  <span className="flex items-center gap-1 text-xs text-[#566760] dark:text-[#9FB0A8]">
                    <Clock className="h-3.5 w-3.5" />
                    {content.readTimeMinutes || 4} min de leitura
                  </span>
                  <span className="text-xs text-[#566760] dark:text-[#9FB0A8]">• {content.topic}</span>
                </div>

                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => speak(content.paragraphs.join(' '))}
                    className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-xs font-bold transition-colors cursor-pointer"
                  >
                    <Volume2 className="h-3.5 w-3.5" />
                    <span>Ouvir Artigo</span>
                  </button>
                  <AudioSpeedControl variant="compact" />
                </div>
              </div>

              <h2 className="text-2xl sm:text-3xl font-extrabold text-[#1B3029] dark:text-[#F4F5F0] leading-tight mb-4">
                {content.title}
              </h2>

              <p className="text-base text-[#566760] dark:text-[#9FB0A8] italic border-l-4 border-[#245A46] dark:border-[#2D7359] pl-4 py-1 mb-8">
                {content.summary}
              </p>

              {/* Player do YouTube (se houver) */}
              {content.youtubeVideoId && (
                <div className="mb-8 rounded-xl overflow-hidden shadow-md aspect-video bg-black">
                  <iframe
                    className="w-full h-full"
                    src={`https://www.youtube-nocookie.com/embed/${content.youtubeVideoId}`}
                    title={content.title}
                    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                    allowFullScreen
                  />
                </div>
              )}

              {/* Dica de Uso & Texto com Expressões Interativas */}
              <div className="border-t border-[#DFD9CC] dark:border-white/[0.08] pt-6">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2 mb-4">
                  <span className="text-xs font-semibold uppercase tracking-wider text-[#566760] dark:text-[#9FB0A8] flex items-center gap-1.5">
                    <Highlighter className="h-3.5 w-3.5 text-[#245A46] dark:text-[#388A6B]" />
                    Leitor Ativo: Clique nas palavras destacadas ou selecione qualquer trecho com o mouse para traduzir
                  </span>
                </div>
                {renderInteractiveParagraphs(content.paragraphs, content.highlightedVocabulary)}
              </div>
            </div>

            {/* Seção de Exercícios de Fixação */}
            {content.exercises && content.exercises.length > 0 && (
              <div className="p-6 sm:p-8 rounded-2xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC] dark:border-white/[0.08] shadow-xs">
                <div className="flex items-center gap-2 mb-6">
                  <BookMarked className="h-5 w-5 text-[#245A46] dark:text-[#388A6B]" />
                  <h3 className="text-xl font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                    Exercícios de Compreensão & Fixação
                  </h3>
                </div>

                <div className="space-y-6">
                  {content.exercises.map((ex, exIdx) => {
                    const selectedAns = userAnswers[ex.id];
                    const hasAnswered = selectedAns !== undefined;
                    const isCorrect = selectedAns === ex.correctOptionIndex;

                    return (
                      <div
                        key={ex.id || exIdx}
                        className="p-5 rounded-xl border border-[#DFD9CC] dark:border-white/[0.08] bg-[#F6F3EC]/50 dark:bg-[#070E0B]/50"
                      >
                        <p className="font-medium text-[#1B3029] dark:text-[#F4F5F0] mb-4 text-base">
                          {exIdx + 1}. {ex.question}
                        </p>

                        <div className="space-y-2">
                          {ex.options.map((option, optIdx) => {
                            let btnStyle = 'border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 text-[#1B3029] dark:text-[#F4F5F0] hover:bg-[#ECEAE4] dark:hover:bg-[#1F312B]';

                            if (hasAnswered) {
                              if (optIdx === ex.correctOptionIndex) {
                                btnStyle = 'border-[#10B981] bg-[#ECFDF5] dark:bg-[#064E3B]/30 text-[#065F46] dark:text-[#34D399] font-semibold';
                              } else if (selectedAns === optIdx) {
                                btnStyle = 'border-[#EF4444] bg-[#FEF2F2] dark:bg-[#7F1D1D]/30 text-[#991B1B] dark:text-[#F87171]';
                              }
                            }

                            return (
                              <button
                                key={optIdx}
                                type="button"
                                onClick={() => handleSelectOption(ex.id, optIdx)}
                                className={`w-full text-left p-3.5 rounded-lg border text-sm transition-all flex items-center justify-between cursor-pointer ${btnStyle}`}
                              >
                                <span>{option}</span>
                                {hasAnswered && optIdx === ex.correctOptionIndex && (
                                  <CheckCircle2 className="h-4 w-4 text-[#10B981] shrink-0" />
                                )}
                                {hasAnswered && selectedAns === optIdx && !isCorrect && (
                                  <XCircle className="h-4 w-4 text-[#EF4444] shrink-0" />
                                )}
                              </button>
                            );
                          })}
                        </div>

                        {showExplanations[ex.id] && (
                          <div className={`mt-4 p-3.5 rounded-lg text-sm flex items-start gap-2.5 ${isCorrect
                            ? 'bg-[#ECFDF5] dark:bg-[#064E3B]/20 text-[#065F46] dark:text-[#34D399]'
                            : 'bg-[#FEF2F2] dark:bg-[#7F1D1D]/20 text-[#991B1B] dark:text-[#F87171]'
                            }`}>
                            <Lightbulb className="h-4 w-4 shrink-0 mt-0.5" />
                            <div>
                              <span className="font-semibold">{isCorrect ? 'Correto! ' : 'Atenção: '}</span>
                              {ex.explanation}
                            </div>
                          </div>
                        )}
                      </div>
                    );
                  })}
                </div>
              </div>
            )}
          </div>

          {/* Coluna Direita: Painel de Vocabulário & Repetição Espaçada (FSRS) */}
          <div className="lg:col-span-4 space-y-6 lg:sticky lg:top-24">
            {/* Popover / Card do Termo Selecionado */}
            {selectedWord ? (
              <div className="p-6 rounded-2xl bg-white dark:bg-[#0E1A15]/90 border-2 border-[#245A46] dark:border-[#2D7359] shadow-lg animate-in fade-in duration-200">
                <div className="flex items-center justify-between mb-3">
                  <span className="text-xs font-bold uppercase tracking-wider text-[#245A46] dark:text-[#388A6B]">
                    Expressão Selecionada
                  </span>
                  <button
                    onClick={() => setSelectedWord(null)}
                    className="text-xs text-[#566760] dark:text-[#9FB0A8] hover:underline cursor-pointer"
                  >
                    Fechar
                  </button>
                </div>

                <div className="flex items-center justify-between gap-2 mb-1">
                  <div className="flex items-center gap-2">
                    <h4 className="text-xl font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                      {selectedWord.expression}
                    </h4>
                    <button
                      type="button"
                      title="Ouvir pronúncia"
                      onClick={() => speak(selectedWord.expression)}
                      className="p-1.5 rounded-full bg-[#E8F0EC] dark:bg-[#1D352B] text-[#245A46] dark:text-[#388A6B] hover:bg-[#D5E5DD] dark:hover:bg-[#254538] transition-colors cursor-pointer"
                    >
                      <Volume2 className="h-4 w-4" />
                    </button>
                  </div>
                  <AudioSpeedControl variant="compact" />
                </div>
                <p className="text-base font-semibold text-[#245A46] dark:text-[#388A6B] mb-3">
                  {selectedWord.translationPt}
                </p>

                <div className="p-3 rounded-lg bg-[#F6F3EC] dark:bg-[#070E0B] border border-[#DFD9CC] dark:border-white/[0.08] mb-4 text-xs italic text-[#566760] dark:text-[#9FB0A8]">
                  "{selectedWord.contextSentence}"
                </div>

                {(selectedWord.explanation || selectedWord.notes) && (
                  <p className="text-xs text-[#566760] dark:text-[#9FB0A8] mb-4">
                    💡 <span className="font-medium">{selectedWord.explanation || selectedWord.notes}</span>
                  </p>
                )}

                <button
                  type="button"
                  onClick={() => handleSaveToSrs(selectedWord)}
                  disabled={savingCard || savedCardSuccess}
                  className={`w-full py-2.5 px-4 rounded-xl text-sm font-semibold flex items-center justify-center gap-2 transition-all cursor-pointer ${savedCardSuccess
                    ? 'bg-[#10B981] text-white'
                    : 'bg-[#245A46] hover:bg-[#1B4334] dark:bg-[#2D7359] dark:hover:bg-[#235844] text-white shadow-xs'
                    }`}
                >
                  {savedCardSuccess ? (
                    <>
                      <Check className="h-4 w-4" />
                      <span>Salvo no Deck FSRS!</span>
                    </>
                  ) : savingCard ? (
                    <>
                      <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                      <span>Salvando...</span>
                    </>
                  ) : (
                    <>
                      <Plus className="h-4 w-4" />
                      <span>Salvar no FSRS (Repetição Espaçada)</span>
                    </>
                  )}
                </button>

                {saveCardError && (
                  <p className="mt-2 text-xs text-amber-600 dark:text-amber-400 text-center animate-fadeIn">
                    {saveCardError}
                  </p>
                )}
              </div>
            ) : (
              <div className="p-6 rounded-2xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC] dark:border-white/[0.08] shadow-xs text-center">
                <Sparkles className="h-8 w-8 text-[#245A46] dark:text-[#388A6B] mx-auto mb-2" />
                <h4 className="text-base font-bold text-[#1B3029] dark:text-[#F4F5F0] mb-1">
                  Estudo de Vocabulário Ativo
                </h4>
                <p className="text-xs text-[#566760] dark:text-[#9FB0A8]">
                  Dê um duplo clique ou selecione com o mouse qualquer palavra ou trecho no texto para ver a tradução e adicioná-la com 1 clique ao seu deck de repetição espaçada.
                </p>
              </div>
            )}

            {/* Lista Completa de Chunks deste Conteúdo (Estilo do Screenshot) */}
            {content.highlightedVocabulary && content.highlightedVocabulary.length > 0 && (
              <div className="p-6 rounded-2xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC] dark:border-white/[0.08] shadow-xs">
                <h4 className="text-sm font-bold text-[#1B3029] dark:text-[#F4F5F0] mb-4 flex items-center gap-2">
                  <span>Vocabulário Extraído ({content.highlightedVocabulary.length})</span>
                </h4>

                <div className="space-y-2.5">
                  {content.highlightedVocabulary.map((chunk, idx) => {
                    const isSelected = selectedWord?.expression.toLowerCase() === chunk.expression.toLowerCase();

                    return (
                      <div
                        key={idx}
                        onClick={() => {
                          setSelectedWord(chunk);
                          setSavedCardSuccess(false);
                        }}
                        className={`p-3.5 rounded-xl border text-left transition-all cursor-pointer ${isSelected
                          ? 'border-[#245A46] dark:border-[#2D7359] bg-[#ECEAE4] dark:bg-[#1F312B]'
                          : 'border-[#DFD9CC] dark:border-white/[0.08] hover:bg-[#F6F3EC] dark:hover:bg-[#1F312B]/40'
                          }`}
                      >
                        <div className="flex items-center justify-between mb-0.5">
                          <div className="flex items-center gap-2">
                            <span className="font-bold text-sm text-[#1B3029] dark:text-[#F4F5F0]">
                              {chunk.expression}
                            </span>
                            <button
                              type="button"
                              title="Ouvir pronúncia"
                              onClick={(e) => {
                                e.stopPropagation();
                                speak(chunk.expression);
                              }}
                              className="p-1 rounded-full text-[#566760] dark:text-[#9FB0A8] hover:text-[#245A46] dark:hover:text-[#388A6B] hover:bg-[#ECEAE4] dark:hover:bg-[#1D352B] transition-colors cursor-pointer"
                            >
                              <Volume2 className="h-3.5 w-3.5" />
                            </button>
                          </div>
                          <ChevronRight className="h-4 w-4 text-[#8F9E97] dark:text-[#64746D]" />
                        </div>
                        <span className="text-xs text-[#245A46] dark:text-[#388A6B] font-medium block">
                          {chunk.translationPt}
                        </span>
                      </div>
                    );
                  })}
                </div>
              </div>
            )}
          </div>
        </div>
      ) : (
        /* Empty State */
        <div className="text-center py-16 px-6 rounded-3xl noir-glass border border-dashed border-[#DFD9CC] dark:border-white/[0.12]">
          <div className="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-[#E4EFE9] dark:bg-[#142D23] border border-[#2D7A5E]/30">
            <Compass className="h-7 w-7 text-[#1C4F3C] dark:text-[#E5A93C]" />
          </div>
          <h3 className="text-xl font-serif font-bold text-[#14251E] dark:text-[#F4F5F0] mb-2">
            Nenhum tema carregado ainda
          </h3>
          <p className="text-sm text-[#4D5F57] dark:text-[#9FB0A8] max-w-md mx-auto mb-6 leading-relaxed">
            Escolha um dos tópicos em alta acima (como &ldquo;GTA 6&rdquo; ou &ldquo;Formula 1&rdquo;) ou digite um tema que você adora para começar sua imersão.
          </p>
          <button
            type="button"
            onClick={() => handleGenerate('GTA 6')}
            className="px-5 py-2.5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-sm font-bold shadow-[0_10px_28px_-10px_rgba(229,169,60,0.45)] transition-colors cursor-pointer"
          >
            Experimentar com &ldquo;GTA 6&rdquo;
          </button>
        </div>
      )}
    </div>
  );
};
