import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../api/client';
import { useAuthStore } from '../../store/authStore';
import { 
  TrendingUp, 
  Brain, 
  Flame, 
  RefreshCw, 
  Award, 
  Calendar, 
  BookOpen, 
  Headphones, 
  Mic, 
  PenTool, 
  CheckCircle2, 
  Sparkles,
  ArrowUpRight,
  Layers,
  Lock,
  AlertCircle
} from 'lucide-react';

interface SkillDimension {
  skillName: string;
  scorePercentage: number;
  estimatedCefr: string;
  confidencePercentage: number;
  masteredCompetenciesCount: number;
}

interface SkillRadar {
  reading: SkillDimension;
  listening: SkillDimension;
  speaking: SkillDimension;
  writing: SkillDimension;
  grammar: SkillDimension;
  vocabulary: SkillDimension;
}

interface FsrsMetrics {
  totalCards: number;
  dueCardsToday: number;
  consolidatedCards: number;
  learningCards: number;
  averageStabilityDays: number;
  estimatedRetentionRate: number;
}

interface CompetenceMilestone {
  competenceId: string;
  title: string;
  skillCategory: string;
  milestoneType: string;
  achievedAt: string;
  description: string;
}

interface DailyConsistency {
  date: string;
  dayOfWeek: string;
  minutesStudied: number;
  goalMet: boolean;
}

interface ProgressOverview {
  studentProfileId: string;
  overallCefrLevel: string;
  currentStreakDays: number;
  longestStreakDays: number;
  todayStudiedMinutes: number;
  dailyGoalMinutes: number;
  skillsRadar: SkillRadar;
  fsrsMetrics: FsrsMetrics;
  recentMilestones: CompetenceMilestone[];
  last7DaysActivity: DailyConsistency[];
}

