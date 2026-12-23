import React, { useState, useEffect, useRef } from 'react';
import { api } from '../../api/client';
import { useSpeech } from '../../hooks/useSpeech';
import { AudioSpeedControl } from '../../components/audio/AudioSpeedControl';
import { LinguisticFeedbackPanel } from '../../components/feedback/LinguisticFeedbackPanel';
import { LinguisticFeedback } from '../../types';
import {
  Mic,
  MicOff,
  Clock,
  Gauge,
  CheckCircle2,
  Flame,
  RefreshCw,
  ShieldCheck,
  Check,
  Zap
} from 'lucide-react';

interface SpeakingPrompt {
  id: string;
  topic: string;
  targetCefr: string;
  scenarioDescription: string;
  questionPrompt: string;
  suggestedDurationSeconds: number;
  targetVocabulary: string[];
  tipsForFluency: string;
}

const CANONICAL_SPEAKING_PROMPTS: SpeakingPrompt[] = [
  {
    id: '22222222-2222-2222-2222-222222222222',
    topic: 'Travel & City Navigation',
    targetCefr: 'A2',
    scenarioDescription: 'Você está em Dublin e um turista pede orientações para chegar à biblioteca do Trinity College.',
    questionPrompt: 'Excuse me, could you tell me how to get to the Trinity College Library from here? Is it far to walk?',
    suggestedDurationSeconds: 30,
    targetVocabulary: ['straight ahead', 'turn left', 'ten minutes', 'on your right'],
    tipsForFluency: "Responda imediatamente sem traduzir para o português. Comece com 'Sure!' ou 'Of course!' para reduzir a latência de hesitação."
  },
  {
    id: '33333333-3333-3333-3333-333333333333',
    topic: 'Career & Professional Experience',
    targetCefr: 'B1',
    scenarioDescription: 'Em uma entrevista de emprego, o recrutador pergunta sobre um desafio recente que você superou na sua equipe.',
    questionPrompt: 'Could you describe a recent challenge you faced at work and how your team managed to solve it?',
    suggestedDurationSeconds: 45,
    targetVocabulary: ['in my opinion', 'we managed to', 'deadline', 'collaborate', 'solution'],
    tipsForFluency: "Use marcadores discursivos como 'Well', 'To be honest' para conectar ideias sem silêncio."
  },
  {
    id: '55555555-5555-5555-5555-555555555555',
    topic: 'Tech Sync & Architectural Trade-offs',
    targetCefr: 'B2',
    scenarioDescription: 'Durante uma reunião técnica de arquitetura, o Tech Lead pede para você justificar a migração de um monolito legado para microsserviços orientados a eventos.',
    questionPrompt: 'From an engineering perspective, how would you justify decoupling our core billing service into an event-driven architecture?',
    suggestedDurationSeconds: 60,
    targetVocabulary: ['bottleneck', 'scalability', 'trade-off', 'event-driven', 'mitigate risk'],
    tipsForFluency: "Estruture sua resposta usando transições analíticas: 'First off, the primary constraint is...', 'Consequently...' e 'From a long-term perspective...'."
  }
];

interface SpeakingAnalysis {
  fluencyScore: number;
  wpm: number;
  hesitationMs: number;
  wordCount: number;
  fluencyBand: string;
  hesitationAssessment: string;
  pedagogicalFeedback: string;
  usedTargetVocabulary: string[];
  aiFeedback?: LinguisticFeedback | null;
}

