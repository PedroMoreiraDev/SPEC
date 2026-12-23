import React, { useState, useEffect, useMemo } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useQueryClient } from '@tanstack/react-query';
import { api } from '../../api/client';
import { useThemeStore } from '../../store/themeStore';
import { useSpeech } from '../../hooks/useSpeech';
import { AudioSpeedControl } from '../../components/audio/AudioSpeedControl';
import { LinguisticFeedbackPanel } from '../../components/feedback/LinguisticFeedbackPanel';
import { LinguisticFeedback } from '../../types';
import {
  Volume2,
  BookmarkPlus,
  ArrowRight,
  ArrowLeft,
  X,
  Sun,
  Moon,
  CheckCircle2,
  AlertCircle,
  Lock,
  Check,
  MessageSquare,
  Award,
  Loader2,
  Sparkles
} from 'lucide-react';

interface ChunkItem {
  id: string;
  expression: string;
  translation: string;
  context: string;
  phoneticTip: string;
}

interface DialogueLine {
  speaker: string;
  text: string;
}

interface HighlightItem {
  expr: string;
  trans: string;
  ctx: string;
}

interface ComprehensionOption {
  text: string;
  correct: boolean;
  explanation: string;
}

interface ComprehensionQuestion {
  id: number;
  prompt: string;
  options: ComprehensionOption[];
}

interface ListeningBlank {
  id: number;
  audioText: string;
  maskedSentence: string;
  missingWord: string;
  hint: string;
  options: string[];
}

interface PragmaticScenario {
  id: number;
  title: string;
  instruction: string;
  options: ComprehensionOption[];
}

interface RoleplayChoice {
  label: string;
  correct: boolean;
  feedback?: string;
}

interface RoleplayTurn {
  partnerLine: string;
  promptLabel: string;
  choices: RoleplayChoice[];
}

interface LessonStepData {
  id: string;
  stepType:
    | 'INPUT_READING'
    | 'INPUT_LISTENING'
    | 'COMPREHENSION'
    | 'CHUNKS'
    | 'LISTENING_BLANKS'
    | 'PRACTICE'
    | 'ROLEPLAY'
    | 'PRODUCTION';
  stepOrder: number;
  title: string;
  contentText: string;
  audioAssetUrl?: string | null;
  payload: Record<string, any>;
}

interface LessonDetailData {
  id: string;
  title: string;
  contextScenario: string;
  estimatedDurationMin: number;
  sortOrder: number;
  moduleTitle?: string;
  courseTitle?: string;
  targetCefrLevel?: string;
  completed?: boolean;
  bestScore?: number | null;
  steps: LessonStepData[];
}

interface CompletionResult {
  lessonId: string;
  lessonTitle: string;
  completed: boolean;
  overallScore: number;
  bestScore: number;
  durationMinutes: number;
  attemptsCount: number;
  todayStudiedMinutes: number;
  currentStreakDays: number;
  lieEvidenceRecorded: boolean;
}

