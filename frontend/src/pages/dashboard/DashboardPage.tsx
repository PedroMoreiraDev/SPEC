import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { motion } from 'motion/react';
import { useAuthStore } from '../../store/authStore';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { api } from '../../api/client';
import { SrsStats, DailyGoalProgress, LearningPlan, PlannedActivity } from '../../types';
import {
  CinemaReveal,
  TiltSpotlightCard,
  MagneticButton,
} from '../../components/cinema/MotionPrimitives';
import {
  Brain,
  MessageSquare,
  Flame,
  Clock,
  Target,
  ArrowRight,
  CheckCircle2,
  Settings,
  Plus,
  Award,
  Sparkles,
  BookOpen,
  AlertCircle,
  Mic,
  Check,
  CheckCircle,
  Play,
  Map,
} from 'lucide-react';

export const DashboardPage: React.FC = () => {
  const { user, updateDailyGoal } = useAuthStore();
  const queryClient = useQueryClient();
  const [isChangingGoal, setIsChangingGoal] = useState(false);

  const { data: srsStats } = useQuery<SrsStats>({
    queryKey: ['srs-stats'],
    queryFn: () => api.get<SrsStats>('/srs/stats'),
    staleTime: 60000,
  });

  const { data: dailyGoal } = useQuery<DailyGoalProgress>({
    queryKey: ['daily-goal'],
    queryFn: () => api.get<DailyGoalProgress>('/student/daily-goal'),
    staleTime: 10000,
  });

  const { data: learningPlan, isLoading: isLoadingPlan } = useQuery<LearningPlan>({
    queryKey: ['today-learning-plan'],
    queryFn: () => api.get<LearningPlan>('/learning-plan/today'),
    staleTime: 30000,
  });

  const updateGoalMutation = useMutation({
    mutationFn: (newMinutes: number) =>
      api.put<DailyGoalProgress>('/student/daily-goal', { dailyGoalMinutes: newMinutes }),
    onSuccess: data => {
      queryClient.setQueryData(['daily-goal'], data);
      updateDailyGoal(data.dailyGoalMinutes);
      setIsChangingGoal(false);
    },
  });

  const logStudyTimeMutation = useMutation({
    mutationFn: (minutes: number) =>
      api.post<DailyGoalProgress>('/student/daily-goal/log-time', {
        minutes,
        activity: 'DASHBOARD_PRACTICE',
      }),
    onSuccess: data => {
      queryClient.setQueryData(['daily-goal'], data);
    },
  });

  const completeActivityMutation = useMutation({
    mutationFn: ({ activityId, actualMinutes }: { activityId: string; actualMinutes?: number }) =>
      api.patch<PlannedActivity>(`/learning-plan/activities/${activityId}/complete`, {
        actualMinutesStudied: actualMinutes,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['today-learning-plan'] });
      queryClient.invalidateQueries({ queryKey: ['daily-goal'] });
      queryClient.invalidateQueries({ queryKey: ['srs-stats'] });
    },
  });

  const todayMinutes = dailyGoal?.todayStudiedMinutes ?? 0;
  const goalMinutes = dailyGoal?.dailyGoalMinutes ?? user?.dailyGoalMinutes ?? 30;
  const percentage = dailyGoal?.progressPercentage ?? Math.min(100, Math.round((todayMinutes / goalMinutes) * 100));
  const isAchieved = dailyGoal?.isGoalAchieved ?? todayMinutes >= goalMinutes;
  const remaining = dailyGoal?.remainingMinutes ?? Math.max(0, goalMinutes - todayMinutes);

  const completedActivitiesCount = learningPlan?.activities?.filter(a => a.completed).length ?? 0;
  const totalActivitiesCount = learningPlan?.activities?.length ?? 0;
  const isPlanFinished = totalActivitiesCount > 0 && completedActivitiesCount === totalActivitiesCount;

  const renderActivityMeta = (activity: PlannedActivity) => {
    switch (activity.activityType) {
      case 'SRS_REVIEW':
        return {
          icon: Brain,
          glow: 'emerald' as const,
          badgeLabel: 'Prioridade 1 • Vocabulário FSRS',
          badgeColor:
            'bg-[#E4EFE9] dark:bg-[#142D23] text-[#1C4F3C] dark:text-[#49B58C] border border-[#2D7A5E]/30',
          actionUrl: '/vocabulary',
          actionText: 'Revisar Flashcards',
        };
      case 'MISTAKE_DRILL':
        return {
          icon: AlertCircle,
          glow: 'brass' as const,
          badgeLabel: 'Prioridade 2 • Recuperação Fóssil',
          badgeColor:
            'bg-[#FDF2D8] dark:bg-[#2B200B] text-[#B87F1E] dark:text-[#E5A93C] border border-[#E5A93C]/30',
          actionUrl: '/mistakes',
          actionText: 'Desconstruir Erro Fóssil',
        };
      case 'LESSON':
        return {
          icon: BookOpen,
          glow: 'ocean' as const,
          badgeLabel: 'Prioridade 3 • Lição Curricular',
          badgeColor:
            'bg-[#E4EDF3] dark:bg-[#122430] text-[#1E3F54] dark:text-[#68B0D8] border border-[#3A7CA5]/30',
          actionUrl: activity.referenceId ? `/lessons/${activity.referenceId}` : '/lessons',
          actionText: 'Iniciar Lição',
        };
      case 'SPEAKING_SIMULATION':
      default:
        return {
          icon: Mic,
          glow: 'emerald' as const,
          badgeLabel: 'Prioridade 4 • Conversação Oral',
          badgeColor:
            'bg-[#E4EFE9] dark:bg-[#142D23] text-[#1C4F3C] dark:text-[#49B58C] border border-[#2D7A5E]/30',
          actionUrl: '/speaking',
          actionText: 'Praticar no Speaking Studio',
        };
    }
  };

  return (
    <div className="mx-auto max-w-7xl px-4 py-7 sm:px-6 lg:px-8 space-y-8">
      {/* 1. BENTO HERO ASSIMÉTRICO (7 cols Boas-vindas & Meta + 5 cols Portal Adventures) */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
        {/* Esquerda: Cockpit de Boas-vindas & Meta Diária */}
        <div className="lg:col-span-7 noir-glass rounded-3xl p-6 sm:p-8 flex flex-col justify-between gap-6 relative">
          <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <span className="inline-flex items-center gap-2 text-[11px] font-mono font-bold uppercase tracking-widest text-[#B87F1E] dark:text-[#E5A93C]">
                <span className="h-1.5 w-1.5 rounded-full bg-[#E5A93C] animate-pulse" />
                Painel de Imersão • LIE Determinístico
              </span>
              <span className="px-2.5 py-0.5 rounded-lg bg-[#1C4F3C]/12 dark:bg-[#193027] border border-[#2D7A5E]/30 text-[11px] font-mono font-bold text-[#1C4F3C] dark:text-[#49B58C]">
                CEFR {user?.currentCefrLevel || 'A1'}
              </span>
            </div>

            <div>
              <h1 className="text-3xl sm:text-4xl font-serif font-bold tracking-tight leading-[1.12]">
                Olá, <span className="italic text-[#1C4F3C] dark:text-[#E5A93C]">{user?.fullName}</span>
              </h1>
              <p className="text-sm text-[#4D5F57] dark:text-[#9FB0A8] mt-1.5 max-w-[56ch]">
                Seu cérebro consolida fluência através de input compreensível, escolhas reais e repetição espaçada.
              </p>
            </div>

            <div className="flex flex-wrap items-center gap-3 pt-1">
              <Link to="/lessons">
                <MagneticButton
                  type="button"
                  className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-xs font-bold shadow-[0_10px_28px_-10px_rgba(229,169,60,0.55)] transition-colors cursor-pointer"
                >
                  <BookOpen className="h-4 w-4" />
                  <span>Trilha de Lições A1–B2</span>
                </MagneticButton>
              </Link>

              <Link
                to="/tutor"
                className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/60 dark:bg-white/[0.04] hover:border-[#379472]/60 text-xs font-semibold transition-all"
              >
                <MessageSquare className="h-4 w-4 text-[#379472]" />
                <span>Professor IA</span>
              </Link>
            </div>
          </div>

          {/* Barra Viva de Meta Diária */}
          <div className="relative pt-5 border-t border-[#DFD9CC]/70 dark:border-white/[0.08] space-y-2.5">
            <div className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                {isAchieved ? (
                  <CheckCircle2 className="h-4 w-4 text-[#49B58C]" />
                ) : (
                  <Clock className="h-4 w-4 text-[#E5A93C]" />
                )}
                <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8]">
                  Meta Diária
                </span>
                <span className="text-sm font-mono font-bold tabular-nums">
                  {todayMinutes} / {goalMinutes} min
                </span>
              </div>

              <div className="flex items-center gap-2">
                <span className="text-xs font-mono font-bold text-[#1C4F3C] dark:text-[#E5A93C] tabular-nums">
                  {percentage}%
                </span>
                <button
                  type="button"
                  onClick={() => setIsChangingGoal(!isChangingGoal)}
                  title="Ajustar meta diária"
                  className="p-1.5 rounded-lg border border-[#DFD9CC] dark:border-white/10 hover:border-[#E5A93C]/50 text-[#4D5F57] dark:text-[#9FB0A8] transition-colors cursor-pointer"
                >
                  <Settings className="h-3.5 w-3.5" />
                </button>
              </div>
            </div>

            <div className="w-full h-2.5 rounded-full bg-[#ECE7DC] dark:bg-white/[0.07] overflow-hidden">
              <motion.div
                initial={{ width: 0 }}
                animate={{ width: `${percentage}%` }}
                transition={{ duration: 0.9, ease: [0.22, 1, 0.36, 1] }}
                className={`h-full rounded-full ${
                  isAchieved
                    ? 'bg-gradient-to-r from-[#2D7A5E] to-[#49B58C]'
                    : 'bg-gradient-to-r from-[#2D7A5E] via-[#379472] to-[#E5A93C]'
                }`}
              />
            </div>

            <div className="flex items-center justify-between text-[11px] text-[#4D5F57] dark:text-[#9FB0A8]">
              <span>
                {isAchieved
                  ? 'Meta diária concluída — memória sináptica consolidada.'
                  : `Faltam ${remaining} min para fechar sua meta de hoje.`}
              </span>
              {isAchieved && (
                <button
                  type="button"
                  onClick={() => logStudyTimeMutation.mutate(5)}
                  disabled={logStudyTimeMutation.isPending}
                  className="inline-flex items-center gap-1 font-mono font-bold text-[#49B58C] hover:underline cursor-pointer"
                >
                  <Plus className="h-3 w-3" /> +5 min extras
                </button>
              )}
            </div>

            {isChangingGoal && (
              <motion.div
                initial={{ opacity: 0, y: 6 }}
                animate={{ opacity: 1, y: 0 }}
                className="p-3 rounded-xl bg-white dark:bg-[#0B1410] border border-[#DFD9CC] dark:border-white/10 flex items-center justify-between gap-3"
              >
                <span className="text-xs font-mono text-[#4D5F57] dark:text-[#9FB0A8]">Nova meta:</span>
                <div className="flex items-center gap-1.5">
                  {[15, 30, 45, 60].map(mins => (
                    <button
                      type="button"
                      key={mins}
                      onClick={() => updateGoalMutation.mutate(mins)}
                      disabled={updateGoalMutation.isPending}
                      className={`px-2.5 py-1 text-xs font-mono font-bold rounded-lg border transition-all cursor-pointer ${
                        goalMinutes === mins
                          ? 'bg-[#E5A93C] text-[#070E0B] border-[#E5A93C]'
                          : 'border-[#DFD9CC] dark:border-white/10 hover:border-[#E5A93C]/50'
                      }`}
                    >
                      {mins}m
                    </button>
                  ))}
                </div>
              </motion.div>
            )}
          </div>
        </div>

        {/* Direita: Portal Cinematográfico English Adventures */}
        <div className="lg:col-span-5">
          <TiltSpotlightCard
            glowColor="brass"
            className="h-full !bg-[#08110D] !border-[#E5A93C]/35 brass-rim relative overflow-hidden flex flex-col justify-end min-h-[280px]"
          >
            <img
              src="/images/adventures/covers/adv-missing-witness.jpg"
              alt="English Adventures — The Missing Witness"
              className="absolute inset-0 h-full w-full object-cover opacity-75"
            />
            <div className="absolute inset-0 bg-gradient-to-t from-[#070E0B] via-[#070E0B]/55 to-transparent" />

            <div className="relative z-10 p-6 space-y-3 text-[#F4F5F0]">
              <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-black/60 backdrop-blur-md border border-[#E5A93C]/40 text-[10px] font-mono font-bold uppercase tracking-wider text-[#E5A93C]">
                <Map className="h-3 w-3" />
                <span>Em Cartaz • Tela Cheia</span>
              </div>
              <div>
                <h2 className="text-2xl font-serif font-bold leading-tight">
                  English Adventures
                </h2>
                <p className="text-xs text-[#C4D1CB] mt-1 leading-relaxed">
                  6 histórias ramificadas com escolhas de tom pragmático e múltiplos finais.
                </p>
              </div>
              <Link
                to="/adventures"
                className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-xs font-bold transition-colors shadow-md"
              >
                <Play className="h-3.5 w-3.5 fill-current" />
                <span>Abrir Galeria de Episódios</span>
              </Link>
            </div>
          </TiltSpotlightCard>
        </div>
      </div>

      {/* 2. TELEMETRIA EM 3 CARDS 3D/SPOTLIGHT */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <CinemaReveal delay={0.05}>
          <TiltSpotlightCard glowColor="brass" className="p-5 flex items-center gap-4">
            <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-[#FDF2D8] dark:bg-[#2B200B] text-[#B87F1E] dark:text-[#E5A93C] border border-[#E5A93C]/30 shrink-0">
              <Flame className="h-6 w-6" />
            </div>
            <div>
              <div className="text-2xl font-mono font-bold tabular-nums">
                {dailyGoal?.currentStreakDays ?? user?.currentStreakDays ?? 0} dias
              </div>
              <div className="text-xs font-medium text-[#4D5F57] dark:text-[#9FB0A8]">Sequência Ativa</div>
            </div>
          </TiltSpotlightCard>
        </CinemaReveal>

        <CinemaReveal delay={0.1}>
          <TiltSpotlightCard glowColor="emerald" className="p-5 flex items-center gap-4">
            <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-[#E4EFE9] dark:bg-[#142D23] text-[#1C4F3C] dark:text-[#49B58C] border border-[#2D7A5E]/30 shrink-0">
              <Target className="h-6 w-6" />
            </div>
            <div>
              <div className="text-2xl font-mono font-bold tabular-nums">
                CEFR {user?.currentCefrLevel || 'A1'}
              </div>
              <div className="text-xs font-medium text-[#4D5F57] dark:text-[#9FB0A8]">Nível Determinístico LIE</div>
            </div>
          </TiltSpotlightCard>
        </CinemaReveal>

        <CinemaReveal delay={0.15}>
          <Link to="/vocabulary" className="block h-full">
            <TiltSpotlightCard glowColor="ocean" className="p-5 flex items-center justify-between gap-4 h-full">
              <div className="flex items-center gap-4">
                <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-[#E4EDF3] dark:bg-[#122430] text-[#1E3F54] dark:text-[#68B0D8] border border-[#3A7CA5]/30 shrink-0">
                  <Brain className="h-6 w-6" />
                </div>
                <div>
                  <div className="text-2xl font-mono font-bold tabular-nums">
                    {srsStats?.dueCardsCount ?? 0}
                  </div>
                  <div className="text-xs font-medium text-[#4D5F57] dark:text-[#9FB0A8]">Revisões FSRS Hoje</div>
                </div>
              </div>
              <ArrowRight className="h-4 w-4 text-[#9FB0A8]" />
            </TiltSpotlightCard>
          </Link>
        </CinemaReveal>
      </div>

      {/* 3. PLANO DIÁRIO ADAPTATIVO (LIE ENGINE) */}
      <div className="space-y-5">
        <CinemaReveal className="flex flex-col sm:flex-row sm:items-end justify-between gap-3 border-b border-[#DFD9CC] dark:border-white/[0.08] pb-4">
          <div className="space-y-1">
            <div className="flex items-center gap-2">
              <Sparkles className="h-4 w-4 text-[#E5A93C]" />
              <span className="text-[11px] font-mono font-bold uppercase tracking-widest text-[#B87F1E] dark:text-[#E5A93C]">
                LIE Adaptive Engine
              </span>
            </div>
            <h2 className="text-2xl sm:text-3xl font-serif font-bold tracking-tight">
              Seu Plano Diário de Maestria
            </h2>
            <p className="text-xs sm:text-sm text-[#4D5F57] dark:text-[#9FB0A8]">
              {learningPlan?.focusObjective ?? 'Calculando as micro-ações prioritárias para o seu dia...'}
            </p>
          </div>

          <div className="flex items-center gap-3 text-xs font-mono text-[#4D5F57] dark:text-[#9FB0A8]">
            <span className="px-2.5 py-1 rounded-lg bg-[#ECE7DC] dark:bg-[#13221C] border border-[#DFD9CC] dark:border-white/10 font-bold text-[#14251E] dark:text-[#F4F5F0] tabular-nums">
              {completedActivitiesCount} / {totalActivitiesCount} concluídas
            </span>
            <span>~{learningPlan?.estimatedTotalMinutes ?? 0} min</span>
          </div>
        </CinemaReveal>

        {isPlanFinished && (
          <div className="p-4 rounded-2xl bg-[#142D23]/80 border border-[#49B58C]/40 flex items-center gap-3 text-emerald-100">
            <Award className="h-5 w-5 text-[#E5A93C] shrink-0" />
            <p className="text-xs sm:text-sm font-medium">
              100% das micro-ações do seu plano diário concluídas. Excelente consistência cognitiva.
            </p>
          </div>
        )}

        {isLoadingPlan ? (
          <div className="p-10 rounded-2xl noir-glass text-center space-y-3">
            <div className="animate-spin h-6 w-6 border-2 border-[#E5A93C] border-t-transparent rounded-full mx-auto" />
            <p className="text-xs font-mono text-[#4D5F57] dark:text-[#9FB0A8]">
              Sincronizando FSRS, Mistake Intelligence e progressão curricular...
            </p>
          </div>
        ) : learningPlan && learningPlan.activities.length === 0 ? (
          <div className="p-10 rounded-2xl noir-glass text-center space-y-3">
            <CheckCircle2 className="h-9 w-9 text-[#49B58C] mx-auto" />
            <h3 className="text-lg font-serif font-bold">Tudo em dia por hoje</h3>
            <p className="text-xs text-[#4D5F57] dark:text-[#9FB0A8] max-w-md mx-auto">
              Aproveite para explorar um novo episódio de English Adventures ou praticar conversação no Tutor IA.
            </p>
            <div className="pt-2 flex justify-center gap-3">
              <Link
                to="/adventures"
                className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[#E5A93C] text-[#070E0B] text-xs font-bold"
              >
                <Map className="h-3.5 w-3.5" /> English Adventures
              </Link>
              <Link
                to="/tutor"
                className="inline-flex items-center gap-2 px-4 py-2 rounded-xl border border-[#DFD9CC] dark:border-white/10 text-xs font-semibold"
              >
                <MessageSquare className="h-3.5 w-3.5" /> Professor IA
              </Link>
            </div>
          </div>
        ) : (
          learningPlan && (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
              {learningPlan.activities.map((activity, idx) => {
                const meta = renderActivityMeta(activity);
                const Icon = meta.icon;

                return (
                  <CinemaReveal key={activity.id} delay={idx * 0.06}>
                    <TiltSpotlightCard
                      glowColor={meta.glow}
                      className={`p-6 flex flex-col justify-between gap-5 h-full ${
                        activity.completed ? 'opacity-70' : ''
                      }`}
                    >
                      <div className="space-y-3">
                        <div className="flex items-center justify-between gap-2">
                          <span className={`px-2.5 py-1 rounded-lg text-[10px] font-mono font-bold tracking-wide ${meta.badgeColor}`}>
                            {meta.badgeLabel}
                          </span>
                          <span className="text-xs font-mono text-[#4D5F57] dark:text-[#9FB0A8] flex items-center gap-1 tabular-nums">
                            <Clock className="h-3.5 w-3.5" />
                            {activity.estimatedMinutes} min
                          </span>
                        </div>

                        <div className="flex items-start gap-3.5 pt-1">
                          <div
                            className={`p-2.5 rounded-xl shrink-0 border ${
                              activity.completed
                                ? 'bg-[#142D23] text-[#49B58C] border-[#49B58C]/30'
                                : 'bg-[#ECE7DC] dark:bg-[#14261F] text-[#1C4F3C] dark:text-[#E5A93C] border-[#DFD9CC] dark:border-white/10'
                            }`}
                          >
                            <Icon className="h-5 w-5" />
                          </div>

                          <div>
                            <h3
                              className={`text-lg font-serif font-bold leading-snug ${
                                activity.completed ? 'line-through text-[#778880]' : ''
                              }`}
                            >
                              {activity.title}
                            </h3>
                            <p className="text-xs text-[#4D5F57] dark:text-[#9FB0A8] mt-1">
                              {activity.completed
                                ? `Concluída (${activity.actualMinutesStudied || activity.estimatedMinutes} min registrados)`
                                : 'Micro-ação priorizada pelo Learning Intelligence Engine.'}
                            </p>
                          </div>
                        </div>
                      </div>

                      <div className="pt-4 border-t border-[#DFD9CC]/70 dark:border-white/[0.07] flex items-center justify-between gap-3">
                        {activity.completed ? (
                          <span className="inline-flex items-center gap-1.5 text-xs font-mono font-bold text-[#49B58C]">
                            <CheckCircle className="h-4 w-4" /> Concluída
                          </span>
                        ) : (
                          <Link
                            to={meta.actionUrl}
                            className="inline-flex items-center gap-1.5 text-xs font-bold text-[#1C4F3C] dark:text-[#E5A93C] hover:translate-x-0.5 transition-transform"
                          >
                            <span>{meta.actionText}</span>
                            <ArrowRight className="h-3.5 w-3.5" />
                          </Link>
                        )}

                        <button
                          type="button"
                          onClick={() =>
                            completeActivityMutation.mutate({
                              activityId: activity.id,
                              actualMinutes: activity.estimatedMinutes,
                            })
                          }
                          disabled={activity.completed || completeActivityMutation.isPending}
                          className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold transition-all cursor-pointer ${
                            activity.completed
                              ? 'bg-[#ECE7DC] dark:bg-white/5 text-[#778880] cursor-default'
                              : 'border border-[#DFD9CC] dark:border-white/15 bg-white/60 dark:bg-white/[0.04] hover:border-[#49B58C] hover:text-[#49B58C]'
                          }`}
                        >
                          <Check className="h-3.5 w-3.5 text-[#49B58C]" />
                          <span>{activity.completed ? 'Feito' : 'Concluir'}</span>
                        </button>
                      </div>
                    </TiltSpotlightCard>
                  </CinemaReveal>
                );
              })}
            </div>
          )
        )}
      </div>
    </div>
  );
};