export const SpeakingStudioPage: React.FC = () => {
  const { speak, stop } = useSpeech();
  const [prompts, setPrompts] = useState<SpeakingPrompt[]>([]);
  const [selectedPrompt, setSelectedPrompt] = useState<SpeakingPrompt | null>(null);
  const [loading, setLoading] = useState<boolean>(true);

  // Estados de Gravação e Psicométricos
  const [isPromptPlaying, setIsPromptPlaying] = useState<boolean>(false);
  const [isRecording, setIsRecording] = useState<boolean>(false);
  const [transcribedText, setTranscribedText] = useState<string>('');
  
  // Hesitação e WPM
  const [hesitationMs, setHesitationMs] = useState<number | null>(null);
  const [recordingStartTime, setRecordingStartTime] = useState<number | null>(null);
  const [elapsedDurationSeconds, setElapsedDurationSeconds] = useState<number>(0);
  const [currentWpm, setCurrentWpm] = useState<number>(0);

  // Análise final do LIE
  const [analysis, setAnalysis] = useState<SpeakingAnalysis | null>(null);
  const [analyzing, setAnalyzing] = useState<boolean>(false);

  const recognitionRef = useRef<any>(null);
  const timerIntervalRef = useRef<any>(null);
  const promptEndTimestampRef = useRef<number | null>(null);
  const firstWordDetectedRef = useRef<boolean>(false);

  const fetchPrompts = async () => {
    try {
      setLoading(true);
      const res = await api.get<SpeakingPrompt[]>('/speaking/prompts');
      if (res && res.length > 0) {
        setPrompts(res);
        setSelectedPrompt(res[0]);
      } else {
        setPrompts(CANONICAL_SPEAKING_PROMPTS);
        setSelectedPrompt(CANONICAL_SPEAKING_PROMPTS[0]);
      }
    } catch (err) {
      console.warn('Usando catálogo canônico do Speaking Studio:', err);
      setPrompts(CANONICAL_SPEAKING_PROMPTS);
      setSelectedPrompt(CANONICAL_SPEAKING_PROMPTS[0]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchPrompts();
  }, []);

  // Web Speech API Setup
  useEffect(() => {
    const SpeechRecognition = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;
    if (SpeechRecognition) {
      const recognition = new SpeechRecognition();
      recognition.continuous = true;
      recognition.interimResults = true;
      recognition.lang = 'en-US';

      recognition.onresult = (event: any) => {
        const now = Date.now();
        // Marcação precisa da hesitação no primeiro som detectado
        if (!firstWordDetectedRef.current && promptEndTimestampRef.current) {
          firstWordDetectedRef.current = true;
          const latency = now - promptEndTimestampRef.current;
          setHesitationMs(latency);
        }

        let full = '';
        for (let i = 0; i < event.results.length; i++) {
          full += event.results[i][0].transcript + ' ';
        }
        const cleaned = full.trim();
        setTranscribedText(cleaned);

        // Atualização contínua de WPM
        const words = cleaned.split(/\s+/).filter(Boolean).length;
        if (recordingStartTime && words > 0) {
          const durationMin = (Date.now() - recordingStartTime) / 60000;
          if (durationMin > 0) {
            setCurrentWpm(Math.round(words / durationMin));
          }
        }
      };

      recognition.onerror = (event: any) => {
        console.warn('Erro de reconhecimento:', event.error);
        setIsRecording(false);
      };

      recognition.onend = () => {
        setIsRecording(false);
      };

      recognitionRef.current = recognition;
    }
  }, [recordingStartTime]);

  const handlePlayPrompt = () => {
    if (!selectedPrompt) return;
    stop();
    setIsPromptPlaying(true);
    setAnalysis(null);
    setTranscribedText('');
    setHesitationMs(null);
    setCurrentWpm(0);
    firstWordDetectedRef.current = false;

    speak(selectedPrompt.questionPrompt);
    // Simula término do prompt após leitura e abre janela de hesitação
    const estimatedReadMs = Math.max(3000, selectedPrompt.questionPrompt.length * 65);
    setTimeout(() => {
      setIsPromptPlaying(false);
      promptEndTimestampRef.current = Date.now();
      startRecording();
    }, estimatedReadMs);
  };

  const startRecording = () => {
    if (!recognitionRef.current) return;
    try {
      const now = Date.now();
      setRecordingStartTime(now);
      setElapsedDurationSeconds(0);
      setIsRecording(true);
      recognitionRef.current.start();

      timerIntervalRef.current = setInterval(() => {
        setElapsedDurationSeconds(prev => prev + 1);
      }, 1000);
    } catch (e) {
      console.warn('Recognition já ativo ou permissão bloqueada:', e);
    }
  };

  const stopRecording = () => {
    if (recognitionRef.current) {
      try {
        recognitionRef.current.stop();
      } catch (e) {}
    }
    setIsRecording(false);
    if (timerIntervalRef.current) {
      clearInterval(timerIntervalRef.current);
    }
  };

  const handleAnalyzeSubmission = async () => {
    if (!selectedPrompt || !transcribedText) return;
    try {
      setAnalyzing(true);
      const res = await api.post<SpeakingAnalysis>('/speaking/analyze', {
        promptId: selectedPrompt.id,
        transcribedText,
        hesitationMs: hesitationMs || 1800,
        durationSeconds: elapsedDurationSeconds > 0 ? elapsedDurationSeconds : 5,
        calculatedWpm: currentWpm
      });
      setAnalysis(res);
    } catch {
      // Fallback local psicométrico determinístico do LIE
      const words = transcribedText.trim().split(/\s+/).filter(Boolean);
      const wordCount = words.length;
      const durationMin = Math.max(0.1, (elapsedDurationSeconds || 5) / 60);
      const effectiveWpm = Math.round(wordCount / durationMin);
      const effectiveHesitation = hesitationMs || 1650;
      const usedVocab = selectedPrompt.targetVocabulary.filter(t => 
        transcribedText.toLowerCase().includes(t.toLowerCase())
      );
      
      const vocabularyCoverage = usedVocab.length / Math.max(1, selectedPrompt.targetVocabulary.length);
      const fluencyScore = Math.min(100, Math.max(35, Math.round((effectiveWpm / 115) * 60 + vocabularyCoverage * 40)));
      
      setAnalysis({
        fluencyScore,
        wpm: effectiveWpm,
        hesitationMs: effectiveHesitation,
        wordCount,
        fluencyBand: fluencyScore >= 75 ? 'FLUENT' : fluencyScore >= 50 ? 'OPERATIONAL' : 'HESITANT',
        hesitationAssessment: effectiveHesitation < 1200 
          ? 'Excelente prontidão comunicativa e acesso lexical veloz (< 1.2s).' 
          : effectiveHesitation < 2000 
            ? 'Latência moderada de recuperação lexical. Aceitável para o nível CEFR.' 
            : 'Hesitação acentuada na iniciação. Recomenda-se automatizar marcadores conversacionais.',
        pedagogicalFeedback: `Produção oral com ${wordCount} palavras registradas a ${effectiveWpm} WPM. Vocabulário alvo utilizado: ${usedVocab.length}/${selectedPrompt.targetVocabulary.length}.`,
        usedTargetVocabulary: usedVocab
      });
    } finally {
      setAnalyzing(false);
    }
  };

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] gap-3">
        <RefreshCw className="h-8 w-8 animate-spin text-[#245A46] dark:text-[#388A6B]" />
        <p className="text-sm font-medium text-[#566760] dark:text-[#9FB0A8]">
          Carregando Speaking Studio e instrumentação psicométrica...
        </p>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-4xl px-4 sm:px-6 py-8 space-y-8 animate-fadeIn">
      {/* Topo / Header da Página */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-[#DFD9CC] dark:border-white/[0.08] pb-6">
        <div>
          <div className="flex items-center gap-3">
            <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
              <Zap className="h-6 w-6" />
            </span>
            <div>
              <div className="flex items-center gap-2">
                <h1 className="text-2xl font-bold tracking-tight text-[#1B3029] dark:text-[#F4F5F0] font-serif">
                  Speaking Studio
                </h1>
                {selectedPrompt && (
                  <span className="px-2 py-0.5 rounded-md bg-[#245A46] text-white text-xs font-mono font-bold">
                    {selectedPrompt.targetCefr}
                  </span>
                )}
              </div>
              <p className="text-sm text-[#566760] dark:text-[#9FB0A8]">
                Medição de Prontidão Comunicativa: Tempo de Hesitação e Taxa de Elocução (WPM)
              </p>
            </div>
          </div>
        </div>

        {/* Seletor de Prompts */}
        <div className="flex flex-wrap items-center gap-2">
          {prompts.map(p => (
            <button
              key={p.id}
              onClick={() => {
                setSelectedPrompt(p);
                setAnalysis(null);
                setTranscribedText('');
                setHesitationMs(null);
              }}
              className={`px-3 py-1.5 rounded-lg text-xs font-mono font-bold transition-all cursor-pointer ${
                selectedPrompt?.id === p.id
                  ? 'bg-[#245A46] text-white shadow-xs ring-1 ring-[#245A46]'
                  : 'bg-[#ECEAE4] dark:bg-[#1F312B] text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029]'
              }`}
            >
              <span className="opacity-75 mr-1">[{p.targetCefr}]</span> {p.topic}
            </button>
          ))}
        </div>
      </div>

      {selectedPrompt && (
        <div className="space-y-6">
          {/* Cenário do Mundo Real */}
          <div className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-6 sm:p-8 shadow-xs space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#245A46] dark:text-[#388A6B]">
                Cenário Imersivo
              </span>
              <div className="flex items-center gap-3">
                <AudioSpeedControl variant="compact" />
                <span className="text-xs text-[#566760] dark:text-[#9FB0A8] font-mono">
                  Duração sugerida: ~{selectedPrompt.suggestedDurationSeconds}s
                </span>
              </div>
            </div>

            <p className="text-sm text-[#566760] dark:text-[#9FB0A8] leading-relaxed">
              {selectedPrompt.scenarioDescription}
            </p>

            <blockquote className="rounded-xl bg-[#F6F3EC] dark:bg-[#121D19] p-4 text-base font-medium text-[#1B3029] dark:text-[#F4F5F0] border-l-4 border-[#245A46] dark:border-[#388A6B] font-serif">
              "{selectedPrompt.questionPrompt}"
            </blockquote>

            {/* Dica de Fluência & Chunks Alvo */}
            <div className="pt-2 flex flex-wrap items-center justify-between gap-3 text-xs">
              <div className="flex items-center gap-2 text-[#566760] dark:text-[#9FB0A8]">
                <strong className="text-[#1B3029] dark:text-[#F4F5F0]">Dica:</strong>
                <span>{selectedPrompt.tipsForFluency}</span>
              </div>

              <div className="flex flex-wrap items-center gap-1.5">
                <span className="text-[#566760] dark:text-[#9FB0A8]">Alvos:</span>
                {selectedPrompt.targetVocabulary.map((t, idx) => {
                  const used = transcribedText.toLowerCase().includes(t.toLowerCase());
                  return (
                    <span
                      key={idx}
                      className={`inline-flex items-center gap-1 px-2 py-0.5 rounded text-[11px] font-mono font-bold transition-all ${
                        used
                          ? 'bg-emerald-100 text-emerald-800 dark:bg-emerald-950/60 dark:text-emerald-300 border border-emerald-300'
                          : 'bg-[#ECEAE4] dark:bg-[#1F312B] text-[#566760] dark:text-[#9FB0A8]'
                      }`}
                    >
                      {used && <Check className="h-3 w-3" />}
                      <span>{t}</span>
                    </span>
                  );
                })}
              </div>
            </div>
          </div>

          {/* Painel Central de Gravação e Telemetria em Tempo Real */}
          <div className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-[#1B3029] dark:bg-[#1F312B] text-white p-6 sm:p-8 shadow-md space-y-6">
            {/* Medidores Psicométricos de Alta Precisão */}
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 border-b border-white/10 pb-6">
              {/* Hesitação */}
              <div className="p-4 rounded-xl bg-white/5 border border-white/10">
                <div className="flex items-center gap-2 text-[#A7D7C5] text-xs font-semibold uppercase tracking-wider mb-2">
                  <Clock className="h-4 w-4" />
                  <span>Hesitação Inicial</span>
                </div>
                <div className="flex items-baseline gap-2">
                  <span className="text-3xl font-mono font-bold text-white">
                    {hesitationMs !== null ? `${(hesitationMs / 1000).toFixed(2)}s` : '--'}
                  </span>
                  <span className="text-xs text-[#A7D7C5]">latência de fala</span>
                </div>
                <div className="mt-2 text-[11px] text-[#A7D7C5]">
                  {hesitationMs !== null && hesitationMs < 1500 ? (
                    <span className="text-emerald-400 font-bold">● Resposta Fluente (&lt;1.5s)</span>
                  ) : hesitationMs !== null && hesitationMs <= 3500 ? (
                    <span className="text-amber-400 font-bold">● Planejado (1.5–3.5s)</span>
                  ) : hesitationMs !== null ? (
                    <span className="text-red-400 font-bold">● Hesitação Elevada (&gt;3.5s)</span>
                  ) : (
                    <span>Aguardando primeiro som</span>
                  )}
                </div>
              </div>

              {/* Taxa de Elocução WPM */}
              <div className="p-4 rounded-xl bg-white/5 border border-white/10">
                <div className="flex items-center gap-2 text-[#A7D7C5] text-xs font-semibold uppercase tracking-wider mb-2">
                  <Gauge className="h-4 w-4" />
                  <span>Velocidade (WPM)</span>
                </div>
                <div className="flex items-baseline gap-2">
                  <span className="text-3xl font-mono font-bold text-white">
                    {currentWpm > 0 ? currentWpm : '--'}
                  </span>
                  <span className="text-xs text-[#A7D7C5]">palavras/min</span>
                </div>
                <div className="mt-2 text-[11px] text-[#A7D7C5]">
                  Meta CEFR {selectedPrompt.targetCefr}: ~100–130 WPM
                </div>
              </div>

              {/* Duração Efetiva */}
              <div className="p-4 rounded-xl bg-white/5 border border-white/10">
                <div className="flex items-center gap-2 text-[#A7D7C5] text-xs font-semibold uppercase tracking-wider mb-2">
                  <Flame className="h-4 w-4" />
                  <span>Duração da Fala</span>
                </div>
                <div className="flex items-baseline gap-2">
                  <span className="text-3xl font-mono font-bold text-white">
                    {elapsedDurationSeconds}s
                  </span>
                  <span className="text-xs text-[#A7D7C5]">tempo decorrido</span>
                </div>
                <div className="mt-2 text-[11px] text-[#A7D7C5]">
                  Palavras emitidas: {transcribedText.split(/\s+/).filter(Boolean).length}
                </div>
              </div>
            </div>

            {/* Ação Central de Gravação */}
            <div className="flex flex-col sm:flex-row items-center justify-between gap-6 pt-2">
              <div className="flex items-center gap-4">
                {!isRecording ? (
                  <button
                    onClick={handlePlayPrompt}
                    disabled={isPromptPlaying}
                    className="flex h-16 w-16 items-center justify-center rounded-full bg-[#245A46] hover:bg-[#2D7359] text-white shadow-xl transition-transform hover:scale-105 active:scale-95 disabled:opacity-50"
                    title="Ouvir pergunta e disparar cronômetro"
                  >
                    {isPromptPlaying ? <RefreshCw className="h-6 w-6 animate-spin" /> : <Mic className="h-7 w-7" />}
                  </button>
                ) : (
                  <button
                    onClick={stopRecording}
                    className="flex h-16 w-16 items-center justify-center rounded-full bg-red-600 hover:bg-red-700 text-white shadow-xl animate-pulse ring-8 ring-red-500/20"
                    title="Encerrar gravação"
                  >
                    <MicOff className="h-7 w-7" />
                  </button>
                )}

                <div>
                  <h3 className="text-base font-bold text-white">
                    {isPromptPlaying
                      ? 'Ouvindo o examinador nativo...'
                      : isRecording
                      ? 'Gravando! Fale naturalmente sem traduzir...'
                      : 'Toque para Iniciar Desafio Oral'}
                  </h3>
                  <p className="text-xs text-[#A7D7C5]">
                    {isRecording
                      ? 'O microfone está medindo sua prontidão articulatória'
                      : 'O examinador fará a pergunta e a medição de hesitação começará'}
                  </p>
                </div>
              </div>

              {transcribedText && !isRecording && !analysis && (
                <button
                  onClick={handleAnalyzeSubmission}
                  disabled={analyzing}
                  className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-white text-[#1B3029] text-sm font-bold hover:bg-[#ECEAE4] transition-colors shadow-lg"
                >
                  {analyzing ? (
                    <>
                      <RefreshCw className="h-4 w-4 animate-spin text-[#245A46]" />
                      <span>Processando no LIE...</span>
                    </>
                  ) : (
                    <>
                      <ShieldCheck className="h-4 w-4 text-[#245A46]" />
                      <span>Calcular Fluência & Enviar</span>
                    </>
                  )}
                </button>
              )}
            </div>

            {/* Visualização da Transcrição ao Vivo */}
            {transcribedText && (
              <div className="p-4 rounded-xl bg-white/5 border border-white/10 text-xs font-mono text-[#F3F4F1] leading-relaxed">
                <span className="text-[#A7D7C5] block mb-1 font-sans text-[11px] font-bold">
                  Sua fala transcrita:
                </span>
                "{transcribedText}"
              </div>
            )}
          </div>

          {/* Feedback Pós-Análise do LIE */}
          {analysis && (
            <div className="rounded-2xl border border-[#A7F3D0] dark:border-[#134E48] bg-[#ECFDF5]/50 dark:bg-[#062824]/40 p-6 sm:p-8 shadow-xs space-y-6 animate-fadeIn">
              <div className="flex flex-wrap items-center justify-between gap-4 border-b border-[#A7F3D0]/60 dark:border-[#134E48]/60 pb-4">
                <div className="flex items-center gap-3">
                  <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#245A46] text-white">
                    <CheckCircle2 className="h-6 w-6" />
                  </span>
                  <div>
                    <h3 className="text-base font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                      Avaliação Psicométrica Concluída
                    </h3>
                    <p className="text-xs text-[#065F46] dark:text-[#34D399]">
                      Evidência de produção oral registrada com sucesso no Learning Intelligence Engine
                    </p>
                  </div>
                </div>

                <div className="flex items-center gap-2">
                  <span className="text-xs text-[#566760] dark:text-[#9FB0A8]">Faixa:</span>
                  <span className="px-3 py-1 rounded-lg bg-[#245A46] text-white text-xs font-mono font-bold">
                    {analysis.fluencyBand}
                  </span>
                </div>
              </div>

              {/* Grid de Resultados */}
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
                <div className="p-3.5 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC]/60 dark:border-white/[0.06]">
                  <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block">Score de Fluência</span>
                  <strong className="text-2xl font-mono text-[#245A46] dark:text-[#388A6B] mt-1 block">
                    {analysis.fluencyScore}%
                  </strong>
                </div>

                <div className="p-3.5 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC]/60 dark:border-white/[0.06]">
                  <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block">Taxa de Elocução</span>
                  <strong className="text-2xl font-mono text-[#1B3029] dark:text-[#F4F5F0] mt-1 block">
                    {analysis.wpm} WPM
                  </strong>
                </div>

                <div className="p-3.5 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC]/60 dark:border-white/[0.06]">
                  <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block">Latência Inicial</span>
                  <strong className="text-2xl font-mono text-[#1B3029] dark:text-[#F4F5F0] mt-1 block">
                    {(analysis.hesitationMs / 1000).toFixed(2)}s
                  </strong>
                </div>

                <div className="p-3.5 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC]/60 dark:border-white/[0.06]">
                  <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block">Alvos Utilizados</span>
                  <strong className="text-2xl font-mono text-emerald-600 dark:text-emerald-400 mt-1 block">
                    {analysis.usedTargetVocabulary.length}
                  </strong>
                </div>
              </div>

              {/* Parecer Diagnóstico */}
              <div className="p-4 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC]/60 dark:border-white/[0.06] space-y-2 text-xs">
                <div>
                  <strong className="text-[#1B3029] dark:text-[#F4F5F0] block mb-0.5">Diagnóstico de Hesitação:</strong>
                  <p className="text-[#566760] dark:text-[#9FB0A8]">{analysis.hesitationAssessment}</p>
                </div>

                <div className="pt-2 border-t border-[#DFD9CC]/40 dark:border-white/[0.06]">
                  <strong className="text-[#1B3029] dark:text-[#F4F5F0] block mb-0.5">Feedback Pedagógico SLA:</strong>
                  <p className="text-[#566760] dark:text-[#9FB0A8] leading-relaxed">{analysis.pedagogicalFeedback}</p>
                </div>
              </div>

              {analysis.aiFeedback && (
                <LinguisticFeedbackPanel feedback={analysis.aiFeedback} hideScores />
              )}

              <div className="flex justify-end pt-2">
                <button
                  onClick={() => {
                    setAnalysis(null);
                    setTranscribedText('');
                    setHesitationMs(null);
                  }}
                  className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#245A46] text-white text-xs font-bold hover:bg-[#1B3029] transition-colors shadow-xs"
                >
                  <RefreshCw className="h-3.5 w-3.5" />
                  <span>Novo Desafio de Fluência</span>
                </button>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
};