export const MyProgressPage: React.FC = () => {
  const { isAuthenticated } = useAuthStore();
  const [data, setData] = useState<ProgressOverview | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const fetchProgress = async () => {
    try {
      setLoading(true);
      setErrorMessage(null);
      const res = await api.get<ProgressOverview>('/progress/overview');
      if (res && res.skillsRadar) {
        setData(res);
      } else {
        setErrorMessage('Nenhum dado analítico encontrado para o perfil do estudante.');
      }
    } catch (err: any) {
      console.error('Falha ao obter dados analíticos reais de progresso:', err);
      const msg = err?.message || 'Não foi possível conectar ao servidor de inteligência pedagógica.';
      setErrorMessage(msg);
      setData(null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (isAuthenticated) {
      fetchProgress();
    } else {
      setLoading(false);
    }
  }, [isAuthenticated]);

  if (!isAuthenticated) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-20 text-center animate-fadeIn">
        <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-2xl bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B] mb-5">
          <Lock className="h-8 w-8" />
        </div>
        <h1 className="text-2xl font-bold font-serif text-[#1B3029] dark:text-[#F4F5F0] mb-2">
          Autenticação Necessária
        </h1>
        <p className="text-sm text-[#566760] dark:text-[#9FB0A8] max-w-md mx-auto mb-6">
          Para visualizar suas métricas de proficiência CEFR, histórico de revisões FSRS v4 e projeções do LIE, conecte-se à sua conta.
        </p>
        <Link
          to="/login"
          className="inline-flex items-center justify-center px-6 py-3 rounded-xl bg-[#245A46] text-white text-sm font-semibold hover:bg-[#1B3029] transition-colors shadow-sm"
        >
          Acessar minha conta
        </Link>
      </div>
    );
  }

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] gap-3">
        <RefreshCw className="h-8 w-8 animate-spin text-[#245A46] dark:text-[#388A6B]" />
        <p className="text-sm font-medium text-[#566760] dark:text-[#9FB0A8]">
          Calculando projeções determinísticas de proficiência...
        </p>
      </div>
    );
  }

  if (errorMessage || !data) {
    return (
      <div className="mx-auto max-w-xl px-4 py-16 text-center animate-fadeIn">
        <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-amber-500/10 text-amber-600 dark:text-amber-400 mb-4">
          <AlertCircle className="h-7 w-7" />
        </div>
        <h2 className="text-lg font-bold text-[#1B3029] dark:text-[#F4F5F0] font-serif mb-2">
          Não foi possível carregar os dados de progresso
        </h2>
        <p className="text-sm text-[#566760] dark:text-[#9FB0A8] mb-6">
          {errorMessage || 'Ocorreu um erro ao recuperar as métricas reais do estudante.'}
        </p>
        <button
          onClick={fetchProgress}
          className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#245A46] text-white text-sm font-medium hover:bg-[#1B3029] transition-colors"
        >
          <RefreshCw className="h-4 w-4" />
          <span>Tentar novamente</span>
        </button>
      </div>
    );
  }

  const { skillsRadar, fsrsMetrics, recentMilestones, last7DaysActivity } = data;

  // Cálculo dos pontos do Radar SVG Hexagonal (centro: 150, 150; raio: 110)
  const skillsList = [
    { key: 'reading', label: 'Reading', ...skillsRadar.reading, angle: 0 },
    { key: 'listening', label: 'Listening', ...skillsRadar.listening, angle: 60 },
    { key: 'speaking', label: 'Speaking', ...skillsRadar.speaking, angle: 120 },
    { key: 'writing', label: 'Writing', ...skillsRadar.writing, angle: 180 },
    { key: 'grammar', label: 'Grammar', ...skillsRadar.grammar, angle: 240 },
    { key: 'vocabulary', label: 'Vocabulary', ...skillsRadar.vocabulary, angle: 300 },
  ];

  const centerX = 150;
  const centerY = 150;
  const maxRadius = 110;

  const getCoordinates = (angleDeg: number, radius: number) => {
    const angleRad = ((angleDeg - 90) * Math.PI) / 180;
    return {
      x: centerX + radius * Math.cos(angleRad),
      y: centerY + radius * Math.sin(angleRad),
    };
  };

  const radarPolygonPoints = skillsList
    .map(s => {
      const radius = (Math.max(s.scorePercentage, 10) / 100) * maxRadius;
      const { x, y } = getCoordinates(s.angle, radius);
      return `${x},${y}`;
    })
    .join(' ');

  const getSkillIcon = (key: string) => {
    switch (key) {
      case 'reading': return BookOpen;
      case 'listening': return Headphones;
      case 'speaking': return Mic;
      case 'writing': return PenTool;
      case 'grammar': return Layers;
      default: return Brain;
    }
  };

  return (
    <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-8 space-y-8 animate-fadeIn">
      {/* Topo / Header da Página */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 border-b border-[#DFD9CC] dark:border-white/[0.08] pb-6">
        <div>
          <div className="flex items-center gap-3">
            <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
              <TrendingUp className="h-6 w-6" />
            </span>
            <div>
              <h1 className="text-2xl font-bold tracking-tight text-[#1B3029] dark:text-[#F4F5F0] font-serif">
                Painel Multidimensional de Evolução
              </h1>
              <p className="text-sm text-[#566760] dark:text-[#9FB0A8]">
                Projeção viva de proficiência segundo o LIE (Learning Intelligence Engine) e métricas do FSRS v4
              </p>
            </div>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <div className="flex items-center gap-2 px-3 py-1.5 rounded-lg bg-[#FEF3C7] dark:bg-[#33230A] border border-[#FDE68A] dark:border-[#523A12] text-[#92400E] dark:text-[#FBBF24] text-xs font-semibold">
            <Flame className="h-4 w-4 text-[#D97706]" />
            <span>Streak: {data.currentStreakDays} dias (Recorde: {data.longestStreakDays})</span>
          </div>

          <div className="flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#245A46] text-white text-xs font-mono font-bold shadow-xs">
            <span>CEFR {data.overallCefrLevel}</span>
          </div>
        </div>
      </div>

      {/* Grid Principal: Radar de Competências + Cartões Detalhados */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        {/* Lado Esquerdo: Gráfico Radar SVG (Oxford Scholar) */}
        <div className="lg:col-span-5 rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-6 shadow-xs flex flex-col items-center justify-between">
          <div className="w-full flex items-center justify-between mb-4">
            <h2 className="text-base font-bold text-[#1B3029] dark:text-[#F4F5F0] font-serif">
              Radar de Habilidades Desacopladas
            </h2>
            <span className="text-xs font-mono text-[#566760] dark:text-[#9FB0A8]">
              Escala 0–100%
            </span>
          </div>

          <div className="relative flex items-center justify-center my-4">
            <svg width="300" height="300" className="overflow-visible">
              {/* Círculos concêntricos de referência (25%, 50%, 75%, 100%) */}
              {[0.25, 0.5, 0.75, 1.0].map((level, idx) => (
                <circle
                  key={idx}
                  cx={centerX}
                  cy={centerY}
                  r={maxRadius * level}
                  fill="none"
                  stroke="currentColor"
                  strokeDasharray={level < 1 ? '3 3' : undefined}
                  className="text-[#E6E4DD] dark:text-[#273E36]"
                />
              ))}

              {/* Linhas dos eixos */}
              {skillsList.map((s, idx) => {
                const { x, y } = getCoordinates(s.angle, maxRadius);
                return (
                  <line
                    key={idx}
                    x1={centerX}
                    y1={centerY}
                    x2={x}
                    y2={y}
                    stroke="currentColor"
                    className="text-[#E6E4DD] dark:text-[#273E36]"
                  />
                );
              })}

              {/* Polígono preenchido do Radar */}
              <polygon
                points={radarPolygonPoints}
                className="fill-[#245A46]/20 dark:fill-[#2D7359]/30 stroke-[#245A46] dark:stroke-[#388A6B] stroke-2 transition-all duration-500"
              />

              {/* Vértices com pontos interativos */}
              {skillsList.map((s, idx) => {
                const radius = (Math.max(s.scorePercentage, 10) / 100) * maxRadius;
                const { x, y } = getCoordinates(s.angle, radius);
                return (
                  <circle
                    key={idx}
                    cx={x}
                    cy={y}
                    r="4"
                    className="fill-[#245A46] dark:fill-[#388A6B] stroke-white dark:stroke-[#16221E] stroke-2"
                  />
                );
              })}

              {/* Rótulos dos eixos */}
              {skillsList.map((s, idx) => {
                const { x, y } = getCoordinates(s.angle, maxRadius + 22);
                return (
                  <text
                    key={idx}
                    x={x}
                    y={y + 4}
                    textAnchor="middle"
                    className="text-[11px] font-bold fill-[#1B3029] dark:fill-[#F3F4F1] font-mono select-none"
                  >
                    {s.label} ({s.scorePercentage}%)
                  </text>
                );
              })}
            </svg>
          </div>

          <div className="w-full mt-4 p-3 rounded-xl bg-[#F6F3EC] dark:bg-[#121D19] border border-[#DFD9CC] dark:border-white/[0.08] text-center text-xs text-[#566760] dark:text-[#9FB0A8]">
            Medição sem atalhos: calculada diretamente de produções orais, escuta ativa e testes de associação direta.
          </div>
        </div>

        {/* Lado Direito: Cards de Detalhamento das 6 Habilidades */}
        <div className="lg:col-span-7 grid grid-cols-1 sm:grid-cols-2 gap-4">
          {skillsList.map(skill => {
            const Icon = getSkillIcon(skill.key);
            return (
              <div
                key={skill.key}
                className="rounded-xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-4 shadow-xs flex flex-col justify-between"
              >
                <div>
                  <div className="flex items-center justify-between mb-2">
                    <div className="flex items-center gap-2">
                      <span className="p-2 rounded-lg bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
                        <Icon className="h-4 w-4" />
                      </span>
                      <h3 className="text-sm font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                        {skill.skillName}
                      </h3>
                    </div>
                    <span className="px-2 py-0.5 rounded-md bg-[#ECEAE4] dark:bg-[#1F312B] text-xs font-mono font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                      {skill.estimatedCefr}
                    </span>
                  </div>

                  <div className="mt-3 flex items-baseline justify-between text-xs">
                    <span className="text-[#566760] dark:text-[#9FB0A8]">Domínio LIE:</span>
                    <strong className="text-base font-extrabold font-mono text-[#1B3029] dark:text-[#F4F5F0]">
                      {skill.scorePercentage}%
                    </strong>
                  </div>

                  <div className="mt-1.5 h-2 w-full rounded-full bg-[#E6E4DD] dark:bg-[#273E36] overflow-hidden">
                    <div
                      className="h-full rounded-full bg-[#245A46] dark:bg-[#388A6B] transition-all duration-500"
                      style={{ width: `${skill.scorePercentage}%` }}
                    />
                  </div>
                </div>

                <div className="mt-4 pt-3 border-t border-[#DFD9CC]/60 dark:border-white/[0.06] flex items-center justify-between text-xs text-[#566760] dark:text-[#9FB0A8]">
                  <span>Confiança: <strong className="font-mono text-[#1B3029] dark:text-[#F4F5F0]">{skill.confidencePercentage}%</strong></span>
                  <span>Dominadas: <strong className="font-mono text-[#1B3029] dark:text-[#F4F5F0]">{skill.masteredCompetenciesCount}</strong></span>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Seção 2: Memória de Longo Prazo FSRS v4 + Consistência Semanal */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        {/* Painel FSRS v4 */}
        <div className="lg:col-span-6 rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-6 shadow-xs space-y-5">
          <div className="flex items-center justify-between border-b border-[#DFD9CC] dark:border-white/[0.08] pb-4">
            <div className="flex items-center gap-2.5">
              <span className="p-2 rounded-lg bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
                <Brain className="h-5 w-5" />
              </span>
              <div>
                <h2 className="text-base font-bold text-[#1B3029] dark:text-[#F4F5F0] font-serif">
                  Memória & Retenção (FSRS v4)
                </h2>
                <p className="text-xs text-[#566760] dark:text-[#9FB0A8]">
                  Algoritmo matemático de repetição espaçada de 4ª geração
                </p>
              </div>
            </div>

            <Link
              to="/vocabulary"
              className="inline-flex items-center gap-1 text-xs font-semibold text-[#245A46] dark:text-[#388A6B] hover:underline"
            >
              <span>Revisar Deck</span>
              <ArrowUpRight className="h-3.5 w-3.5" />
            </Link>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
            <div className="p-3 rounded-xl bg-[#F6F3EC] dark:bg-[#121D19] border border-[#DFD9CC]/60 dark:border-white/[0.06]">
              <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block">Total de Itens</span>
              <strong className="text-xl font-mono text-[#1B3029] dark:text-[#F4F5F0] mt-1 block">
                {fsrsMetrics.totalCards}
              </strong>
            </div>

            <div className="p-3 rounded-xl bg-[#F6F3EC] dark:bg-[#121D19] border border-[#DFD9CC]/60 dark:border-white/[0.06]">
              <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block">Consolidados</span>
              <strong className="text-xl font-mono text-emerald-600 dark:text-emerald-400 mt-1 block">
                {fsrsMetrics.consolidatedCards}
              </strong>
            </div>

            <div className="p-3 rounded-xl bg-[#F6F3EC] dark:bg-[#121D19] border border-[#DFD9CC]/60 dark:border-white/[0.06]">
              <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block">Estabilidade Média</span>
              <strong className="text-xl font-mono text-[#1B3029] dark:text-[#F4F5F0] mt-1 block">
                {fsrsMetrics.averageStabilityDays}d
              </strong>
            </div>

            <div className="p-3 rounded-xl bg-[#F6F3EC] dark:bg-[#121D19] border border-[#DFD9CC]/60 dark:border-white/[0.06]">
              <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block">Retenção Estimada</span>
              <strong className="text-xl font-mono text-[#245A46] dark:text-[#388A6B] mt-1 block">
                {fsrsMetrics.estimatedRetentionRate}%
              </strong>
            </div>
          </div>

          {fsrsMetrics.totalCards === 0 ? (
            <div className="p-4 rounded-xl bg-[#F6F3EC] dark:bg-[#121D19] border border-[#DFD9CC]/60 dark:border-white/[0.06] text-center text-xs text-[#566760] dark:text-[#9FB0A8]">
              <p className="font-medium text-[#1B3029] dark:text-[#F4F5F0] mb-1">
                Deck FSRS ainda não inicializado
              </p>
              <p>
                Salve palavras e expressões durante as lições ou no English Adventures para iniciar suas revisões baseadas em retenção sináptica.
              </p>
            </div>
          ) : (
            <div className="p-4 rounded-xl bg-[#ECFDF5]/50 dark:bg-[#062824]/40 border border-[#A7F3D0] dark:border-[#134E48] flex items-center justify-between text-xs text-[#065F46] dark:text-[#34D399]">
              <div className="flex items-center gap-2">
                <CheckCircle2 className="h-4 w-4" />
                <span>Pendentes para revisão hoje: <strong>{fsrsMetrics.dueCardsToday} cartões</strong></span>
              </div>
              <Link
                to="/vocabulary"
                className="px-3 py-1.5 rounded-lg bg-[#245A46] text-white font-bold hover:bg-[#1B3029] transition-colors"
              >
                Praticar Agora
              </Link>
            </div>
          )}
        </div>

        {/* Consistência Semanal (Últimos 7 dias) */}
        <div className="lg:col-span-6 rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-6 shadow-xs space-y-5">
          <div className="flex items-center justify-between border-b border-[#DFD9CC] dark:border-white/[0.08] pb-4">
            <div className="flex items-center gap-2.5">
              <span className="p-2 rounded-lg bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
                <Calendar className="h-5 w-5" />
              </span>
              <div>
                <h2 className="text-base font-bold text-[#1B3029] dark:text-[#F4F5F0] font-serif">
                  Consistência dos Últimos 7 Dias
                </h2>
                <p className="text-xs text-[#566760] dark:text-[#9FB0A8]">
                  Meta diária estabelecida: {data.dailyGoalMinutes} minutos
                </p>
              </div>
            </div>

            <span className="text-xs font-mono font-bold text-[#245A46] dark:text-[#388A6B]">
              Hoje: {data.todayStudiedMinutes} min
            </span>
          </div>

          <div className="grid grid-cols-7 gap-2 pt-2">
            {last7DaysActivity.map((day, idx) => {
              const heightPercentage = Math.min(100, Math.round((day.minutesStudied / (data.dailyGoalMinutes || 30)) * 100));
              return (
                <div key={idx} className="flex flex-col items-center gap-2">
                  <span className="text-[11px] font-mono text-[#566760] dark:text-[#9FB0A8]">
                    {day.minutesStudied}m
                  </span>
                  <div className="h-24 w-full rounded-lg bg-[#F6F3EC] dark:bg-[#121D19] flex items-end p-1 border border-[#DFD9CC]/60 dark:border-white/[0.06]">
                    <div
                      className={`w-full rounded-md transition-all duration-500 ${
                        day.goalMet
                          ? 'bg-[#245A46] dark:bg-[#388A6B]'
                          : day.minutesStudied > 0
                          ? 'bg-[#D97706]'
                          : 'bg-transparent'
                      }`}
                      style={{ height: `${Math.max(heightPercentage, 8)}%` }}
                    />
                  </div>
                  <span className="text-xs font-semibold text-[#1B3029] dark:text-[#F4F5F0]">
                    {day.dayOfWeek}
                  </span>
                </div>
              );
            })}
          </div>

          <p className="text-xs text-center text-[#566760] dark:text-[#9FB0A8] pt-1">
            A consistência diária ativa o fenômeno de consolidação sináptica noturna comprovado pela SLA.
          </p>
        </div>
      </div>

      {/* Seção 3: Linha do Tempo e Conquistas CEFR */}
      <div className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-6 shadow-xs space-y-6">
        <div className="flex items-center gap-2.5 border-b border-[#DFD9CC] dark:border-white/[0.08] pb-4">
          <span className="p-2 rounded-lg bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
            <Award className="h-5 w-5" />
          </span>
          <div>
            <h2 className="text-base font-bold text-[#1B3029] dark:text-[#F4F5F0] font-serif">
              Linha do Tempo de Conquistas & Marcos CEFR
            </h2>
            <p className="text-xs text-[#566760] dark:text-[#9FB0A8]">
              Histórico auditável de validações do Learning Intelligence Engine
            </p>
          </div>
        </div>

        {recentMilestones.length === 0 ? (
          <div className="p-8 text-center rounded-xl bg-[#F6F3EC] dark:bg-[#121D19] border border-[#DFD9CC]/60 dark:border-white/[0.06]">
            <Award className="h-8 w-8 mx-auto text-[#566760] dark:text-[#9FB0A8] mb-2 opacity-50" />
            <p className="text-sm font-medium text-[#1B3029] dark:text-[#F4F5F0] mb-1">
              Nenhum marco pedagógico registrado ainda
            </p>
            <p className="text-xs text-[#566760] dark:text-[#9FB0A8] max-w-md mx-auto">
              Conforme você realiza exercícios, diálogos e sessões no English Adventures, suas conquistas canônicas e avanços CEFR serão registrados aqui.
            </p>
          </div>
        ) : (
          <div className="relative pl-6 space-y-6 before:absolute before:left-2 before:top-2 before:bottom-2 before:w-0.5 before:bg-[#E6E4DD] dark:before:bg-[#273E36]">
            {recentMilestones.map((milestone, idx) => (
              <div key={idx} className="relative flex items-start gap-4">
                <span className="absolute -left-6 mt-1 flex h-4 w-4 items-center justify-center rounded-full bg-[#245A46] dark:bg-[#388A6B] ring-4 ring-white dark:ring-[#16221E]">
                  <Sparkles className="h-2 w-2 text-white" />
                </span>

                <div className="flex-1 rounded-xl bg-[#F6F3EC] dark:bg-[#121D19] p-4 border border-[#DFD9CC]/60 dark:border-white/[0.06]">
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <div className="flex items-center gap-2">
                      <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#245A46] dark:text-[#388A6B]">
                        {milestone.milestoneType}
                      </span>
                      <h3 className="text-sm font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                        {milestone.title}
                      </h3>
                    </div>
                    <span className="text-xs font-mono text-[#566760] dark:text-[#9FB0A8]">
                      {new Date(milestone.achievedAt).toLocaleDateString('pt-BR')}
                    </span>
                  </div>
                  <p className="mt-1 text-xs text-[#566760] dark:text-[#9FB0A8]">
                    {milestone.description}
                  </p>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
