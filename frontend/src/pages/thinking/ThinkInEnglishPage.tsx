import React, { useState, useEffect, useRef } from 'react';
import { api } from '../../api/client';
import {
  Brain,
  Zap,
  Timer,
  CheckCircle2,
  RotateCcw,
  ArrowRight,
  Check,
  RefreshCw,
  Compass,
  Footprints,
  Train,
  Coffee
} from 'lucide-react';

interface ChallengeItem {
  itemIndex: number;
  visualCue: string;
  conceptClue: string;
  options: string[];
  correctOptionIndex: number;
  targetChunk: string;
  timeLimitSeconds: number;
}

interface DirectChallenge {
  id: string;
  title: string;
  targetCefr: string;
  thematicCategory: string;
  items: ChallengeItem[];
}

const CANONICAL_CHALLENGES: DirectChallenge[] = [
  {
    id: '44444444-4444-4444-4444-444444444444',
    title: 'Urban Navigation & Transit Reflexes',
    targetCefr: 'A2',
    thematicCategory: 'Everyday Commute',
    items: [
      {
        itemIndex: 0,
        visualCue: 'train_tracks',
        conceptClue: 'The designated metal track area at a station where passengers wait to board the train.',
        options: ['Platform', 'Runway', 'Crosswalk', 'Highway'],
        correctOptionIndex: 0,
        targetChunk: 'Platform',
        timeLimitSeconds: 5
      },
      {
        itemIndex: 1,
        visualCue: 'pedestrian_crossing',
        conceptClue: 'Marked white lines on the asphalt where cars must stop for people on foot to cross.',
        options: ['Roundabout', 'Pedestrian Crossing', 'Overpass', 'Dead End'],
        correctOptionIndex: 1,
        targetChunk: 'Pedestrian Crossing',
        timeLimitSeconds: 5
      },
      {
        itemIndex: 2,
        visualCue: 'departure_board',
        conceptClue: 'An electronic display screen showing scheduled arrival times and flight/train status.',
        options: ['Departure Board', 'Speed Limit Sign', 'Billboard', 'Price Tag'],
        correctOptionIndex: 0,
        targetChunk: 'Departure Board',
        timeLimitSeconds: 5
      },
      {
        itemIndex: 3,
        visualCue: 'takeaway_cup',
        conceptClue: 'A beverage prepared in a disposable cup designed to be consumed while walking or traveling.',
        options: ['Dine-in meal', 'Coffee to go', 'Leftover container', 'Buffet tray'],
        correctOptionIndex: 1,
        targetChunk: 'Coffee to go',
        timeLimitSeconds: 5
      }
    ]
  },
  {
    id: '66666666-6666-6666-6666-666666666666',
    title: 'Tech Operations & Engineering Standup',
    targetCefr: 'B2',
    thematicCategory: 'Software Engineering',
    items: [
      {
        itemIndex: 0,
        visualCue: 'pull_request',
        conceptClue: 'A mechanism in version control where a developer proposes code changes for peer review prior to merging.',
        options: ['Pull Request', 'Bug Report', 'Wireframe', 'Database Migration'],
        correctOptionIndex: 0,
        targetChunk: 'Pull Request',
        timeLimitSeconds: 5
      },
      {
        itemIndex: 1,
        visualCue: 'blocker',
        conceptClue: 'An unresolved obstacle or external dependency that halts development progress on a user story.',
        options: ['Sprint Velocity', 'Roadmap Milestone', 'Blocker', 'Unit Test'],
        correctOptionIndex: 2,
        targetChunk: 'Blocker',
        timeLimitSeconds: 5
      },
      {
        itemIndex: 2,
        visualCue: 'incident',
        conceptClue: 'An unplanned event causing degradation or complete outage of production services requiring on-call mitigation.',
        options: ['Tech Debt', 'Production Incident', 'Refactoring', 'Standup Meeting'],
        correctOptionIndex: 1,
        targetChunk: 'Production Incident',
        timeLimitSeconds: 5
      },
      {
        itemIndex: 3,
        visualCue: 'backlog',
        conceptClue: 'A prioritized queue of features, bugs and technical tasks awaiting estimation and delivery.',
        options: ['Product Backlog', 'Sprint Retrospective', 'Deployment Pipeline', 'Docker Image'],
        correctOptionIndex: 0,
        targetChunk: 'Product Backlog',
        timeLimitSeconds: 5
      }
    ]
  }
];

