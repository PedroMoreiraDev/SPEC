import React, { useState, useEffect } from 'react';
import { api } from '../../api/client';
import { 
  AlertTriangle, 
  CheckCircle2, 
  RefreshCw, 
  Flame, 
  ShieldAlert, 
  ArrowRight, 
  X, 
  BookOpen, 
  Check, 
  Zap,
  Filter
} from 'lucide-react';

interface FossilPattern {
  id: string;
  errorCategory: string;
  subCategory: string;
  occurrenceCount: number;
  opportunityCount: number;
  errorRate: number;
  fossilized: boolean;
  consecutiveCorrectUses: number;
  resolved: boolean;
  firstDetectedAt: string;
  lastDetectedAt: string;
  resolvedAt?: string;
}

interface MistakeOccurrence {
  id: string;
  errorCategory: string;
  subCategory: string;
  originalSegment: string;
  suggestedSegment: string;
  contextPhrase: string;
  contextSource: string;
  createdAt: string;
}

interface FossilDrill {
  patternId: string;
  subCategory: string;
  errorCategory: string;
  sentenceWithGap: string;
  options: string[];
  correctAnswer: string;
  pedagogicalExplanation: string;
}

export const MyMistakesPage: React.FC = () => {
  const [patterns, setPatterns] = useState<FossilPattern[]>([]);
  const [recentMistakes, setRecentMistakes] = useState<MistakeOccurrence[]>([]);
  const [selectedCategory, setSelectedCategory] = useState<string>('ALL');
  const [onlyFossilized, setOnlyFossilized] = useState<boolean>(false);
  const [loading, setLoading] = useState<boolean>(true);
  const [activeTab, setActiveTab] = useState<'patterns' | 'recent'>('patterns');

  // Drill Modal State
  const [activeDrillPattern, setActiveDrillPattern] = useState<FossilPattern | null>(null);
  const [drill, setDrill] = useState<FossilDrill | null>(null);
  const [drillLoading, setDrillLoading] = useState<boolean>(false);
  const [selectedAnswer, setSelectedAnswer] = useState<string | null>(null);
  const [drillResult, setDrillResult] = useState<{
    correct: boolean;
    explanation: string;
    consecutiveCorrect: number;
    resolved: boolean;
  } | null>(null);
  const [submittingDrill, setSubmittingDrill] = useState<boolean>(false);

  const fetchData = async () => {
    try {
      setLoading(true);
      const [patternsRes, recentRes] = await Promise.all([
        api.get<FossilPattern[]>('/mistakes/patterns'),
        api.get<MistakeOccurrence[]>('/mistakes/recent'),
      ]);
      setPatterns(patternsRes || []);
      setRecentMistakes(recentRes || []);
    } catch (err) {
      console.error('Erro ao carregar dados do Laboratório de Erros Fósseis:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const openDrillModal = async (pattern: FossilPattern) => {
    setActiveDrillPattern(pattern);
    setSelectedAnswer(null);
    setDrillResult(null);
    setDrillLoading(true);
    try {
      const drillData = await api.get<FossilDrill>(`/mistakes/patterns/${pattern.id}/drill`);
      setDrill(drillData);
    } catch (err) {
      console.error('Erro ao gerar drill pedagógico:', err);
    } finally {
      setDrillLoading(false);
    }
  };

  const closeDrillModal = () => {
    setActiveDrillPattern(null);
    setDrill(null);
    setSelectedAnswer(null);
    setDrillResult(null);
  };

  const handlePracticeSubmit = async () => {
    if (!activeDrillPattern || !selectedAnswer || !drill) return;

    try {
      setSubmittingDrill(true);
      const isCorrect = selectedAnswer.trim().toLowerCase() === drill.correctAnswer.trim().toLowerCase();
      
      await api.post(`/mistakes/patterns/${activeDrillPattern.id}/practice`, {
        answer: selectedAnswer
      });

      const updatedConsecutive = isCorrect 
        ? activeDrillPattern.consecutiveCorrectUses + 1 
        : 0;
      const isResolved = updatedConsecutive >= 5;

      setDrillResult({
        correct: isCorrect,
        explanation: drill.pedagogicalExplanation,
        consecutiveCorrect: updatedConsecutive,
        resolved: isResolved
      });

      // Atualiza lista em background
      setPatterns(prev => prev.map(p => {
        if (p.id === activeDrillPattern.id) {
          return {
            ...p,
            consecutiveCorrectUses: updatedConsecutive,
            resolved: isResolved,
            fossilized: isResolved ? false : p.fossilized
          };
        }
        return p;
      }));

    } catch (err) {
      console.error('Erro ao enviar prática de drill:', err);
    } finally {
      setSubmittingDrill(false);
    }
  };

  // KPIs
  const totalPatterns = patterns.length;
  const activeFossils = patterns.filter(p => p.fossilized && !p.resolved).length;
  const resolvedFossils = patterns.filter(p => p.resolved).length;
  const avgErrorRate = totalPatterns > 0
    ? Math.round((patterns.reduce((acc, p) => acc + p.errorRate, 0) / totalPatterns) * 100)
    : 0;

  // Filtragem
  const filteredPatterns = patterns.filter(p => {
    if (onlyFossilized && (!p.fossilized || p.resolved)) return false;
    if (selectedCategory !== 'ALL' && p.errorCategory !== selectedCategory) return false;
    return true;
  });

  const categories = ['ALL', 'VERB_TENSE', 'PREPOSITION', 'L1_TRANSFER', 'WORD_ORDER', 'AGREEMENT', 'ARTICLES'];

  const getCategoryLabel = (cat: string) => {
    switch (cat) {
      case 'ALL': return 'Todas';
      case 'VERB_TENSE': return 'Tempos Verbais';
      case 'PREPOSITION': return 'Preposições';
      case 'L1_TRANSFER': return 'Interferência do Português (L1)';
      case 'WORD_ORDER': return 'Ordem das Palavras';
      case 'AGREEMENT': return 'Concordância';
      case 'ARTICLES': return 'Artigos';
      default: return cat;
    }
  };

  return (
    <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 py-8 space-y-8 animate-fadeIn">
      {/* Topo / Header da Página */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 border-b border-[#DFD9CC] dark:border-white/[0.08] pb-6">
        <div>
          <div className="flex items-center gap-3">
            <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
              <ShieldAlert className="h-6 w-6" />
            </span>
            <div>
              <h1 className="text-2xl font-bold tracking-tight text-[#1B3029] dark:text-[#F4F5F0] font-serif">
                Laboratório de Erros Fósseis
              </h1>
              <p className="text-sm text-[#566760] dark:text-[#9FB0A8]">
                Detecção inteligente de desvios recorrentes e desconstrução deliberada de vícios de L1 (SLA Noticing & Recasting)
              </p>
            </div>
          </div>
        </div>

        <button
          onClick={fetchData}
          disabled={loading}
          className="inline-flex items-center gap-2 px-3.5 py-2 rounded-lg text-sm font-medium border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 text-[#1B3029] dark:text-[#F4F5F0] hover:bg-[#ECEAE4] dark:hover:bg-[#1F312B] transition-colors shadow-xs"
        >
          <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} />
          <span>Atualizar Diagnóstico</span>
        </button>
      </div>

      {/* Grid de KPIs Analíticos */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="rounded-xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-5 shadow-xs">
          <div className="flex items-center justify-between text-[#566760] dark:text-[#9FB0A8] text-xs font-semibold uppercase tracking-wider">
            <span>Padrões Monitorados</span>
            <BookOpen className="h-4 w-4 text-[#245A46] dark:text-[#388A6B]" />
          </div>
          <div className="mt-3 flex items-baseline gap-2">
            <span className="text-3xl font-extrabold font-mono text-[#1B3029] dark:text-[#F4F5F0]">
              {totalPatterns}
            </span>
            <span className="text-xs text-[#566760] dark:text-[#9FB0A8]">estruturas no LIE</span>
          </div>
        </div>

        <div className="rounded-xl border border-[#FDE68A] dark:border-[#523A12] bg-[#FEF9C3]/50 dark:bg-[#231A08]/50 p-5 shadow-xs">
          <div className="flex items-center justify-between text-[#92400E] dark:text-[#FBBF24] text-xs font-semibold uppercase tracking-wider">
            <span>Fósseis Críticos Ativos</span>
            <Flame className="h-4 w-4 text-[#D97706]" />
          </div>
          <div className="mt-3 flex items-baseline gap-2">
            <span className="text-3xl font-extrabold font-mono text-[#B45309] dark:text-[#FBBF24]">
              {activeFossils}
            </span>
            <span className="text-xs text-[#92400E] dark:text-[#FBBF24]">≥3 desvios em 7 dias</span>
          </div>
        </div>

        <div className="rounded-xl border border-[#A7F3D0] dark:border-[#134E48] bg-[#ECFDF5]/50 dark:bg-[#062824]/50 p-5 shadow-xs">
          <div className="flex items-center justify-between text-[#065F46] dark:text-[#34D399] text-xs font-semibold uppercase tracking-wider">
            <span>Padrões Superados</span>
            <CheckCircle2 className="h-4 w-4 text-[#10B981]" />
          </div>
          <div className="mt-3 flex items-baseline gap-2">
            <span className="text-3xl font-extrabold font-mono text-[#065F46] dark:text-[#34D399]">
              {resolvedFossils}
            </span>
            <span className="text-xs text-[#065F46] dark:text-[#34D399]">5 acertos consecutivos</span>
          </div>
        </div>

        <div className="rounded-xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-5 shadow-xs">
          <div className="flex items-center justify-between text-[#566760] dark:text-[#9FB0A8] text-xs font-semibold uppercase tracking-wider">
            <span>Taxa Média de Desvio</span>
            <AlertTriangle className="h-4 w-4 text-[#D97706]" />
          </div>
          <div className="mt-3 flex items-baseline gap-2">
            <span className="text-3xl font-extrabold font-mono text-[#1B3029] dark:text-[#F4F5F0]">
              {avgErrorRate}%
            </span>
            <span className="text-xs text-[#566760] dark:text-[#9FB0A8]">em produções livres</span>
          </div>
        </div>
      </div>

      {/* Navegação entre Abas */}
      <div className="flex items-center gap-4 border-b border-[#DFD9CC] dark:border-white/[0.08]">
        <button
          onClick={() => setActiveTab('patterns')}
          className={`pb-3 text-sm font-semibold transition-colors border-b-2 flex items-center gap-2 ${
            activeTab === 'patterns'
              ? 'border-[#245A46] dark:border-[#388A6B] text-[#245A46] dark:text-[#388A6B]'
              : 'border-transparent text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-[#F3F4F1]'
          }`}
        >
          <span>Padrões Fósseis & Treinos</span>
          <span className="rounded-full bg-[#ECEAE4] dark:bg-[#1F312B] px-2 py-0.5 text-xs font-mono font-bold text-[#1B3029] dark:text-[#F4F5F0]">
            {filteredPatterns.length}
          </span>
        </button>

        <button
          onClick={() => setActiveTab('recent')}
          className={`pb-3 text-sm font-semibold transition-colors border-b-2 flex items-center gap-2 ${
            activeTab === 'recent'
              ? 'border-[#245A46] dark:border-[#388A6B] text-[#245A46] dark:text-[#388A6B]'
              : 'border-transparent text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-[#F3F4F1]'
          }`}
        >
          <span>Desvios Recentes em Contexto</span>
          <span className="rounded-full bg-[#ECEAE4] dark:bg-[#1F312B] px-2 py-0.5 text-xs font-mono font-bold text-[#1B3029] dark:text-[#F4F5F0]">
            {recentMistakes.length}
          </span>
        </button>
      </div>

      {/* Conteúdo da Aba 1: Padrões Fósseis */}
      {activeTab === 'patterns' && (
        <div className="space-y-6">
          {/* Barra de Filtros */}
          <div className="flex flex-wrap items-center justify-between gap-3 bg-[#F6F3EC] dark:bg-[#121D19] p-3 rounded-xl border border-[#DFD9CC] dark:border-white/[0.08]">
            <div className="flex flex-wrap items-center gap-1.5">
              <span className="text-xs font-semibold text-[#566760] dark:text-[#9FB0A8] mr-2 flex items-center gap-1">
                <Filter className="h-3.5 w-3.5" />
                Categoria:
              </span>
              {categories.map(cat => (
                <button
                  key={cat}
                  onClick={() => setSelectedCategory(cat)}
                  className={`px-3 py-1.5 rounded-lg text-xs font-medium transition-all ${
                    selectedCategory === cat
                      ? 'bg-[#245A46] dark:bg-[#2D7359] text-white font-semibold shadow-xs'
                      : 'bg-white dark:bg-[#0E1A15]/90 text-[#566760] dark:text-[#9FB0A8] border border-[#DFD9CC] dark:border-white/[0.08] hover:bg-[#ECEAE4] dark:hover:bg-[#1F312B]'
                  }`}
                >
                  {getCategoryLabel(cat)}
                </button>
              ))}
            </div>

            <label className="flex items-center gap-2 text-xs font-semibold text-[#1B3029] dark:text-[#F4F5F0] cursor-pointer">
              <input
                type="checkbox"
                checked={onlyFossilized}
                onChange={e => setOnlyFossilized(e.target.checked)}
                className="rounded border-[#DFD9CC] dark:border-white/[0.08] text-[#245A46] focus:ring-[#245A46]"
              />
              <span>Apenas Fósseis Críticos</span>
            </label>
          </div>

          {/* Lista de Cards de Padrões */}
          {loading ? (
            <div className="flex justify-center py-12">
              <RefreshCw className="h-8 w-8 animate-spin text-[#245A46] dark:text-[#388A6B]" />
            </div>
          ) : filteredPatterns.length === 0 ? (
            <div className="rounded-xl border border-dashed border-[#DFD9CC] dark:border-white/[0.08] p-12 text-center">
              <CheckCircle2 className="mx-auto h-12 w-12 text-[#245A46] dark:text-[#388A6B] opacity-60" />
              <h3 className="mt-4 text-base font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                Nenhum padrão fóssil encontrado neste filtro
              </h3>
              <p className="mt-1 text-sm text-[#566760] dark:text-[#9FB0A8]">
                Excelente trabalho! Você não possui desvios recorrentes ativos nesta categoria no momento.
              </p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {filteredPatterns.map(pattern => {
                const isFossil = pattern.fossilized && !pattern.resolved;
                const isResolved = pattern.resolved;

                return (
                  <div
                    key={pattern.id}
                    className={`rounded-xl border p-5 transition-all shadow-xs flex flex-col justify-between ${
                      isResolved
                        ? 'border-[#A7F3D0] dark:border-[#134E48] bg-[#ECFDF5]/30 dark:bg-[#062824]/20'
                        : isFossil
                        ? 'border-[#FDE68A] dark:border-[#523A12] bg-[#FEF9C3]/20 dark:bg-[#231A08]/20'
                        : 'border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90'
                    }`}
                  >
                    <div>
                      {/* Topo do Card */}
                      <div className="flex items-start justify-between gap-3">
                        <div>
                          <div className="flex items-center gap-2">
                            <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#245A46] dark:text-[#388A6B]">
                              {pattern.errorCategory}
                            </span>
                            {isFossil && (
                              <span className="inline-flex items-center gap-1 rounded-full bg-[#FEF3C7] dark:bg-[#33230A] px-2 py-0.5 text-[11px] font-bold text-[#92400E] dark:text-[#FBBF24] border border-[#FDE68A] dark:border-[#523A12]">
                                <Flame className="h-3 w-3" /> Fóssil Ativo
                              </span>
                            )}
                            {isResolved && (
                              <span className="inline-flex items-center gap-1 rounded-full bg-[#D1FAE5] dark:bg-[#064E3B] px-2 py-0.5 text-[11px] font-bold text-[#065F46] dark:text-[#34D399] border border-[#A7F3D0] dark:border-[#134E48]">
                                <Check className="h-3 w-3" /> Superado
                              </span>
                            )}
                          </div>
                          <h3 className="mt-1 text-base font-bold text-[#1B3029] dark:text-[#F4F5F0] font-mono">
                            {pattern.subCategory}
                          </h3>
                        </div>

                        <div className="text-right">
                          <span className="text-xs text-[#566760] dark:text-[#9FB0A8]">Taxa de Erro</span>
                          <p className="text-sm font-extrabold font-mono text-[#1B3029] dark:text-[#F4F5F0]">
                            {Math.round(pattern.errorRate * 100)}%
                          </p>
                        </div>
                      </div>

                      {/* Métricas e Detalhes */}
                      <div className="mt-4 grid grid-cols-2 gap-2 text-xs text-[#566760] dark:text-[#9FB0A8] bg-[#F6F3EC] dark:bg-[#121D19] p-2.5 rounded-lg border border-[#DFD9CC]/60 dark:border-white/[0.06]">
                        <div>
                          <span>Desvios Totais: </span>
                          <strong className="font-mono text-[#1B3029] dark:text-[#F4F5F0]">{pattern.occurrenceCount}</strong>
                        </div>
                        <div>
                          <span>Oportunidades: </span>
                          <strong className="font-mono text-[#1B3029] dark:text-[#F4F5F0]">{pattern.opportunityCount}</strong>
                        </div>
                      </div>

                      {/* Progresso de Resolução (5 etapas) */}
                      <div className="mt-4">
                        <div className="flex items-center justify-between text-xs mb-1.5">
                          <span className="font-medium text-[#566760] dark:text-[#9FB0A8]">
                            Progresso para Superação:
                          </span>
                          <span className="font-mono font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                            {Math.min(pattern.consecutiveCorrectUses, 5)} / 5 acertos
                          </span>
                        </div>
                        <div className="grid grid-cols-5 gap-1.5">
                          {[1, 2, 3, 4, 5].map(step => {
                            const reached = pattern.consecutiveCorrectUses >= step;
                            return (
                              <div
                                key={step}
                                className={`h-2 rounded-full transition-all ${
                                  reached
                                    ? 'bg-[#10B981]'
                                    : 'bg-[#E6E4DD] dark:bg-[#273E36]'
                                }`}
                              />
                            );
                          })}
                        </div>
                      </div>
                    </div>

                    {/* Botão de Ação */}
                    <div className="mt-5 pt-4 border-t border-[#DFD9CC] dark:border-white/[0.08] flex items-center justify-between">
                      <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8]">
                        {isResolved ? 'Fóssil desconstruído com sucesso' : 'Requer treino de desconstrução'}
                      </span>
                      <button
                        onClick={() => openDrillModal(pattern)}
                        className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-bold text-white bg-[#245A46] hover:bg-[#1B3029] dark:bg-[#2D7359] dark:hover:bg-[#388A6B] transition-colors shadow-xs"
                      >
                        <Zap className="h-3.5 w-3.5" />
                        <span>Treinar Agora (Drill)</span>
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      )}

      {/* Conteúdo da Aba 2: Desvios Recentes */}
      {activeTab === 'recent' && (
        <div className="space-y-4">
          {recentMistakes.length === 0 ? (
            <div className="rounded-xl border border-dashed border-[#DFD9CC] dark:border-white/[0.08] p-12 text-center">
              <CheckCircle2 className="mx-auto h-12 w-12 text-[#245A46] dark:text-[#388A6B] opacity-60" />
              <h3 className="mt-4 text-base font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                Nenhum desvio registrado recentemente
              </h3>
              <p className="mt-1 text-sm text-[#566760] dark:text-[#9FB0A8]">
                Suas conversas e produções livres recentes foram avaliadas com altíssima precisão.
              </p>
            </div>
          ) : (
            <div className="space-y-3">
              {recentMistakes.map(mistake => (
                <div
                  key={mistake.id}
                  className="rounded-xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-4 shadow-xs"
                >
                  <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[#DFD9CC]/60 dark:border-white/[0.06] pb-2 mb-3">
                    <div className="flex items-center gap-2">
                      <span className="rounded-md bg-[#ECEAE4] dark:bg-[#1F312B] px-2 py-0.5 text-xs font-mono font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                        {mistake.errorCategory}
                      </span>
                      <span className="text-xs text-[#566760] dark:text-[#9FB0A8]">
                        Origem: <strong className="text-[#1B3029] dark:text-[#F4F5F0]">{mistake.contextSource}</strong>
                      </span>
                    </div>
                    <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8]">
                      {new Date(mistake.createdAt).toLocaleDateString('pt-BR')} às {new Date(mistake.createdAt).toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' })}
                    </span>
                  </div>

                  <div className="space-y-2">
                    <p className="text-xs text-[#566760] dark:text-[#9FB0A8]">
                      Contexto avaliado:
                    </p>
                    <blockquote className="rounded-lg bg-[#F6F3EC] dark:bg-[#121D19] p-3 text-sm italic text-[#1B3029] dark:text-[#F4F5F0] border-l-4 border-[#245A46] dark:border-[#388A6B]">
                      "{mistake.contextPhrase}"
                    </blockquote>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 pt-2">
                      <div className="p-2.5 rounded-lg bg-red-50 dark:bg-red-950/30 border border-red-200 dark:border-red-900/40 text-xs">
                        <span className="font-semibold text-red-700 dark:text-red-400 block mb-0.5">Sua fala / escrita:</span>
                        <span className="line-through font-mono text-red-900 dark:text-red-300">{mistake.originalSegment}</span>
                      </div>

                      <div className="p-2.5 rounded-lg bg-emerald-50 dark:bg-emerald-950/30 border border-emerald-200 dark:border-emerald-900/40 text-xs">
                        <span className="font-semibold text-emerald-700 dark:text-emerald-400 block mb-0.5">Sugestão Natural (Recast):</span>
                        <span className="font-bold font-mono text-emerald-900 dark:text-emerald-300">{mistake.suggestedSegment}</span>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Modal / Micro-Laboratório de Treino Pedagógico (FossilDrill) */}
      {activeDrillPattern && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs animate-fadeIn">
          <div className="w-full max-w-lg rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 shadow-xl overflow-hidden animate-scaleUp">
            {/* Header do Modal */}
            <div className="flex items-center justify-between border-b border-[#DFD9CC] dark:border-white/[0.08] p-4 bg-[#F6F3EC] dark:bg-[#121D19]">
              <div className="flex items-center gap-2">
                <span className="flex h-8 w-8 items-center justify-center rounded-lg bg-[#245A46] dark:bg-[#2D7359] text-white">
                  <Zap className="h-4 w-4" />
                </span>
                <div>
                  <h3 className="text-sm font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                    Micro-Treino de Desconstrução Fóssil
                  </h3>
                  <span className="text-xs text-[#566760] dark:text-[#9FB0A8] font-mono">
                    {activeDrillPattern.subCategory}
                  </span>
                </div>
              </div>

              <button
                onClick={closeDrillModal}
                className="p-1 rounded-lg text-[#566760] dark:text-[#9FB0A8] hover:bg-[#ECEAE4] dark:hover:bg-[#1F312B] transition-colors"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            {/* Corpo do Modal */}
            <div className="p-6 space-y-6">
              {drillLoading ? (
                <div className="flex flex-col items-center justify-center py-12 gap-3">
                  <RefreshCw className="h-8 w-8 animate-spin text-[#245A46] dark:text-[#388A6B]" />
                  <p className="text-sm text-[#566760] dark:text-[#9FB0A8]">
                    Preparando exercício contextual de desconstrução...
                  </p>
                </div>
              ) : drill ? (
                <div className="space-y-5">
                  {/* Explicação Teórica Concisa */}
                  <div className="p-3.5 rounded-xl bg-[#F6F3EC] dark:bg-[#121D19] border border-[#DFD9CC] dark:border-white/[0.08] text-xs text-[#566760] dark:text-[#9FB0A8] leading-relaxed">
                    <strong className="text-[#1B3029] dark:text-[#F4F5F0] block mb-1">
                      Atenção ao Padrão Pedagógico:
                    </strong>
                    {drill.pedagogicalExplanation}
                  </div>

                  {/* Frase com Lacuna */}
                  <div className="p-5 rounded-xl bg-white dark:bg-[#1A2823] border-2 border-dashed border-[#245A46]/40 dark:border-[#388A6B]/40 text-center">
                    <span className="text-xs font-semibold text-[#245A46] dark:text-[#388A6B] uppercase tracking-wider block mb-2">
                      Complete com a estrutura natural:
                    </span>
                    <p className="text-lg font-medium text-[#1B3029] dark:text-[#F4F5F0] font-serif">
                      {drill.sentenceWithGap}
                    </p>
                  </div>

                  {/* Opções de Múltipla Escolha */}
                  <div className="space-y-2">
                    <label className="text-xs font-semibold text-[#566760] dark:text-[#9FB0A8]">
                      Escolha a opção correta:
                    </label>
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                      {drill.options.map((opt, idx) => {
                        const isSelected = selectedAnswer === opt;
                        return (
                          <button
                            key={idx}
                            onClick={() => !drillResult && setSelectedAnswer(opt)}
                            disabled={drillResult !== null}
                            className={`p-3 rounded-lg text-sm font-mono font-medium transition-all text-left border flex items-center justify-between ${
                              isSelected
                                ? 'border-[#245A46] dark:border-[#388A6B] bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#1B3029] dark:text-[#F4F5F0] font-bold ring-2 ring-[#245A46]/20'
                                : 'border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 text-[#1B3029] dark:text-[#F4F5F0] hover:bg-[#ECEAE4] dark:hover:bg-[#1F312B]'
                            }`}
                          >
                            <span>{opt}</span>
                            {isSelected && <Check className="h-4 w-4 text-[#245A46] dark:text-[#388A6B]" />}
                          </button>
                        );
                      })}
                    </div>
                  </div>

                  {/* Feedback Pós-Submissão */}
                  {drillResult && (
                    <div
                      className={`p-4 rounded-xl border text-sm animate-fadeIn ${
                        drillResult.correct
                          ? 'border-emerald-200 dark:border-emerald-900 bg-emerald-50 dark:bg-emerald-950/40 text-emerald-900 dark:text-emerald-200'
                          : 'border-red-200 dark:border-red-900 bg-red-50 dark:bg-red-950/40 text-red-900 dark:text-red-200'
                      }`}
                    >
                      <div className="flex items-center gap-2 font-bold mb-1">
                        {drillResult.correct ? (
                          <>
                            <CheckCircle2 className="h-5 w-5 text-emerald-600 dark:text-emerald-400" />
                            <span>Excelente! Resposta correta!</span>
                          </>
                        ) : (
                          <>
                            <AlertTriangle className="h-5 w-5 text-red-600 dark:text-red-400" />
                            <span>Desvio identificado. A resposta correta é: "{drill.correctAnswer}"</span>
                          </>
                        )}
                      </div>
                      <p className="text-xs mt-1 leading-relaxed opacity-90">
                        {drillResult.explanation}
                      </p>
                      <div className="mt-3 pt-2 border-t border-current/10 flex items-center justify-between text-xs">
                        <span>Progresso consecutivo:</span>
                        <strong className="font-mono">
                          {drillResult.consecutiveCorrect} / 5 acertos {drillResult.resolved ? '(Fóssil Superado!)' : ''}
                        </strong>
                      </div>
                    </div>
                  )}
                </div>
              ) : (
                <p className="text-center text-sm text-red-500 py-6">
                  Não foi possível carregar os dados deste exercício. Tente novamente.
                </p>
              )}
            </div>

            {/* Footer do Modal */}
            <div className="border-t border-[#DFD9CC] dark:border-white/[0.08] p-4 bg-[#F6F3EC] dark:bg-[#121D19] flex items-center justify-end gap-3">
              <button
                onClick={closeDrillModal}
                className="px-4 py-2 rounded-lg text-sm font-medium border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 text-[#1B3029] dark:text-[#F4F5F0] hover:bg-[#ECEAE4] dark:hover:bg-[#1F312B] transition-colors"
              >
                {drillResult ? 'Fechar' : 'Cancelar'}
              </button>

              {!drillResult ? (
                <button
                  onClick={handlePracticeSubmit}
                  disabled={!selectedAnswer || submittingDrill}
                  className="inline-flex items-center gap-2 px-5 py-2 rounded-lg text-sm font-bold text-white bg-[#245A46] hover:bg-[#1B3029] dark:bg-[#2D7359] dark:hover:bg-[#388A6B] disabled:opacity-50 transition-colors shadow-xs"
                >
                  {submittingDrill ? (
                    <>
                      <RefreshCw className="h-4 w-4 animate-spin" />
                      <span>Validando...</span>
                    </>
                  ) : (
                    <>
                      <span>Confirmar Resposta</span>
                      <ArrowRight className="h-4 w-4" />
                    </>
                  )}
                </button>
              ) : (
                <button
                  onClick={() => openDrillModal(activeDrillPattern)}
                  className="inline-flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-bold text-white bg-[#245A46] hover:bg-[#1B3029] dark:bg-[#2D7359] dark:hover:bg-[#388A6B] transition-colors shadow-xs"
                >
                  <RefreshCw className="h-4 w-4" />
                  <span>Novo Exercício</span>
                </button>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
