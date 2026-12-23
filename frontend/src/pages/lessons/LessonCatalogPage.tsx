import React, { useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { motion } from 'motion/react';
import { api } from '../../api/client';
import { useAuthStore } from '../../store/authStore';
import { CefrLevel } from '../../types';
import { CinemaReveal, TiltSpotlightCard } from '../../components/cinema/MotionPrimitives';
import {
  Clock,
  Play,
  Layers,
  GraduationCap,
  Sparkles,
  CheckCircle2,
  RotateCcw,
  Star,
} from 'lucide-react';

interface LessonSummary {
  id: string;
  moduleId: string;
  moduleTitle: string;
  courseTitle: string;
  targetCefrLevel: CefrLevel;
  title: string;
  contextScenario: string;
  estimatedDurationMin: number;
  sortOrder: number;
  totalSteps: number;
  completed?: boolean;
  bestScore?: number | null;
  lastCompletedAt?: string | null;
}

interface ModuleSummary {
  id: string;
  courseId: string;
  title: string;
  description: string;
  sortOrder: number;
  lessons: LessonSummary[];
}

interface CourseSummary {
  id: string;
  title: string;
  description: string;
  targetCefrLevel: CefrLevel;
  sortOrder: number;
  totalLessonsCount: number;
  modules: ModuleSummary[];
}

type CefrFilter = 'ALL' | 'A1' | 'A2' | 'B1' | 'B2';

export const LessonCatalogPage: React.FC = () => {
  const { user } = useAuthStore();
  const navigate = useNavigate();
  const [selectedFilter, setSelectedFilter] = useState<CefrFilter>('ALL');

  const { data: courses = [], isLoading, error } = useQuery<CourseSummary[]>({
    queryKey: ['curriculum-courses'],
    queryFn: () => api.get<CourseSummary[]>('/curriculum/courses'),
  });

  const userCefr = (user?.currentCefrLevel || 'A1') as CefrLevel;

  const stats = useMemo(() => {
    const countsByLevel: Record<CefrFilter, number> = {
      ALL: 0,
      A1: 0,
      A2: 0,
      B1: 0,
      B2: 0,
    };
    let completedTotal = 0;

    for (const course of courses) {
      const lessons = course.modules.flatMap(m => m.lessons || []);
      const count = lessons.length;
      countsByLevel.ALL += count;
      if (course.targetCefrLevel in countsByLevel) {
        countsByLevel[course.targetCefrLevel as CefrFilter] += count;
      }
      completedTotal += lessons.filter(l => l.completed).length;
    }

    return { countsByLevel, completedTotal };
  }, [courses]);

  const filteredCourses = courses.filter(course => {
    if (selectedFilter === 'ALL') return true;
    return course.targetCefrLevel === selectedFilter;
  });

  const filters: Array<{ id: CefrFilter; label: string }> = [
    { id: 'ALL', label: `Todas (${stats.countsByLevel.ALL})` },
    { id: 'A1', label: `A1 • Fundação (${stats.countsByLevel.A1})` },
    { id: 'A2', label: `A2 • Cotidiano (${stats.countsByLevel.A2})` },
    { id: 'B1', label: `B1 • Autonomia (${stats.countsByLevel.B1})` },
    { id: 'B2', label: `B2 • Executivo (${stats.countsByLevel.B2})` },
  ];

  return (
    <div className="mx-auto max-w-7xl px-4 py-7 sm:px-6 lg:px-8 space-y-8">
      {/* Header Editorial Noir */}
      <div className="flex flex-col md:flex-row md:items-end justify-between gap-4 border-b border-[#DFD9CC] dark:border-white/[0.08] pb-6">
        <div className="space-y-2">
          <div className="inline-flex items-center gap-2 text-[11px] font-mono font-bold uppercase tracking-widest text-[#B87F1E] dark:text-[#E5A93C]">
            <GraduationCap className="h-4 w-4" />
            <span>Trilha Curricular Completa Calibrada ao CEFR</span>
          </div>
          <h1 className="text-3xl sm:text-4xl font-serif font-bold tracking-tight">
            Lições Estruturadas <span className="italic text-[#1C4F3C] dark:text-[#E5A93C]">A1 – B2</span>
          </h1>
          <p className="text-sm text-[#4D5F57] dark:text-[#9FB0A8] max-w-2xl leading-relaxed">
            {stats.countsByLevel.ALL || 20} lições progressivas em ciclos completos de 8 etapas com áudio neural, validação pedagógica rigorosa, chunks FSRS v4 e roleplay ativo.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5 self-start md:self-auto">
          <div className="noir-glass px-4 py-2.5 rounded-2xl flex items-center gap-2.5">
            <CheckCircle2 className="h-4 w-4 text-[#379472] dark:text-[#49B58C]" />
            <span className="text-xs font-mono text-[#4D5F57] dark:text-[#9FB0A8]">Progresso:</span>
            <span className="font-mono text-sm font-bold text-[#1C4F3C] dark:text-[#49B58C]">
              {stats.completedTotal} / {stats.countsByLevel.ALL || 20}
            </span>
          </div>

          <div className="noir-glass px-4 py-2.5 rounded-2xl flex items-center gap-3">
            <span className="text-xs font-mono text-[#4D5F57] dark:text-[#9FB0A8]">Seu Nível:</span>
            <span className="font-mono text-sm font-bold px-2.5 py-0.5 rounded-lg bg-[#E5A93C]/15 text-[#B87F1E] dark:text-[#E5A93C] border border-[#E5A93C]/30">
              CEFR {userCefr}
            </span>
          </div>
        </div>
      </div>

      {/* Filtros por CEFR com Indicador Deslizante Spring */}
      <div className="inline-flex flex-wrap items-center gap-1.5 p-1.5 rounded-2xl noir-glass">
        {filters.map(f => {
          const isActive = selectedFilter === f.id;
          return (
            <button
              key={f.id}
              type="button"
              onClick={() => setSelectedFilter(f.id)}
              className={`relative px-4 py-2 rounded-xl text-xs font-semibold transition-colors cursor-pointer ${
                isActive
                  ? 'text-[#070E0B] font-bold'
                  : 'text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-[#F4F5F0]'
              }`}
            >
              {isActive && (
                <motion.span
                  layoutId="lessonFilterPill"
                  className="absolute inset-0 rounded-xl bg-[#E5A93C] -z-10 shadow-xs"
                  transition={{ type: 'spring', stiffness: 420, damping: 30 }}
                />
              )}
              <span>{f.label}</span>
            </button>
          );
        })}
      </div>

      {isLoading ? (
        <div className="py-16 text-center space-y-3">
          <div className="w-8 h-8 border-2 border-[#E5A93C] border-t-transparent rounded-full animate-spin mx-auto" />
          <p className="text-xs font-mono text-[#4D5F57] dark:text-[#9FB0A8]">Carregando trilha de lições...</p>
        </div>
      ) : error ? (
        <div className="p-6 rounded-2xl noir-glass border border-[#E05252]/40 text-center">
          <p className="text-sm text-[#E05252]">
            Não foi possível carregar o catálogo de lições. Verifique sua conexão com o servidor.
          </p>
        </div>
      ) : (
        <div className="space-y-8">
          {filteredCourses.map((course, cIdx) => {
            const allCourseLessons = course.modules.flatMap(m => m.lessons || []);
            const completedInCourse = allCourseLessons.filter(l => l.completed).length;
            const totalInCourse = allCourseLessons.length || course.totalLessonsCount || 0;
            const progressPct = totalInCourse > 0 ? Math.round((completedInCourse / totalInCourse) * 100) : 0;
            const isRecommended = course.targetCefrLevel === userCefr;

            return (
              <CinemaReveal key={course.id} delay={cIdx * 0.06}>
                <div
                  className={`noir-glass rounded-3xl p-6 sm:p-8 space-y-6 ${
                    isRecommended ? 'ring-1 ring-[#E5A93C]/40' : ''
                  }`}
                >
                  <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4 border-b border-[#DFD9CC]/70 dark:border-white/[0.08] pb-5">
                    <div className="space-y-2">
                      <div className="flex flex-wrap items-center gap-2.5">
                        <span className="font-mono text-xs font-bold px-2.5 py-0.5 rounded-lg bg-[#E5A93C]/15 text-[#B87F1E] dark:text-[#E5A93C] border border-[#E5A93C]/30">
                          CEFR {course.targetCefrLevel}
                        </span>
                        {isRecommended && (
                          <span className="inline-flex items-center gap-1 font-mono text-[11px] font-bold px-2.5 py-0.5 rounded-lg bg-[#379472]/15 text-[#1C4F3C] dark:text-[#49B58C] border border-[#379472]/35">
                            <Star className="h-3 w-3 fill-current" />
                            Recomendado para seu nível
                          </span>
                        )}
                        <span className="text-xs font-mono text-[#4D5F57] dark:text-[#9FB0A8]">
                          {completedInCourse} / {totalInCourse} concluídas
                        </span>
                      </div>
                      <h2 className="text-2xl font-serif font-bold">{course.title}</h2>
                    </div>

                    <div className="space-y-2.5 lg:w-80 shrink-0">
                      <p className="text-xs sm:text-sm text-[#4D5F57] dark:text-[#9FB0A8] leading-relaxed">
                        {course.description}
                      </p>
                      <div className="space-y-1">
                        <div className="flex items-center justify-between text-[11px] font-mono text-[#4D5F57] dark:text-[#9FB0A8]">
                          <span>Conclusão da Trilha</span>
                          <span className="font-bold text-[#1C4F3C] dark:text-[#E5A93C]">{progressPct}%</span>
                        </div>
                        <div className="h-1.5 w-full rounded-full bg-[#DFD9CC]/70 dark:bg-white/[0.08] overflow-hidden">
                          <div
                            className="h-full rounded-full bg-gradient-to-r from-[#379472] to-[#E5A93C] transition-all duration-500"
                            style={{ width: `${progressPct}%` }}
                          />
                        </div>
                      </div>
                    </div>
                  </div>

                  <div className="space-y-6">
                    {course.modules.map(module => (
                      <div key={module.id} className="space-y-3.5">
                        <div className="flex items-center gap-2">
                          <Layers className="h-4 w-4 text-[#49B58C]" />
                          <h3 className="text-xs font-mono font-bold uppercase tracking-widest text-[#4D5F57] dark:text-[#9FB0A8]">
                            Módulo • {module.title}
                          </h3>
                        </div>

                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          {module.lessons.map(lesson => (
                            <TiltSpotlightCard
                              key={lesson.id}
                              glowColor="brass"
                              className="p-5 flex flex-col justify-between gap-4"
                            >
                              <div className="space-y-2.5">
                                <div className="flex items-center justify-between gap-2 text-[11px] font-mono">
                                  <div className="flex items-center gap-2 flex-wrap">
                                    <span className="text-[#4D5F57] dark:text-[#9FB0A8]">
                                      {lesson.totalSteps || 8} ciclos pedagógicos
                                    </span>
                                    {lesson.completed && (
                                      <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-[#379472]/15 text-[#1C4F3C] dark:text-[#49B58C] border border-[#379472]/35 font-bold">
                                        <CheckCircle2 className="h-3 w-3" />
                                        Concluída{lesson.bestScore != null ? ` • ${lesson.bestScore}%` : ''}
                                      </span>
                                    )}
                                  </div>
                                  <span className="inline-flex items-center gap-1 text-[#B87F1E] dark:text-[#E5A93C] font-bold shrink-0">
                                    <Clock className="h-3 w-3" />
                                    {lesson.estimatedDurationMin} min
                                  </span>
                                </div>

                                <h4 className="text-lg font-serif font-bold leading-snug">
                                  {lesson.title}
                                </h4>

                                <p className="text-xs text-[#4D5F57] dark:text-[#9FB0A8] line-clamp-2 leading-relaxed">
                                  {lesson.contextScenario}
                                </p>
                              </div>

                              <div className="pt-3.5 border-t border-[#DFD9CC]/70 dark:border-white/[0.07] flex items-center justify-between">
                                <span className="text-[11px] font-mono text-[#4D5F57] dark:text-[#9FB0A8] inline-flex items-center gap-1.5">
                                  <Sparkles className="h-3.5 w-3.5 text-[#E5A93C]" />
                                  Áudio Neural + FSRS
                                </span>

                                <button
                                  type="button"
                                  onClick={() => navigate(`/lessons/${lesson.id}`)}
                                  className={`inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl text-xs font-bold shadow-xs transition-colors cursor-pointer ${
                                    lesson.completed
                                      ? 'bg-[#13261F] hover:bg-[#1C382E] text-[#F4F5F0] border border-[#379472]/40'
                                      : 'bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B]'
                                  }`}
                                >
                                  <span>{lesson.completed ? 'Revisar Lição' : 'Iniciar Lição'}</span>
                                  {lesson.completed ? (
                                    <RotateCcw className="h-3 w-3" />
                                  ) : (
                                    <Play className="h-3 w-3 fill-current" />
                                  )}
                                </button>
                              </div>
                            </TiltSpotlightCard>
                          ))}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </CinemaReveal>
            );
          })}
        </div>
      )}
    </div>
  );
};