interface EvaluationResult {
  totalItems: number;
  correctAnswers: number;
  averageReactionTimeMs: number;
  automatizationScore: number;
  automatizationLevel: string;
  pedagogicalDiagnosis: string;
}

export const ThinkInEnglishPage: React.FC = () => {
  const [challenges, setChallenges] = useState<DirectChallenge[]>([]);
  const [selectedChallenge, setSelectedChallenge] = useState<DirectChallenge | null>(null);
  const [cefrFilter, setCefrFilter] = useState<'ALL' | 'A1' | 'A2' | 'B1' | 'B2'>('ALL');
  const [loading, setLoading] = useState<boolean>(true);

  // Estados do Jogo / Desafio Rápido
  const [currentIndex, setCurrentIndex] = useState<number>(0);
  const [isStarted, setIsStarted] = useState<boolean>(false);
  const [timeLeft, setTimeLeft] = useState<number>(5.0);
  const [responses, setResponses] = useState<Array<{ itemIndex: number; selectedOptionIndex: number; reactionTimeMs: number }>>([]);
  const [itemStartTime, setItemStartTime] = useState<number>(0);
  const [feedbackCurrentItem, setFeedbackCurrentItem] = useState<{ isCorrect: boolean; selected: number } | null>(null);

  // Resultado Final
  const [result, setResult] = useState<EvaluationResult | null>(null);
  const [submitting, setSubmitting] = useState<boolean>(false);

  const timerRef = useRef<any>(null);

  const fetchChallenges = async () => {
    try {
      setLoading(true);
      const res = await api.get<DirectChallenge[]>('/direct-association/challenges');
      if (res && res.length > 0) {
        setChallenges(res);
        setSelectedChallenge(res[0]);
      } else {
        setChallenges(CANONICAL_CHALLENGES);
        setSelectedChallenge(CANONICAL_CHALLENGES[0]);
      }
    } catch (err) {
      console.warn('Usando desafios canônicos de Think in English:', err);
      setChallenges(CANONICAL_CHALLENGES);
      setSelectedChallenge(CANONICAL_CHALLENGES[0]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchChallenges();
  }, []);

  // Timer de 5 segundos regressivos por questão
  useEffect(() => {
    if (!isStarted || result || feedbackCurrentItem) return;

    const interval = 50; // Atualiza a cada 50ms para barra suave
    timerRef.current = setInterval(() => {
      setTimeLeft(prev => {
        if (prev <= 0.05) {
          clearInterval(timerRef.current);
          handleTimeout();
          return 0;
        }
        return prev - 0.05;
      });
    }, interval);

    return () => {
      if (timerRef.current) clearInterval(timerRef.current);
    };
  }, [isStarted, currentIndex, feedbackCurrentItem, result]);

  // Teclado rápido (1, 2, 3, 4) para resposta instantânea
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (!isStarted || result || feedbackCurrentItem) return;
      if (['1', '2', '3', '4'].includes(e.key)) {
        const optionIdx = parseInt(e.key, 10) - 1;
        handleAnswer(optionIdx);
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [isStarted, currentIndex, feedbackCurrentItem, result]);

  const startChallenge = () => {
    setIsStarted(true);
    setCurrentIndex(0);
    setResponses([]);
    setResult(null);
    setFeedbackCurrentItem(null);
    setTimeLeft(selectedChallenge?.items[0]?.timeLimitSeconds || 5.0);
    setItemStartTime(Date.now());
  };

  const handleTimeout = () => {
    handleAnswer(-1); // Resposta em branco por estouro de tempo
  };

  const handleAnswer = (optionIdx: number) => {
    if (!selectedChallenge) return;
    const currentItem = selectedChallenge.items[currentIndex];
    const reactionTime = Date.now() - itemStartTime;
    const isCorrect = optionIdx === currentItem.correctOptionIndex;

    const updatedResponses = [
      ...responses,
      { itemIndex: currentItem.itemIndex, selectedOptionIndex: optionIdx, reactionTimeMs: reactionTime }
    ];
    setResponses(updatedResponses);

    setFeedbackCurrentItem({ isCorrect, selected: optionIdx });

    setTimeout(() => {
      setFeedbackCurrentItem(null);
      if (currentIndex + 1 < selectedChallenge.items.length) {
        setCurrentIndex(prev => prev + 1);
        setTimeLeft(selectedChallenge.items[currentIndex + 1].timeLimitSeconds || 5.0);
        setItemStartTime(Date.now());
      } else {
        finishChallenge(updatedResponses);
      }
    }, 900);
  };

  const finishChallenge = async (finalResponses: any[]) => {
    if (!selectedChallenge) return;
    try {
      setSubmitting(true);
      const evalRes = await api.post<EvaluationResult>('/direct-association/evaluate', {
        challengeId: selectedChallenge.id,
        responses: finalResponses
      });
      setResult(evalRes);
    } catch {
      // Fallback local determinístico para cálculo de reflexo cognitivo e automatização
      let correct = 0;
      let totalReaction = 0;

      finalResponses.forEach(r => {
        const item = selectedChallenge.items.find(it => it.itemIndex === r.itemIndex);
        if (item && item.correctOptionIndex === r.selectedOptionIndex) {
          correct += 1;
        }
        totalReaction += r.reactionTimeMs;
      });

      const avgReactionTime = Math.round(totalReaction / Math.max(1, finalResponses.length));
      const accuracyPct = Math.round((correct / selectedChallenge.items.length) * 100);
      const timeBonus = Math.max(0, 100 - Math.round(avgReactionTime / 40));
      const automatizationScore = Math.min(100, Math.round(accuracyPct * 0.7 + timeBonus * 0.3));

      let level = 'INTERMEDIATE';
      let diagnosis = 'Boa capacidade de evocação com latência moderada.';
      if (automatizationScore >= 80) {
        level = 'AUTOMATIZED';
        diagnosis = 'Excelente reflexo cognitivo direto L2. Supressão bem-sucedida de tradução mental.';
      } else if (automatizationScore < 50) {
        level = 'EMERGING';
        diagnosis = 'Evidência de sub-vocalização ou hesitação de tradução L1 -> L2.';
      }

      setResult({
        totalItems: selectedChallenge.items.length,
        correctAnswers: correct,
        averageReactionTimeMs: avgReactionTime,
        automatizationScore,
        automatizationLevel: level,
        pedagogicalDiagnosis: diagnosis
      });
    } finally {
      setSubmitting(false);
    }
  };

  const renderVisualIcon = (cue: string) => {
    switch (cue) {
      case 'train_tracks': return <Train className="h-10 w-10 text-[#245A46] dark:text-[#388A6B]" />;
      case 'pedestrian_crossing': return <Footprints className="h-10 w-10 text-[#245A46] dark:text-[#388A6B]" />;
      case 'takeaway_cup': return <Coffee className="h-10 w-10 text-[#245A46] dark:text-[#388A6B]" />;
      default: return <Compass className="h-10 w-10 text-[#245A46] dark:text-[#388A6B]" />;
    }
  };

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] gap-3">
        <RefreshCw className="h-8 w-8 animate-spin text-[#245A46] dark:text-[#388A6B]" />
        <p className="text-sm font-medium text-[#566760] dark:text-[#9FB0A8]">
          Carregando estímulos conceituais e desafios de reflexo direto...
        </p>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-3xl px-4 sm:px-6 py-8 space-y-8 animate-fadeIn">
      {/* Header da Tela */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-[#DFD9CC] dark:border-white/[0.08] pb-6">
        <div>
          <div className="flex items-center gap-3">
            <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
              <Brain className="h-6 w-6" />
            </span>
            <div>
              <div className="flex items-center gap-2">
                <h1 className="text-2xl font-bold tracking-tight text-[#1B3029] dark:text-[#F4F5F0] font-serif">
                  Think in English
                </h1>
                <span className="px-2 py-0.5 rounded-md bg-[#245A46] text-white text-xs font-mono font-bold">
                  Direct Association
                </span>
              </div>
              <p className="text-sm text-[#566760] dark:text-[#9FB0A8]">
                Elimine a tradução mental: conecte o conceito visual diretamente ao vocabulário nativo
              </p>
            </div>
          </div>
        </div>

        <div className="flex items-center gap-2 text-xs font-mono font-bold text-[#245A46] dark:text-[#388A6B] bg-[#ECEAE4] dark:bg-[#1F312B] px-3 py-1.5 rounded-lg">
          <Zap className="h-4 w-4" />
          <span>Zero Tradução Mental</span>
        </div>
      </div>

      {!isStarted && !result && selectedChallenge && (
        <div className="space-y-6">
          {challenges.length > 1 && (
            <div className="space-y-3">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#566760] dark:text-[#9FB0A8]">
                  Escolha seu Drill ({challenges.filter(c => cefrFilter === 'ALL' || c.targetCefr === cefrFilter).length} disponíveis)
                </span>
                <div className="flex items-center gap-1">
                  {(['ALL', 'A1', 'A2', 'B1', 'B2'] as const).map(lvl => (
                    <button
                      key={lvl}
                      type="button"
                      onClick={() => {
                        setCefrFilter(lvl);
                        const matching = challenges.filter(c => lvl === 'ALL' || c.targetCefr === lvl);
                        if (matching.length > 0 && !matching.some(c => c.id === selectedChallenge.id)) {
                          setSelectedChallenge(matching[0]);
                        }
                      }}
                      className={`px-2.5 py-1 rounded-lg text-[11px] font-mono font-bold transition-colors cursor-pointer ${
                        cefrFilter === lvl
                          ? 'bg-[#E5A93C] text-[#070E0B]'
                          : 'bg-[#ECEAE4] dark:bg-[#1F312B] text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-white'
                      }`}
                    >
                      {lvl === 'ALL' ? 'Todos' : lvl}
                    </button>
                  ))}
                </div>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                {challenges
                  .filter(c => cefrFilter === 'ALL' || c.targetCefr === cefrFilter)
                  .map(c => (
                    <button
                      key={c.id}
                      type="button"
                      onClick={() => setSelectedChallenge(c)}
                      className={`p-3 rounded-xl text-left text-xs font-semibold transition-all cursor-pointer flex items-center justify-between gap-2 ${
                        selectedChallenge.id === c.id
                          ? 'bg-[#245A46] text-white shadow-xs ring-1 ring-[#E5A93C]/50'
                          : 'bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC] dark:border-white/[0.08] text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-white'
                      }`}
                    >
                      <span className="truncate">{c.title}</span>
                      <span className={`px-1.5 py-0.5 rounded font-mono text-[10px] shrink-0 ${
                        selectedChallenge.id === c.id
                          ? 'bg-[#E5A93C] text-[#070E0B] font-bold'
                          : 'bg-[#ECEAE4] dark:bg-[#1F312B]'
                      }`}>
                        {c.targetCefr}
                      </span>
                    </button>
                  ))}
              </div>
            </div>
          )}

          <div className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-8 shadow-xs text-center space-y-6">
            <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-2xl bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
              <Zap className="h-8 w-8" />
            </div>

            <div className="space-y-2">
              <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#245A46] dark:text-[#388A6B]">
                {selectedChallenge.thematicCategory} • CEFR {selectedChallenge.targetCefr}
              </span>
              <h2 className="text-2xl font-bold text-[#1B3029] dark:text-[#F4F5F0] font-serif">
                {selectedChallenge.title}
              </h2>
              <p className="text-sm text-[#566760] dark:text-[#9FB0A8] max-w-md mx-auto leading-relaxed">
                Você terá 5 segundos por item para escolher o termo que melhor descreve o conceito. Use o teclado (teclas 1 a 4) para resposta ultrarrápida.
              </p>
            </div>

            <div className="pt-4">
              <button
                onClick={startChallenge}
                className="inline-flex items-center gap-2 px-8 py-3.5 rounded-xl bg-[#245A46] hover:bg-[#1B3029] text-white text-base font-bold transition-all shadow-md hover:scale-105 active:scale-95"
              >
                <span>Começar Desafio Agora</span>
                <ArrowRight className="h-5 w-5" />
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Estado de Cálculo Psicométrico */}
      {submitting && (
        <div className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-12 text-center space-y-4">
          <RefreshCw className="h-8 w-8 animate-spin text-[#245A46] dark:text-[#388A6B] mx-auto" />
          <h3 className="text-lg font-bold font-serif text-[#1B3029] dark:text-[#F4F5F0]">
            Calculando Nível de Automatização Mental...
          </h3>
          <p className="text-xs text-[#566760] dark:text-[#9FB0A8]">
            Processando latências sinápticas e medindo a inibição de tradução para a L1.
          </p>
        </div>
      )}

      {/* Durante a Rodada do Desafio */}
      {isStarted && !result && selectedChallenge && (
        <div className="space-y-6">
          {/* Barra de Tempo Regressivo Suave */}
          <div className="space-y-1.5">
            <div className="flex items-center justify-between text-xs font-mono font-bold text-[#566760] dark:text-[#9FB0A8]">
              <span>Item {currentIndex + 1} de {selectedChallenge.items.length}</span>
              <span className={`flex items-center gap-1 ${timeLeft <= 1.5 ? 'text-red-500 animate-pulse' : 'text-[#245A46] dark:text-[#388A6B]'}`}>
                <Timer className="h-3.5 w-3.5" />
                <span>{timeLeft.toFixed(1)}s</span>
              </span>
            </div>

            <div className="h-2 w-full rounded-full bg-[#E6E4DD] dark:bg-[#273E36] overflow-hidden">
              <div
                className={`h-full transition-all duration-75 ${
                  timeLeft <= 1.5
                    ? 'bg-red-500'
                    : 'bg-[#245A46] dark:bg-[#388A6B]'
                }`}
                style={{ width: `${(timeLeft / (selectedChallenge.items[currentIndex]?.timeLimitSeconds || 5)) * 100}%` }}
              />
            </div>
          </div>

          {/* Card do Conceito Visual */}
          <div className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-8 shadow-xs flex flex-col items-center text-center space-y-4">
            <div className="p-4 rounded-2xl bg-[#F6F3EC] dark:bg-[#121D19] border border-[#DFD9CC] dark:border-white/[0.08]">
              {renderVisualIcon(selectedChallenge.items[currentIndex].visualCue)}
            </div>

            <p className="text-lg font-medium text-[#1B3029] dark:text-[#F4F5F0] font-serif max-w-md leading-relaxed">
              "{selectedChallenge.items[currentIndex].conceptClue}"
            </p>
          </div>

          {/* 4 Alternativas Conceituais */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {selectedChallenge.items[currentIndex].options.map((opt, idx) => {
              const isSelected = feedbackCurrentItem?.selected === idx;
              const isCorrectTarget = selectedChallenge.items[currentIndex].correctOptionIndex === idx;

              let styleClass = 'border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 text-[#1B3029] dark:text-[#F4F5F0] hover:bg-[#ECEAE4]';
              if (feedbackCurrentItem) {
                if (isCorrectTarget) {
                  styleClass = 'border-emerald-500 bg-emerald-50 dark:bg-emerald-950/40 text-emerald-900 dark:text-emerald-200 font-bold';
                } else if (isSelected && !feedbackCurrentItem.isCorrect) {
                  styleClass = 'border-red-500 bg-red-50 dark:bg-red-950/40 text-red-900 dark:text-red-200 font-bold';
                }
              }

              return (
                <button
                  key={idx}
                  onClick={() => !feedbackCurrentItem && handleAnswer(idx)}
                  disabled={feedbackCurrentItem !== null}
                  className={`p-4 rounded-xl text-sm font-mono font-medium transition-all border flex items-center justify-between text-left shadow-xs ${styleClass}`}
                >
                  <div className="flex items-center gap-3">
                    <span className="flex h-6 w-6 items-center justify-center rounded-md bg-[#ECEAE4] dark:bg-[#1F312B] text-xs font-bold text-[#566760] dark:text-[#9FB0A8]">
                      {idx + 1}
                    </span>
                    <span>{opt}</span>
                  </div>

                  {feedbackCurrentItem && isCorrectTarget && (
                    <Check className="h-4 w-4 text-emerald-600 dark:text-emerald-400" />
                  )}
                </button>
              );
            })}
          </div>

          <div className="text-center text-xs text-[#566760] dark:text-[#9FB0A8]">
            Dica de Teclado: pressione <strong>1</strong>, <strong>2</strong>, <strong>3</strong> ou <strong>4</strong> para resposta instantânea.
          </div>
        </div>
      )}

      {/* Relatório Final de Automatização Mental */}
      {result && (
        <div className="rounded-2xl border border-[#A7F3D0] dark:border-[#134E48] bg-[#ECFDF5]/50 dark:bg-[#062824]/40 p-6 sm:p-8 shadow-xs space-y-6 animate-fadeIn">
          <div className="flex flex-wrap items-center justify-between gap-4 border-b border-[#A7F3D0]/60 dark:border-[#134E48]/60 pb-4">
            <div className="flex items-center gap-3">
              <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#245A46] text-white">
                <CheckCircle2 className="h-6 w-6" />
              </span>
              <div>
                <h3 className="text-base font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                  Diagnóstico de Automatização Concluído
                </h3>
                <p className="text-xs text-[#065F46] dark:text-[#34D399]">
                  Evidência de associação direta registrada no Learning Intelligence Engine
                </p>
              </div>
            </div>

            <div className="flex items-center gap-2">
              <span className="text-xs text-[#566760] dark:text-[#9FB0A8]">Nível:</span>
              <span className="px-3 py-1 rounded-lg bg-[#245A46] text-white text-xs font-mono font-bold">
                {result.automatizationLevel}
              </span>
            </div>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
            <div className="p-3.5 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC]/60 dark:border-white/[0.06]">
              <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block">Automatização</span>
              <strong className="text-2xl font-mono text-[#245A46] dark:text-[#388A6B] mt-1 block">
                {result.automatizationScore}%
              </strong>
            </div>

            <div className="p-3.5 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC]/60 dark:border-white/[0.06]">
              <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block">Acertos</span>
              <strong className="text-2xl font-mono text-[#1B3029] dark:text-[#F4F5F0] mt-1 block">
                {result.correctAnswers} / {result.totalItems}
              </strong>
            </div>

            <div className="p-3.5 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC]/60 dark:border-white/[0.06]">
              <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block">Tempo Médio de Reação</span>
              <strong className="text-2xl font-mono text-[#1B3029] dark:text-[#F4F5F0] mt-1 block">
                {(result.averageReactionTimeMs / 1000).toFixed(2)}s
              </strong>
            </div>

            <div className="p-3.5 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC]/60 dark:border-white/[0.06]">
              <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block">Latência Alvo</span>
              <strong className="text-2xl font-mono text-emerald-600 dark:text-emerald-400 mt-1 block">
                &lt; 2.0s
              </strong>
            </div>
          </div>

          <div className="p-4 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC]/60 dark:border-white/[0.06] space-y-1 text-xs">
            <strong className="text-[#1B3029] dark:text-[#F4F5F0] block mb-1">Diagnóstico SLA (Second Language Acquisition):</strong>
            <p className="text-[#566760] dark:text-[#9FB0A8] leading-relaxed">{result.pedagogicalDiagnosis}</p>
          </div>

          <div className="flex justify-end pt-2">
            <button
              onClick={startChallenge}
              className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#245A46] text-white text-xs font-bold hover:bg-[#1B3029] transition-colors shadow-xs"
            >
              <RotateCcw className="h-3.5 w-3.5" />
              <span>Jogar Novamente</span>
            </button>
          </div>
        </div>
      )}
    </div>
  );
};