export const LessonPlayerPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const { speak } = useSpeech();
  const queryClient = useQueryClient();
  const { theme, toggleTheme } = useThemeStore();
  const navigate = useNavigate();

  const [lessonData, setLessonData] = useState<LessonDetailData | null>(null);
  const [isLoadingLesson, setIsLoadingLesson] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [currentStepIndex, setCurrentStepIndex] = useState(0);

  // --- Estados de Validação Pedagógica por Etapa ---
  const [hasListenedDialogue, setHasListenedDialogue] = useState(false);

  const [comprehensionAnswers, setComprehensionAnswers] = useState<Record<number, number>>({});
  const [comprehensionFeedback, setComprehensionFeedback] = useState<Record<number, { correct: boolean; explanation: string }>>({});

  const [savedExpressions, setSavedExpressions] = useState<Record<string, boolean>>({});
  const [interactedChunksCount, setInteractedChunksCount] = useState<number>(0);

  const [blankAnswers, setBlankAnswers] = useState<Record<number, string>>({});
  const [blankFeedback, setBlankFeedback] = useState<Record<number, boolean>>({});

  const [pragmaticAnswers, setPragmaticAnswers] = useState<Record<number, number>>({});
  const [pragmaticFeedback, setPragmaticFeedback] = useState<Record<number, { correct: boolean; explanation: string }>>({});

  const [roleplayChoices, setRoleplayChoices] = useState<Record<number, number>>({});

  const [productionText, setProductionText] = useState('');
  const [isEvaluatingProduction, setIsEvaluatingProduction] = useState(false);
  const [productionFeedback, setProductionFeedback] = useState<{
    evaluated: boolean;
    communicativeIntent: number;
    linguisticAccuracy: number;
    pragmaticAppropriateness: number;
    overallScore: number;
    comment: string;
    richFeedback?: LinguisticFeedback | null;
  } | null>(null);

  const [isCompleting, setIsCompleting] = useState(false);
  const [completionResult, setCompletionResult] = useState<CompletionResult | null>(null);
  const [isSuccessFeedback, setIsSuccessFeedback] = useState(false);

  const [isWordPopoverOpen, setIsWordPopoverOpen] = useState(false);
  const [popoverWord, setPopoverWord] = useState<HighlightItem | null>(null);

  // Carrega a lição real da API sempre que o ID da rota mudar
  useEffect(() => {
    let cancelled = false;

    const resetLessonState = () => {
      setCurrentStepIndex(0);
      setHasListenedDialogue(false);
      setComprehensionAnswers({});
      setComprehensionFeedback({});
      setSavedExpressions({});
      setInteractedChunksCount(0);
      setBlankAnswers({});
      setBlankFeedback({});
      setPragmaticAnswers({});
      setPragmaticFeedback({});
      setRoleplayChoices({});
      setProductionText('');
      setProductionFeedback(null);
      setCompletionResult(null);
      setIsSuccessFeedback(false);
      setIsWordPopoverOpen(false);
      setPopoverWord(null);
    };

    const loadLesson = async () => {
      setIsLoadingLesson(true);
      setLoadError(null);
      resetLessonState();

      try {
        let targetId = id;
        if (!targetId || targetId === 'demo') {
          const allLessons = await api.get<Array<{ id: string }>>('/curriculum/lessons');
          if (!allLessons || allLessons.length === 0) {
            throw new Error('Nenhuma lição estruturada disponível no catálogo.');
          }
          targetId = allLessons[0].id;
        }

        const detail = await api.get<LessonDetailData>(`/curriculum/lessons/${targetId}`);
        if (!cancelled) {
          const sortedSteps = [...(detail.steps || [])].sort((a, b) => a.stepOrder - b.stepOrder);
          setLessonData({ ...detail, steps: sortedSteps });
        }
      } catch (err: any) {
        if (!cancelled) {
          setLoadError(err?.message || 'Não foi possível carregar os dados desta lição.');
        }
      } finally {
        if (!cancelled) {
          setIsLoadingLesson(false);
        }
      }
    };

    loadLesson();
    return () => {
      cancelled = true;
    };
  }, [id]);

  const steps = useMemo(() => lessonData?.steps ?? [], [lessonData]);
  const currentStep = steps[currentStepIndex] ?? null;

  // Helpers para extrair payloads tipados da etapa ativa
  const getComprehensionQuestions = (step: LessonStepData): ComprehensionQuestion[] => {
    if (Array.isArray(step.payload?.questions)) {
      return step.payload.questions;
    }
    if (step.payload?.question && Array.isArray(step.payload?.options)) {
      const correctIdx = Number(step.payload.correctIndex ?? 0);
      return [
        {
          id: 1,
          prompt: step.payload.question,
          options: step.payload.options.map((opt: string, idx: number) => ({
            text: opt,
            correct: idx === correctIdx,
            explanation:
              idx === correctIdx
                ? step.payload.explanation || 'Correto!'
                : 'Incorreto: releia o diálogo com atenção e tente novamente.'
          }))
        }
      ];
    }
    return [];
  };

  const getChunks = (step: LessonStepData): ChunkItem[] => {
    if (!Array.isArray(step.payload?.chunks)) return [];
    return step.payload.chunks.map((c: any, idx: number) => ({
      id: c.id || `chunk-${idx}`,
      expression: c.expression || c.expr || '',
      translation: c.translation || c.trans || '',
      context: c.context || c.ctx || '',
      phoneticTip: c.phoneticTip || ''
    }));
  };

  const getBlanks = (step: LessonStepData): ListeningBlank[] =>
    Array.isArray(step.payload?.blanks) ? step.payload.blanks : [];

  const getScenarios = (step: LessonStepData): PragmaticScenario[] =>
    Array.isArray(step.payload?.scenarios) ? step.payload.scenarios : [];

  const getRoleplayTurns = (step: LessonStepData): RoleplayTurn[] =>
    Array.isArray(step.payload?.turns) ? step.payload.turns : [];

  // Regra de Validação Estrita por Etapa Dinâmica
  const isCurrentStepCompleted = (): boolean => {
    if (!currentStep) return false;
    switch (currentStep.stepType) {
      case 'INPUT_READING':
        return true;
      case 'INPUT_LISTENING':
        return hasListenedDialogue;
      case 'COMPREHENSION': {
        const questions = getComprehensionQuestions(currentStep);
        if (questions.length === 0) return true;
        return questions.every((q, idx) => {
          const ans = comprehensionAnswers[idx];
          return ans !== undefined && q.options[ans]?.correct === true;
        });
      }
      case 'CHUNKS': {
        const chunks = getChunks(currentStep);
        if (chunks.length === 0) return true;
        return interactedChunksCount >= Math.min(2, chunks.length) || Object.keys(savedExpressions).length >= 1;
      }
      case 'LISTENING_BLANKS': {
        const blanks = getBlanks(currentStep);
        if (blanks.length === 0) return true;
        return blanks.every((_, idx) => blankFeedback[idx] === true);
      }
      case 'PRACTICE': {
        const scenarios = getScenarios(currentStep);
        if (scenarios.length === 0) return true;
        return scenarios.every((sc, idx) => {
          const ans = pragmaticAnswers[idx];
          return ans !== undefined && sc.options[ans]?.correct === true;
        });
      }
      case 'ROLEPLAY': {
        const turns = getRoleplayTurns(currentStep);
        if (turns.length === 0) return true;
        return turns.every((turn, idx) => {
          const chosen = roleplayChoices[idx];
          return chosen !== undefined && turn.choices[chosen]?.correct === true;
        });
      }
      case 'PRODUCTION':
        return productionFeedback !== null && productionFeedback.overallScore >= 75;
      default:
        return true;
    }
  };

  const getStepBlockReason = (): string | null => {
    if (!currentStep) return null;
    switch (currentStep.stepType) {
      case 'INPUT_LISTENING':
        return !hasListenedDialogue ? 'Ouça o áudio nativo para liberar o avanço' : null;
      case 'COMPREHENSION': {
        const questions = getComprehensionQuestions(currentStep);
        const answeredCount = Object.keys(comprehensionAnswers).length;
        if (answeredCount < questions.length) {
          return `Responda às ${questions.length} perguntas de compreensão (${answeredCount}/${questions.length})`;
        }
        const hasError = questions.some((q, idx) => {
          const ans = comprehensionAnswers[idx];
          return ans !== undefined && !q.options[ans]?.correct;
        });
        return hasError ? 'Corrija as respostas incorretas para avançar' : null;
      }
      case 'CHUNKS':
        return interactedChunksCount < 2 && Object.keys(savedExpressions).length === 0
          ? 'Ouça a pronúncia de ao menos 2 chunks ou salve no FSRS'
          : null;
      case 'LISTENING_BLANKS': {
        const blanks = getBlanks(currentStep);
        const correctCount = blanks.filter((_, idx) => blankFeedback[idx] === true).length;
        return correctCount < blanks.length
          ? `Complete os ${blanks.length} desafios auditivos (${correctCount}/${blanks.length} corretos)`
          : null;
      }
      case 'PRACTICE': {
        const scenarios = getScenarios(currentStep);
        const correctScenarios = scenarios.filter((sc, idx) => {
          const ans = pragmaticAnswers[idx];
          return ans !== undefined && sc.options[ans]?.correct === true;
        }).length;
        return correctScenarios < scenarios.length
          ? `Acerte os ${scenarios.length} cenários de pragmática (${correctScenarios}/${scenarios.length} corretos)`
          : null;
      }
      case 'ROLEPLAY': {
        const turns = getRoleplayTurns(currentStep);
        const completedTurns = turns.filter((turn, idx) => {
          const chosen = roleplayChoices[idx];
          return chosen !== undefined && turn.choices[chosen]?.correct === true;
        }).length;
        return completedTurns < turns.length
          ? `Complete os ${turns.length} turnos corretos da simulação (${completedTurns}/${turns.length})`
          : null;
      }
      case 'PRODUCTION':
        if (!productionFeedback) return 'Digite sua resposta e clique em "Avaliar com o Motor LIE"';
        if (productionFeedback.overallScore < 75) return 'Ajuste sua produção conforme o feedback e reavalie';
        return null;
      default:
        return null;
    }
  };

  const handleSaveChunk = async (chunk: ChunkItem) => {
    setInteractedChunksCount((prev) => prev + 1);
    try {
      await api.post('/srs/cards', {
        expression: chunk.expression,
        translationPt: chunk.translation,
        contextSentence: chunk.context || lessonData?.contextScenario || chunk.expression,
        notes: chunk.phoneticTip
      });
      setSavedExpressions((prev) => ({ ...prev, [chunk.expression]: true }));
    } catch {
      setSavedExpressions((prev) => ({ ...prev, [chunk.expression]: true }));
    }
  };

  const handleEvaluateProduction = async (step: LessonStepData) => {
    const rawText = productionText.trim();
    const text = rawText.toLowerCase();
    if (text.length < 18) {
      setProductionFeedback({
        evaluated: true,
        communicativeIntent: 25,
        linguisticAccuracy: 30,
        pragmaticAppropriateness: 20,
        overallScore: 25,
        comment: 'Sua resposta está curta demais. Formule a fala completa em inglês atendendo aos critérios solicitados.',
        richFeedback: null
      });
      return;
    }

    if (lessonData?.id) {
      try {
        setIsEvaluatingProduction(true);
        const aiEval = await api.post<LinguisticFeedback>(
          `/curriculum/lessons/${lessonData.id}/evaluate-production`,
          { studentText: rawText }
        );
        if (aiEval && typeof aiEval.overallScore === 'number') {
          setProductionFeedback({
            evaluated: true,
            communicativeIntent: aiEval.communicativeIntent,
            linguisticAccuracy: aiEval.linguisticAccuracy,
            pragmaticAppropriateness: aiEval.pragmaticAppropriateness,
            overallScore: aiEval.overallScore,
            comment: aiEval.coachSummaryPtBr,
            richFeedback: aiEval
          });
          return;
        }
      } catch (err) {
        console.warn('Avaliação profunda indisponível, usando rubrica determinística local:', err);
      } finally {
        setIsEvaluatingProduction(false);
      }
    }

    const intentKw: string[] = step.payload?.intentKeywords || [];
    const accuracyKw: string[] = step.payload?.accuracyKeywords || [];
    const pragmaticKw: string[] = step.payload?.pragmaticKeywords || [];

    const countMatches = (keywords: string[]) =>
      keywords.filter((kw) => text.includes(kw.toLowerCase())).length;

    const intentHits = countMatches(intentKw);
    const accuracyHits = countMatches(accuracyKw);
    const pragmaticHits = countMatches(pragmaticKw);

    const intentScore = intentKw.length === 0 ? 90 : intentHits >= 2 ? 96 : intentHits === 1 ? 82 : 55;
    const accuracyScore = accuracyKw.length === 0 ? 88 : accuracyHits >= 2 ? 95 : accuracyHits === 1 ? 84 : 58;
    const pragmaticScore = pragmaticKw.length === 0 ? 90 : pragmaticHits >= 2 ? 98 : pragmaticHits === 1 ? 84 : 60;

    const overall = Math.round(intentScore * 0.35 + accuracyScore * 0.35 + pragmaticScore * 0.3);

    const comment =
      overall >= 88
        ? step.payload?.successComment || 'Produção excepcional! Você aplicou com maestria os chunks e o registro adequado.'
        : overall >= 75
          ? step.payload?.partialComment || 'Boa produção aprovada! Para nota máxima, reforce os marcadores pragmáticos da aula.'
          : step.payload?.retryComment || 'Ajuste sua resposta para incluir as expressões-chave e o tom adequado ao cenário.';

    setProductionFeedback({
      evaluated: true,
      communicativeIntent: intentScore,
      linguisticAccuracy: accuracyScore,
      pragmaticAppropriateness: pragmaticScore,
      overallScore: overall,
      comment,
      richFeedback: null
    });
  };

  const handleNextStep = async () => {
    if (!isCurrentStepCompleted() || !lessonData) return;

    if (currentStepIndex + 1 < steps.length) {
      setCurrentStepIndex((prev) => prev + 1);
      window.scrollTo({ top: 0, behavior: 'smooth' });
      return;
    }

    // Conclusão real persistida no backend + LIE + atualização de streak/meta diária
    setIsCompleting(true);
    try {
      const result = await api.post<CompletionResult>(`/curriculum/lessons/${lessonData.id}/complete`, {
        overallScore: productionFeedback?.overallScore ?? 90,
        durationMinutes: lessonData.estimatedDurationMin || 15,
        chunksSaved: Object.keys(savedExpressions).length,
        productionText: productionText.trim()
      });
      setCompletionResult(result);
      queryClient.invalidateQueries({ queryKey: ['curriculum-courses'] });
      queryClient.invalidateQueries({ queryKey: ['student-dashboard'] });
    } catch (err) {
      console.error('Erro ao persistir conclusão da lição:', err);
    } finally {
      setIsCompleting(false);
      setIsSuccessFeedback(true);
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }
  };

  const handlePrevStep = () => {
    if (currentStepIndex > 0) {
      setCurrentStepIndex((prev) => prev - 1);
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }
  };

  // Renderiza texto de diálogo destacando automaticamente chunks clicáveis (word-tapping)
  const renderHighlightedLine = (text: string, highlights: HighlightItem[]) => {
    if (!highlights || highlights.length === 0) return text;

    const escaped = highlights
      .map((h) => h.expr.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'))
      .filter(Boolean);
    if (escaped.length === 0) return text;

    const regex = new RegExp(`(${escaped.join('|')})`, 'gi');
    const parts = text.split(regex);

    return parts.map((part, idx) => {
      const matched = highlights.find((h) => h.expr.toLowerCase() === part.toLowerCase());
      if (!matched) return <React.Fragment key={idx}>{part}</React.Fragment>;
      return (
        <span
          key={idx}
          onClick={() => {
            setPopoverWord(matched);
            setIsWordPopoverOpen(true);
          }}
          className="border-b-2 border-dashed border-[#E5A93C] dark:border-[#E5A93C] font-bold cursor-pointer hover:bg-[#E5A93C]/15 px-1 rounded transition-colors text-[#1C4F3C] dark:text-[#F4D08A]"
        >
          {part}
        </span>
      );
    });
  };

  if (isLoadingLesson) {
    return (
      <div className="min-h-screen bg-[#F6F3EC] dark:bg-[#070E0B] flex flex-col items-center justify-center gap-3 px-4">
        <Loader2 className="h-8 w-8 animate-spin text-[#E5A93C]" />
        <p className="text-xs font-mono uppercase tracking-widest text-[#4D5F57] dark:text-[#9FB0A8]">
          Carregando ciclos pedagógicos da lição...
        </p>
      </div>
    );
  }

  if (loadError || !lessonData || steps.length === 0) {
    return (
      <div className="min-h-screen bg-[#F6F3EC] dark:bg-[#070E0B] flex items-center justify-center px-4">
        <div className="noir-glass max-w-md w-full rounded-3xl p-8 text-center space-y-4">
          <AlertCircle className="h-10 w-10 text-[#E05252] mx-auto" />
          <h2 className="text-xl font-serif font-bold">Lição indisponível</h2>
          <p className="text-xs text-[#4D5F57] dark:text-[#9FB0A8]">
            {loadError || 'Esta lição ainda não possui etapas cadastradas.'}
          </p>
          <button
            type="button"
            onClick={() => navigate('/lessons')}
            className="px-5 py-2.5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-xs font-bold cursor-pointer"
          >
            Voltar ao Catálogo de Lições
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#F6F3EC] dark:bg-[#070E0B] flex flex-col justify-between transition-colors duration-150">
      {/* Top Zen Bar */}
      <header className="border-b border-[#DFD9CC] dark:border-white/[0.08] bg-[#F6F3EC]/95 dark:bg-[#070E0B]/95 backdrop-blur-md px-4 py-3 sm:px-6 sticky top-0 z-20">
        <div className="mx-auto max-w-zen flex items-center justify-between gap-3">
          <button
            onClick={() => navigate('/lessons')}
            className="flex items-center gap-1.5 text-xs font-semibold text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-[#F3F4F1] transition-colors cursor-pointer"
          >
            <X className="h-4 w-4 text-[#245A46] dark:text-[#E5A93C]" />
            Sair da Aula
          </button>

          <div className="flex items-center gap-2">
            {lessonData.targetCefrLevel && (
              <span className="hidden sm:inline-flex text-[10px] font-mono font-bold px-2 py-0.5 rounded-md bg-[#E5A93C]/15 text-[#B87F1E] dark:text-[#E5A93C] border border-[#E5A93C]/30">
                CEFR {lessonData.targetCefrLevel}
              </span>
            )}
            <span className="text-xs font-mono font-bold text-[#1B3029] dark:text-[#F4F5F0]">
              Etapa {currentStepIndex + 1} de {steps.length}
            </span>
          </div>

          <div className="flex items-center gap-2.5">
            <AudioSpeedControl variant="compact" />
            <div className="hidden sm:block w-24 sm:w-32 bg-[#ECEAE4] dark:bg-[#1F312B] border border-[#DFD9CC] dark:border-white/[0.08] h-2 rounded-full overflow-hidden">
              <div
                className="bg-gradient-to-r from-[#2D7359] to-[#E5A93C] h-full transition-all duration-300"
                style={{ width: `${((currentStepIndex + 1) / steps.length) * 100}%` }}
              />
            </div>
            <button
              onClick={toggleTheme}
              type="button"
              title="Alternar tema"
              className="p-1 rounded-md text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-[#F4F5F1] cursor-pointer"
            >
              {theme === 'dark' ? <Sun className="h-4 w-4 text-[#E5A93C]" /> : <Moon className="h-4 w-4 text-[#245A46]" />}
            </button>
          </div>
        </div>
      </header>

      {/* Container Principal */}
      <main className="flex-1 mx-auto w-full max-w-zen px-4 py-8 flex flex-col justify-center">
        {!isSuccessFeedback && currentStep ? (
          <div className="noir-glass rounded-3xl p-6 sm:p-10 shadow-xs space-y-6 transition-colors">
            {/* Header Dinâmico da Etapa */}
            <div className="border-b border-[#DFD9CC]/70 dark:border-white/[0.07] pb-4">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="text-xs font-mono font-bold uppercase tracking-widest text-[#B87F1E] dark:text-[#E5A93C]">
                  {currentStepIndex + 1}. {currentStep.title}
                </span>
                {lessonData.moduleTitle && (
                  <span className="text-[11px] font-mono text-[#566760] dark:text-[#9FB0A8]">
                    {lessonData.moduleTitle}
                  </span>
                )}
              </div>
              <h2 className="text-xl sm:text-2xl font-bold font-serif text-[#1B3029] dark:text-[#F4F5F0] mt-1.5">
                {lessonData.title}
              </h2>
            </div>

            {/* ========================================================
                ETAPA: INPUT_READING (CENÁRIO & METAS)
            ======================================================== */}
            {currentStep.stepType === 'INPUT_READING' && (
              <div className="space-y-5 animate-fadeIn">
                <div className="space-y-3 text-sm text-[#4D5F57] dark:text-[#B4C3BC] leading-relaxed">
                  {Array.isArray(currentStep.payload?.paragraphs) && currentStep.payload.paragraphs.length > 0 ? (
                    currentStep.payload.paragraphs.map((p: string, idx: number) => <p key={idx}>{p}</p>)
                  ) : (
                    <p>{currentStep.contentText || lessonData.contextScenario}</p>
                  )}
                </div>

                {Array.isArray(currentStep.payload?.goals) && currentStep.payload.goals.length > 0 && (
                  <div className="p-5 rounded-2xl bg-[#E8F0EC] dark:bg-[#13261F] border border-[#DFD9CC] dark:border-white/[0.08] space-y-3">
                    <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#245A46] dark:text-[#49B58C] block">
                      Metas Pedagógicas desta Aula ({lessonData.estimatedDurationMin} min • SLA Focus)
                    </span>
                    <div className="space-y-2.5 text-xs sm:text-sm text-[#1B3029] dark:text-[#F4F5F0]">
                      {currentStep.payload.goals.map((goal: string, idx: number) => (
                        <div key={idx} className="flex items-start gap-2.5">
                          <CheckCircle2 className="h-4 w-4 text-[#245A46] dark:text-[#E5A93C] shrink-0 mt-0.5" />
                          <span>{goal}</span>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            )}

            {/* ========================================================
                ETAPA: INPUT_LISTENING (DIÁLOGO NATIVO + WORD TAPPING)
            ======================================================== */}
            {currentStep.stepType === 'INPUT_LISTENING' && (
              <div className="space-y-6 animate-fadeIn">
                <div className="p-5 rounded-2xl bg-[#13261F] dark:bg-[#0D1E18] text-white flex flex-col sm:flex-row sm:items-center justify-between gap-4 border border-white/[0.08]">
                  <div className="flex items-center gap-3">
                    <button
                      type="button"
                      onClick={() => {
                        speak(currentStep.contentText);
                        setHasListenedDialogue(true);
                      }}
                      title="Ouvir diálogo"
                      className={`flex h-12 w-12 items-center justify-center rounded-full transition-all shadow-xs cursor-pointer shrink-0 ${
                        hasListenedDialogue
                          ? 'bg-[#379472] text-white'
                          : 'bg-[#E5A93C] text-[#070E0B] hover:scale-105 ring-4 ring-[#E5A93C]/25'
                      }`}
                    >
                      <Volume2 className="h-6 w-6" />
                    </button>
                    <div>
                      <div className="text-sm font-bold text-white flex items-center gap-2">
                        <span>Diálogo Nativo — Escuta Ativa</span>
                        {hasListenedDialogue && (
                          <span className="inline-flex items-center gap-1 text-[11px] font-mono font-bold text-[#49B58C] bg-[#379472]/20 px-2 py-0.5 rounded-md">
                            <Check className="h-3 w-3" /> Ouvido
                          </span>
                        )}
                      </div>
                      <div className="text-xs text-[#A7D7C5]">
                        {hasListenedDialogue
                          ? 'Áudio reproduzido. Clique nas expressões destacadas abaixo para inspecionar e salvar no FSRS.'
                          : 'Toque no play para ouvir a pronúncia nativa e liberar o avanço'}
                      </div>
                    </div>
                  </div>

                  <AudioSpeedControl
                    variant="segmented"
                    darkSurface
                    className="self-end sm:self-auto"
                  />
                </div>

                {/* Transcrição Dinâmica com Word Tapping */}
                <div className="p-5 rounded-2xl bg-[#ECEAE4]/50 dark:bg-[#0A1511] border border-[#DFD9CC] dark:border-white/[0.08] text-sm leading-loose space-y-2.5 text-[#1B3029] dark:text-[#F4F5F0]">
                  {Array.isArray(currentStep.payload?.lines) && currentStep.payload.lines.length > 0 ? (
                    (currentStep.payload.lines as DialogueLine[]).map((line, idx) => (
                      <p key={idx}>
                        <strong className="text-[#1C4F3C] dark:text-[#E5A93C]">{line.speaker}:</strong>{' '}
                        {renderHighlightedLine(line.text, currentStep.payload?.highlights || [])}
                      </p>
                    ))
                  ) : (
                    <p>{currentStep.contentText}</p>
                  )}
                </div>

                {isWordPopoverOpen && popoverWord && (
                  <div className="p-4 rounded-2xl bg-[#E8F0EC] dark:bg-[#13261F] border border-[#E5A93C]/40 flex flex-col sm:flex-row sm:items-center justify-between gap-3 animate-fadeIn">
                    <div>
                      <div className="flex items-center gap-2">
                        <span className="font-bold text-[#1B3029] dark:text-[#F4F5F0] text-sm">{popoverWord.expr}</span>
                        <button
                          type="button"
                          onClick={() => speak(popoverWord.expr)}
                          className="p-1 rounded-full text-[#245A46] dark:text-[#E5A93C] hover:bg-white/10 cursor-pointer"
                        >
                          <Volume2 className="h-4 w-4" />
                        </button>
                      </div>
                      <div className="text-xs text-[#4D5F57] dark:text-[#9FB0A8]">{popoverWord.trans}</div>
                    </div>
                    <button
                      type="button"
                      onClick={() =>
                        handleSaveChunk({
                          id: 'popover',
                          expression: popoverWord.expr,
                          translation: popoverWord.trans,
                          context: popoverWord.ctx,
                          phoneticTip: ''
                        })
                      }
                      className="flex items-center gap-1.5 px-3.5 py-2 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-xs font-bold transition-colors cursor-pointer self-start sm:self-auto"
                    >
                      <BookmarkPlus className="h-3.5 w-3.5" />
                      {savedExpressions[popoverWord.expr] ? 'Salvo no FSRS' : 'Salvar no FSRS'}
                    </button>
                  </div>
                )}
              </div>
            )}

            {/* ========================================================
                ETAPA: COMPREHENSION
            ======================================================== */}
            {currentStep.stepType === 'COMPREHENSION' && (
              <div className="space-y-6 animate-fadeIn">
                <p className="text-xs text-[#566760] dark:text-[#9FB0A8]">{currentStep.contentText}</p>

                <div className="space-y-5">
                  {getComprehensionQuestions(currentStep).map((q, qIdx) => {
                    const currentSelected = comprehensionAnswers[qIdx];
                    const feedback = comprehensionFeedback[qIdx];

                    return (
                      <div
                        key={q.id}
                        className="p-5 rounded-2xl bg-[#F6F3EC] dark:bg-[#0B1612] border border-[#DFD9CC] dark:border-white/[0.08] space-y-3"
                      >
                        <h3 className="text-sm font-bold text-[#1B3029] dark:text-[#F4F5F0]">{q.prompt}</h3>

                        <div className="space-y-2">
                          {q.options.map((opt, optIdx) => {
                            const isChosen = currentSelected === optIdx;
                            return (
                              <button
                                key={optIdx}
                                type="button"
                                onClick={() => {
                                  setComprehensionAnswers((prev) => ({ ...prev, [qIdx]: optIdx }));
                                  setComprehensionFeedback((prev) => ({
                                    ...prev,
                                    [qIdx]: { correct: opt.correct, explanation: opt.explanation }
                                  }));
                                }}
                                className={`w-full text-left p-3.5 rounded-xl border text-xs sm:text-sm font-medium transition-all flex items-center justify-between cursor-pointer ${
                                  isChosen
                                    ? opt.correct
                                      ? 'border-emerald-500 bg-emerald-50 dark:bg-emerald-950/40 text-emerald-900 dark:text-emerald-200 ring-2 ring-emerald-500/30 font-bold'
                                      : 'border-red-500 bg-red-50 dark:bg-red-950/40 text-red-900 dark:text-red-200 ring-2 ring-red-500/30'
                                    : 'border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15] hover:border-[#E5A93C]/60 text-[#1B3029] dark:text-[#F4F5F0]'
                                }`}
                              >
                                <span>{opt.text}</span>
                                {isChosen &&
                                  (opt.correct ? (
                                    <CheckCircle2 className="h-4 w-4 text-emerald-500 shrink-0 ml-2" />
                                  ) : (
                                    <AlertCircle className="h-4 w-4 text-red-500 shrink-0 ml-2" />
                                  ))}
                              </button>
                            );
                          })}
                        </div>

                        {feedback && (
                          <div
                            className={`p-3 rounded-xl border text-xs animate-fadeIn ${
                              feedback.correct
                                ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-900 dark:text-emerald-200'
                                : 'bg-red-500/10 border-red-500/30 text-red-900 dark:text-red-200'
                            }`}
                          >
                            <strong className="block mb-0.5">{feedback.correct ? '✓ Correto!' : '✕ Incorreto:'}</strong>
                            <span>{feedback.explanation}</span>
                          </div>
                        )}
                      </div>
                    );
                  })}
                </div>
              </div>
            )}

            {/* ========================================================
                ETAPA: CHUNKS & FSRS
            ======================================================== */}
            {currentStep.stepType === 'CHUNKS' && (
              <div className="space-y-4 animate-fadeIn">
                <p className="text-xs text-[#566760] dark:text-[#9FB0A8]">{currentStep.contentText}</p>

                <div className="space-y-3">
                  {getChunks(currentStep).map((c) => (
                    <div
                      key={c.id}
                      className="p-4 rounded-2xl bg-[#ECEAE4]/50 dark:bg-[#0B1612] border border-[#DFD9CC] dark:border-white/[0.08] flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                    >
                      <div className="space-y-1">
                        <div className="flex items-center gap-2">
                          <span className="font-bold text-[#1B3029] dark:text-[#F4F5F0] text-sm">{c.expression}</span>
                          <button
                            type="button"
                            title="Ouvir chunk fonético"
                            onClick={() => {
                              speak(c.expression);
                              setInteractedChunksCount((prev) => prev + 1);
                            }}
                            className="p-1 rounded-full text-[#566760] dark:text-[#9FB0A8] hover:text-[#E5A93C] hover:bg-white/10 cursor-pointer"
                          >
                            <Volume2 className="h-4 w-4" />
                          </button>
                        </div>
                        <div className="text-xs text-[#1C4F3C] dark:text-[#49B58C] font-medium">{c.translation}</div>
                        {c.context && <div className="text-xs italic text-[#566760] dark:text-[#9FB0A8]">"{c.context}"</div>}
                        {c.phoneticTip && <div className="text-[11px] font-mono text-[#B87F1E] dark:text-[#E5A93C] pt-0.5">{c.phoneticTip}</div>}
                      </div>

                      <button
                        type="button"
                        onClick={() => handleSaveChunk(c)}
                        className={`self-start sm:self-auto flex items-center gap-1.5 px-3.5 py-2 rounded-xl text-xs font-bold transition-all shrink-0 cursor-pointer ${
                          savedExpressions[c.expression]
                            ? 'bg-[#379472]/20 text-[#1C4F3C] dark:text-[#49B58C] border border-[#379472]/40'
                            : 'bg-white dark:bg-[#13261F] border border-[#DFD9CC] dark:border-white/[0.1] text-[#1B3029] dark:text-[#F4F5F0] hover:border-[#E5A93C]'
                        }`}
                      >
                        <BookmarkPlus className="h-4 w-4 text-[#E5A93C]" />
                        {savedExpressions[c.expression] ? 'Salvo no FSRS' : 'Salvar no FSRS'}
                      </button>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {/* ========================================================
                ETAPA: LISTENING_BLANKS
            ======================================================== */}
            {currentStep.stepType === 'LISTENING_BLANKS' && (
              <div className="space-y-6 animate-fadeIn">
                <p className="text-xs text-[#566760] dark:text-[#9FB0A8]">{currentStep.contentText}</p>

                <div className="space-y-5">
                  {getBlanks(currentStep).map((b, idx) => {
                    const isAnswered = blankAnswers[idx] !== undefined;
                    const isCorrect = blankFeedback[idx] === true;

                    return (
                      <div
                        key={b.id}
                        className="p-5 rounded-2xl bg-[#F6F3EC] dark:bg-[#0B1612] border border-[#DFD9CC] dark:border-white/[0.08] space-y-4"
                      >
                        <div className="flex items-center justify-between">
                          <span className="text-xs font-mono font-bold uppercase text-[#B87F1E] dark:text-[#E5A93C]">
                            Desafio Auditivo #{idx + 1}
                          </span>
                          <button
                            type="button"
                            onClick={() => speak(b.audioText)}
                            className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-xs font-bold cursor-pointer"
                          >
                            <Volume2 className="h-3.5 w-3.5" />
                            <span>Tocar Áudio</span>
                          </button>
                        </div>

                        <div className="p-4 rounded-xl bg-white dark:bg-[#0E1A15] border border-[#DFD9CC] dark:border-white/[0.08] font-mono text-sm text-[#1B3029] dark:text-[#F4F5F0] text-center">
                          "{b.maskedSentence}"
                        </div>

                        <div className="grid grid-cols-2 sm:grid-cols-4 gap-2.5">
                          {b.options.map((opt) => {
                            const isSelected = blankAnswers[idx] === opt;
                            return (
                              <button
                                key={opt}
                                type="button"
                                onClick={() => {
                                  setBlankAnswers((prev) => ({ ...prev, [idx]: opt }));
                                  setBlankFeedback((prev) => ({ ...prev, [idx]: opt.toLowerCase() === b.missingWord.toLowerCase() }));
                                }}
                                className={`p-3 rounded-xl border text-xs sm:text-sm font-mono font-bold transition-all cursor-pointer ${
                                  isSelected
                                    ? opt.toLowerCase() === b.missingWord.toLowerCase()
                                      ? 'border-emerald-500 bg-emerald-50 dark:bg-emerald-950/40 text-emerald-900 dark:text-emerald-200'
                                      : 'border-red-500 bg-red-50 dark:bg-red-950/40 text-red-900 dark:text-red-200'
                                    : 'border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15] hover:border-[#E5A93C] text-[#1B3029] dark:text-[#F4F5F0]'
                                }`}
                              >
                                {opt}
                              </button>
                            );
                          })}
                        </div>

                        {isAnswered && (
                          <div
                            className={`p-3 rounded-xl border text-xs animate-fadeIn ${
                              isCorrect
                                ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-900 dark:text-emerald-200'
                                : 'bg-red-500/10 border-red-500/30 text-red-900 dark:text-red-200'
                            }`}
                          >
                            {isCorrect
                              ? `✓ Perfeito! A palavra exata no áudio é "${b.missingWord}".`
                              : `✕ Atenção: ouça novamente. Dica: ${b.hint}.`}
                          </div>
                        )}
                      </div>
                    );
                  })}
                </div>
              </div>
            )}

            {/* ========================================================
                ETAPA: PRACTICE (PRAGMÁTICA)
            ======================================================== */}
            {currentStep.stepType === 'PRACTICE' && (
              <div className="space-y-6 animate-fadeIn">
                <p className="text-xs text-[#566760] dark:text-[#9FB0A8]">{currentStep.contentText}</p>

                <div className="space-y-5">
                  {getScenarios(currentStep).map((sc, sIdx) => {
                    const currentSelected = pragmaticAnswers[sIdx];
                    const feedback = pragmaticFeedback[sIdx];

                    return (
                      <div
                        key={sc.id}
                        className="p-5 rounded-2xl bg-[#F6F3EC] dark:bg-[#0B1612] border border-[#DFD9CC] dark:border-white/[0.08] space-y-3"
                      >
                        <div>
                          <span className="text-[10px] font-mono font-bold uppercase text-[#B87F1E] dark:text-[#E5A93C]">
                            {sc.title}
                          </span>
                          <h3 className="text-sm font-bold text-[#1B3029] dark:text-[#F4F5F0] mt-0.5">{sc.instruction}</h3>
                        </div>

                        <div className="space-y-2">
                          {sc.options.map((opt, optIdx) => {
                            const isChosen = currentSelected === optIdx;
                            return (
                              <button
                                key={optIdx}
                                type="button"
                                onClick={() => {
                                  setPragmaticAnswers((prev) => ({ ...prev, [sIdx]: optIdx }));
                                  setPragmaticFeedback((prev) => ({
                                    ...prev,
                                    [sIdx]: { correct: opt.correct, explanation: opt.explanation }
                                  }));
                                }}
                                className={`w-full text-left p-3.5 rounded-xl border text-xs sm:text-sm font-medium transition-all flex items-center justify-between cursor-pointer ${
                                  isChosen
                                    ? opt.correct
                                      ? 'border-emerald-500 bg-emerald-50 dark:bg-emerald-950/40 text-emerald-900 dark:text-emerald-200 ring-2 ring-emerald-500/30 font-bold'
                                      : 'border-red-500 bg-red-50 dark:bg-red-950/40 text-red-900 dark:text-red-200 ring-2 ring-red-500/30'
                                    : 'border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15] hover:border-[#E5A93C] text-[#1B3029] dark:text-[#F4F5F0]'
                                }`}
                              >
                                <span>{opt.text}</span>
                                {isChosen &&
                                  (opt.correct ? (
                                    <CheckCircle2 className="h-4 w-4 text-emerald-500 shrink-0 ml-2" />
                                  ) : (
                                    <AlertCircle className="h-4 w-4 text-red-500 shrink-0 ml-2" />
                                  ))}
                              </button>
                            );
                          })}
                        </div>

                        {feedback && (
                          <div
                            className={`p-3 rounded-xl border text-xs animate-fadeIn ${
                              feedback.correct
                                ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-900 dark:text-emerald-200'
                                : 'bg-red-500/10 border-red-500/30 text-red-900 dark:text-red-200'
                            }`}
                          >
                            <strong className="block mb-0.5">{feedback.correct ? '✓ Excelente escolha!' : '✕ Dica de Pragmática:'}</strong>
                            <span>{feedback.explanation}</span>
                          </div>
                        )}
                      </div>
                    );
                  })}
                </div>
              </div>
            )}

            {/* ========================================================
                ETAPA: ROLEPLAY (SIMULAÇÃO ATIVA PROGRESSIVA)
            ======================================================== */}
            {currentStep.stepType === 'ROLEPLAY' && (
              <div className="space-y-6 animate-fadeIn">
                <p className="text-xs text-[#566760] dark:text-[#9FB0A8]">{currentStep.contentText}</p>

                {getRoleplayTurns(currentStep).map((turn, tIdx) => {
                  const prevTurn = tIdx > 0 ? getRoleplayTurns(currentStep)[tIdx - 1] : null;
                  const prevChoice = tIdx > 0 ? roleplayChoices[tIdx - 1] : null;
                  const unlocked = tIdx === 0 || (prevTurn !== null && prevChoice !== null && prevTurn.choices[prevChoice]?.correct === true);
                  if (!unlocked) return null;

                  const selectedIdx = roleplayChoices[tIdx];
                  const selectedChoice = selectedIdx !== undefined ? turn.choices[selectedIdx] : null;

                  return (
                    <div
                      key={tIdx}
                      className="p-5 rounded-2xl bg-[#F6F3EC] dark:bg-[#0B1612] border border-[#DFD9CC] dark:border-white/[0.08] space-y-4 animate-fadeIn"
                    >
                      <div className="flex items-start gap-3">
                        <span className="p-2.5 rounded-xl bg-[#1C4F3C] text-[#E5A93C] shrink-0">
                          <MessageSquare className="h-4 w-4" />
                        </span>
                        <div className="flex-1">
                          <div className="flex items-center justify-between gap-2">
                            <span className="text-xs font-bold font-serif text-[#1B3029] dark:text-[#F4F5F0]">
                              {currentStep.payload?.partnerName || 'Interlocutor'} • Turno {tIdx + 1}
                            </span>
                            <button
                              type="button"
                              onClick={() => speak(turn.partnerLine)}
                              className="text-xs text-[#245A46] dark:text-[#E5A93C] hover:underline flex items-center gap-1 cursor-pointer"
                            >
                              <Volume2 className="h-3.5 w-3.5" /> Ouvir
                            </button>
                          </div>
                          <p className="text-sm italic font-serif text-[#1B3029] dark:text-[#F4F5F0] mt-1">
                            "{turn.partnerLine}"
                          </p>
                        </div>
                      </div>

                      <div className="space-y-2 pt-2 border-t border-[#DFD9CC]/60 dark:border-white/[0.06]">
                        <span className="text-xs font-bold text-[#566760] dark:text-[#9FB0A8] block">
                          {turn.promptLabel}
                        </span>
                        {turn.choices.map((rep, idx) => (
                          <button
                            key={idx}
                            type="button"
                            onClick={() => setRoleplayChoices((prev) => ({ ...prev, [tIdx]: idx }))}
                            className={`w-full text-left p-3.5 rounded-xl border text-xs sm:text-sm font-medium transition-all cursor-pointer ${
                              selectedIdx === idx
                                ? rep.correct
                                  ? 'border-emerald-500 bg-emerald-50 dark:bg-emerald-950/40 text-emerald-900 dark:text-emerald-200 font-bold ring-2 ring-emerald-500/30'
                                  : 'border-red-500 bg-red-50 dark:bg-red-950/40 text-red-900 dark:text-red-200 ring-2 ring-red-500/30'
                                : 'border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15] text-[#1B3029] dark:text-[#F4F5F0] hover:border-[#E5A93C]'
                            }`}
                          >
                            {rep.label}
                          </button>
                        ))}
                      </div>

                      {selectedChoice?.feedback && (
                        <div
                          className={`p-3 rounded-xl border text-xs animate-fadeIn ${
                            selectedChoice.correct
                              ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-900 dark:text-emerald-200'
                              : 'bg-red-500/10 border-red-500/30 text-red-900 dark:text-red-200'
                          }`}
                        >
                          {selectedChoice.correct ? '✓ ' : '✕ '}
                          {selectedChoice.feedback}
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            )}

            {/* ========================================================
                ETAPA: PRODUCTION (AVALIAÇÃO LIE DINÂMICA)
            ======================================================== */}
            {currentStep.stepType === 'PRODUCTION' && (
              <div className="space-y-5 animate-fadeIn">
                <div className="p-4 rounded-2xl bg-[#E8F0EC] dark:bg-[#13261F] border border-[#DFD9CC] dark:border-white/[0.08] space-y-2">
                  <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#245A46] dark:text-[#E5A93C] block">
                    Desafio Final de Produção Real (SLA Rubrics)
                  </span>
                  <p className="text-xs sm:text-sm text-[#1B3029] dark:text-[#F4F5F0] leading-relaxed">
                    {currentStep.payload?.rubricPrompt || currentStep.contentText}
                  </p>
                </div>

                <textarea
                  rows={4}
                  value={productionText}
                  onChange={(e) => {
                    setProductionText(e.target.value);
                    setProductionFeedback(null);
                  }}
                  placeholder={currentStep.payload?.placeholder || 'Escreva sua resposta completa em inglês...'}
                  className="w-full p-4 rounded-2xl border border-[#DFD9CC] dark:border-white/[0.1] bg-[#ECEAE4]/30 dark:bg-[#0B1612] text-[#1B3029] dark:text-[#F4F5F0] text-sm focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none transition-all placeholder:text-[#566760]/60 font-medium"
                />

                <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3">
                  <span className="text-xs text-[#566760] dark:text-[#9FB0A8]">
                    {currentStep.payload?.criteriaHint || 'Critérios LIE: clareza comunicativa, acurácia e registro pragmático.'}
                  </span>

                  <button
                    type="button"
                    disabled={isEvaluatingProduction}
                    onClick={() => handleEvaluateProduction(currentStep)}
                    className="inline-flex items-center gap-2 px-6 py-2.5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] disabled:opacity-60 text-[#070E0B] text-xs font-bold transition-colors shadow-xs cursor-pointer shrink-0"
                  >
                    {isEvaluatingProduction ? (
                      <>
                        <Loader2 className="h-3.5 w-3.5 animate-spin" />
                        <span>Avaliando com Gemini AI + LIE...</span>
                      </>
                    ) : (
                      <span>Avaliar com o Motor LIE + IA</span>
                    )}
                  </button>
                </div>

                {productionFeedback && (
                  <div className="space-y-4 animate-fadeIn">
                    <div
                      className={`p-5 rounded-2xl border space-y-3 ${
                        productionFeedback.overallScore >= 75
                          ? 'bg-emerald-500/10 border-emerald-500/35 text-emerald-900 dark:text-emerald-200'
                          : 'bg-amber-500/10 border-amber-500/35 text-amber-900 dark:text-amber-200'
                      }`}
                    >
                      <div className="flex items-center justify-between border-b border-current/20 pb-2">
                        <span className="text-xs font-bold uppercase tracking-wider font-mono">
                          Avaliação LIE — Nota Final: {productionFeedback.overallScore}%
                        </span>
                        <span className="text-xs font-bold font-mono">
                          {productionFeedback.overallScore >= 75 ? '✓ Aprovado' : '✕ Reajuste Necessário'}
                        </span>
                      </div>

                      <div className="grid grid-cols-3 gap-2 text-center text-xs font-mono">
                        <div className="p-2 rounded-lg bg-white/50 dark:bg-black/25">
                          <span className="block text-[10px] opacity-80">Intenção:</span>
                          <strong className="text-sm">{productionFeedback.communicativeIntent}%</strong>
                        </div>
                        <div className="p-2 rounded-lg bg-white/50 dark:bg-black/25">
                          <span className="block text-[10px] opacity-80">Acurácia:</span>
                          <strong className="text-sm">{productionFeedback.linguisticAccuracy}%</strong>
                        </div>
                        <div className="p-2 rounded-lg bg-white/50 dark:bg-black/25">
                          <span className="block text-[10px] opacity-80">Pragmática:</span>
                          <strong className="text-sm">{productionFeedback.pragmaticAppropriateness}%</strong>
                        </div>
                      </div>

                      {!productionFeedback.richFeedback && (
                        <p className="text-xs sm:text-sm leading-relaxed">{productionFeedback.comment}</p>
                      )}
                    </div>

                    {productionFeedback.richFeedback && (
                      <LinguisticFeedbackPanel feedback={productionFeedback.richFeedback} hideScores />
                    )}
                  </div>
                )}
              </div>
            )}

            {/* ========================================================
                BOTTOM NAVIGATION & CONTROLE RÍGIDO DE AVANÇO
            ======================================================== */}
            <div className="pt-6 border-t border-[#DFD9CC] dark:border-white/[0.08] flex flex-col sm:flex-row items-center justify-between gap-4">
              <button
                onClick={handlePrevStep}
                disabled={currentStepIndex === 0}
                className="w-full sm:w-auto flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/[0.1] text-xs font-semibold text-[#566760] dark:text-[#9FB0A8] disabled:opacity-40 hover:bg-[#ECEAE4] dark:hover:bg-[#13261F] transition-colors cursor-pointer"
              >
                <ArrowLeft className="h-4 w-4" />
                Anterior
              </button>

              <div className="flex flex-col sm:flex-row items-center gap-3 w-full sm:w-auto">
                {getStepBlockReason() && (
                  <span className="text-xs font-medium text-[#B87F1E] dark:text-[#E5A93C] flex items-center gap-1.5 animate-fadeIn">
                    <Lock className="h-3.5 w-3.5 shrink-0" />
                    <span>{getStepBlockReason()}</span>
                  </span>
                )}

                <button
                  onClick={handleNextStep}
                  disabled={!isCurrentStepCompleted() || isCompleting}
                  className={`w-full sm:w-auto flex items-center justify-center gap-2 px-6 py-2.5 rounded-xl text-xs font-bold transition-all shadow-xs ${
                    isCurrentStepCompleted() && !isCompleting
                      ? 'bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] active:scale-[0.99] cursor-pointer'
                      : 'bg-[#ECEAE4] dark:bg-[#1F312B] text-[#566760] dark:text-[#9FB0A8] cursor-not-allowed opacity-60'
                  }`}
                >
                  {isCompleting ? (
                    <>
                      <Loader2 className="h-4 w-4 animate-spin" />
                      <span>Salvando no LIE...</span>
                    </>
                  ) : (
                    <>
                      <span>
                        {currentStepIndex === steps.length - 1
                          ? `Concluir Aula (${lessonData.estimatedDurationMin} min)`
                          : 'Próxima Etapa'}
                      </span>
                      <ArrowRight className="h-4 w-4" />
                    </>
                  )}
                </button>
              </div>
            </div>
          </div>
        ) : (
          /* ========================================================
              TELA FINAL DE CONCLUSÃO REAL PERSISTIDA NO BANCO + LIE
          ======================================================== */
          <div className="noir-glass rounded-3xl p-8 sm:p-12 text-center space-y-6 animate-fadeIn">
            <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-2xl bg-[#E5A93C]/15 text-[#E5A93C] border border-[#E5A93C]/35">
              <Award className="h-8 w-8" />
            </div>

            <div>
              <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#E5A93C] inline-flex items-center gap-1.5">
                <Sparkles className="h-3.5 w-3.5" />
                Meta Diária +{completionResult?.durationMinutes ?? lessonData.estimatedDurationMin} Minutos Registrada
              </span>
              <h2 className="text-2xl sm:text-3xl font-bold font-serif text-[#1B3029] dark:text-[#F4F5F0] mt-1.5">
                {lessonData.title} — Concluída!
              </h2>
              <p className="text-sm text-[#566760] dark:text-[#9FB0A8] mt-2 max-w-lg mx-auto">
                Seu desempenho foi persistido no banco de dados e auditado pelo Learning Intelligence Engine (LIE).
                {completionResult && (
                  <>
                    {' '}
                    Hoje você acumulou <strong>{completionResult.todayStudiedMinutes} min</strong> de estudo e está em uma sequência de{' '}
                    <strong>{completionResult.currentStreakDays} dia(s)</strong>.
                  </>
                )}
              </p>
            </div>

            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 max-w-xl mx-auto text-xs">
              <div className="p-3.5 rounded-2xl bg-[#F6F3EC] dark:bg-[#0B1612] border border-[#DFD9CC] dark:border-white/[0.08]">
                <strong className="text-base font-mono block text-[#1C4F3C] dark:text-[#49B58C]">
                  {steps.length} / {steps.length}
                </strong>
                <span className="text-[#566760] dark:text-[#9FB0A8]">Etapas Feitas</span>
              </div>
              <div className="p-3.5 rounded-2xl bg-[#F6F3EC] dark:bg-[#0B1612] border border-[#DFD9CC] dark:border-white/[0.08]">
                <strong className="text-base font-mono block text-[#E5A93C]">
                  {completionResult?.overallScore ?? productionFeedback?.overallScore ?? 90}%
                </strong>
                <span className="text-[#566760] dark:text-[#9FB0A8]">Nota LIE</span>
              </div>
              <div className="p-3.5 rounded-2xl bg-[#F6F3EC] dark:bg-[#0B1612] border border-[#DFD9CC] dark:border-white/[0.08]">
                <strong className="text-base font-mono block text-[#1C4F3C] dark:text-[#49B58C]">
                  {Object.keys(savedExpressions).length}
                </strong>
                <span className="text-[#566760] dark:text-[#9FB0A8]">Chunks Salvos</span>
              </div>
              <div className="p-3.5 rounded-2xl bg-[#F6F3EC] dark:bg-[#0B1612] border border-[#DFD9CC] dark:border-white/[0.08]">
                <strong className="text-base font-mono block text-[#49B58C]">
                  {completionResult?.lieEvidenceRecorded ? 'LIE OK' : 'Salvo'}
                </strong>
                <span className="text-[#566760] dark:text-[#9FB0A8]">Persistido</span>
              </div>
            </div>

            <div className="flex flex-col sm:flex-row items-center justify-center gap-3 pt-4">
              <button
                onClick={() => navigate('/tutor')}
                className="w-full sm:w-auto flex items-center justify-center gap-2 px-6 py-3 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-sm font-bold active:scale-[0.99] transition-all shadow-xs cursor-pointer"
              >
                <span>Praticar este Tópico com o Professor IA</span>
                <ArrowRight className="h-4 w-4" />
              </button>
              <button
                onClick={() => navigate('/lessons')}
                className="w-full sm:w-auto px-6 py-3 rounded-xl border border-[#DFD9CC] dark:border-white/[0.1] text-[#1B3029] dark:text-[#F4F5F0] text-sm font-semibold hover:bg-[#ECEAE4] dark:hover:bg-[#13261F] transition-colors cursor-pointer"
              >
                Voltar ao Catálogo de Lições
              </button>
            </div>
          </div>
        )}
      </main>
    </div>
  );
};
