import React, { useState, useEffect } from 'react';
import { api } from '../../api/client';
import { useSpeech } from '../../hooks/useSpeech';
import { AudioSpeedControl } from '../../components/audio/AudioSpeedControl';
import {
  Award,
  ShieldCheck,
  AlertTriangle,
  Clock,
  ArrowRight,
  RotateCcw,
  RefreshCw,
  Volume2,
  VolumeX,
  Check,
  Printer
} from 'lucide-react';

interface AssessmentQuestion {
  questionId: string;
  sectionType: string;
  promptText: string;
  audioPromptText: string | null;
  options: string[];
  correctOptionIndex: number;
  competenceKey: string;
}

interface MilestoneAssessment {
  id: string;
  targetCefr: string;
  title: string;
  description: string;
  timeLimitMinutes: number;
  passingScorePercentage: number;
  totalQuestions: number;
  questions: AssessmentQuestion[];
}

interface Certificate {
  certificateId: string;
  verificationCode: string;
  studentName: string;
  targetCefr: string;
  title: string;
  issuedAt: string;
  overallScore: number;
  passed: boolean;
  sectionScores: Record<string, number>;
  pedagogicalVerdict: string;
}

export const MilestoneAssessmentsPage: React.FC = () => {
  const [assessments, setAssessments] = useState<MilestoneAssessment[]>([]);
  const [selectedAssessment, setSelectedAssessment] = useState<MilestoneAssessment | null>(null);
  const [loading, setLoading] = useState<boolean>(true);

  // Estados do Exame em Andamento
  const [isExamActive, setIsExamActive] = useState<boolean>(false);
  const [currentQuestionIdx, setCurrentQuestionIdx] = useState<number>(0);
  const [userAnswers, setUserAnswers] = useState<Record<string, number>>({});
  const [timeRemainingSeconds, setTimeRemainingSeconds] = useState<number>(0);
  const [submitting, setSubmitting] = useState<boolean>(false);

  // Certificado Emitido
  const [certificate, setCertificate] = useState<Certificate | null>(null);

  const { speak, stop: stopSpeech, isSpeaking } = useSpeech();

  const fetchAssessments = async () => {
    try {
      setLoading(true);
      const res = await api.get<MilestoneAssessment[]>('/assessments');
      setAssessments(res || []);
    } catch (err) {
      console.error('Erro ao carregar exames de marcos CEFR:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAssessments();
  }, []);

  // Cronômetro regressivo da prova
  useEffect(() => {
    let timer: any = null;
    if (isExamActive && timeRemainingSeconds > 0 && !certificate) {
      timer = setInterval(() => {
        setTimeRemainingSeconds(prev => {
          if (prev <= 1) {
            clearInterval(timer);
            handleSubmitExam();
            return 0;
          }
          return prev - 1;
        });
      }, 1000);
    }
    return () => clearInterval(timer);
  }, [isExamActive, timeRemainingSeconds, certificate]);

  const startExam = (exam: MilestoneAssessment) => {
    setSelectedAssessment(exam);
    setIsExamActive(true);
    setCurrentQuestionIdx(0);
    setUserAnswers({});
    setCertificate(null);
    setTimeRemainingSeconds(exam.timeLimitMinutes * 60);
  };

  const handleSelectOption = (questionId: string, optionIdx: number) => {
    setUserAnswers(prev => ({
      ...prev,
      [questionId]: optionIdx
    }));
  };

  const handleSubmitExam = async () => {
    if (!selectedAssessment) return;
    try {
      setSubmitting(true);
      const res = await api.post<Certificate>(`/assessments/${selectedAssessment.id}/submit`, {
        assessmentId: selectedAssessment.id,
        answers: userAnswers,
        timeSpentSeconds: selectedAssessment.timeLimitMinutes * 60 - timeRemainingSeconds
      });
      setCertificate(res);
      setIsExamActive(false);
    } catch (err) {
      console.error('Erro ao submeter exame oficial:', err);
    } finally {
      setSubmitting(false);
    }
  };

  const playAudio = (text: string) => {
    if (isSpeaking) {
      stopSpeech();
    } else {
      speak(text);
    }
  };

  const formatTime = (totalSec: number) => {
    const mins = Math.floor(totalSec / 60);
    const secs = totalSec % 60;
    return `${mins}:${secs < 10 ? '0' : ''}${secs}`;
  };

  const handlePrint = () => {
    window.print();
  };

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] gap-3">
        <RefreshCw className="h-8 w-8 animate-spin text-[#245A46] dark:text-[#388A6B]" />
        <p className="text-sm font-medium text-[#566760] dark:text-[#9FB0A8]">
          Carregando bancas examinadoras e exames oficiais de marcos CEFR...
        </p>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-4xl px-4 sm:px-6 py-8 space-y-8 animate-fadeIn">
      {/* Header da Tela */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-[#DFD9CC] dark:border-white/[0.08] pb-6">
        <div>
          <div className="flex items-center gap-3">
            <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
              <Award className="h-6 w-6" />
            </span>
            <div>
              <div className="flex items-center gap-2">
                <h1 className="text-2xl font-bold tracking-tight text-[#1B3029] dark:text-[#F4F5F0] font-serif">
                  Milestone Assessments
                </h1>
                <span className="px-2 py-0.5 rounded-md bg-[#245A46] text-white text-xs font-mono font-bold">
                  CEFR Certification
                </span>
              </div>
              <p className="text-sm text-[#566760] dark:text-[#9FB0A8]">
                Provas formais e auditadas de conclusão de subnível CEFR com emissão de Certificado Oficial
              </p>
            </div>
          </div>
        </div>

        <div className="flex items-center gap-2">
          <div className="flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#ECEAE4] dark:bg-[#1F312B] text-xs font-mono font-bold text-[#245A46] dark:text-[#388A6B]">
            <ShieldCheck className="h-4 w-4" />
            <span>Auditado pelo LIE</span>
          </div>
        </div>
      </div>

      {/* Visão 1: Catálogo de Exames Oficiais */}
      {!isExamActive && !certificate && (
        <div className="space-y-6">
          <div className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-6 shadow-xs">
            <h2 className="text-base font-bold text-[#1B3029] dark:text-[#F4F5F0] font-serif mb-1">
              Diretrizes de Acreditação e Certificação Acadêmica
            </h2>
            <p className="text-xs text-[#566760] dark:text-[#9FB0A8] leading-relaxed">
              Os exames de marco avaliam 4 macro-competências simultaneamente: Listening, Reading, Grammar e Pragmatics. Para outorga do certificado oficial e atualização do nível CEFR no perfil, é exigido rendimento global igual ou superior a 70% sem nenhuma competência individual inferior a 50%.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            {assessments.map(exam => (
              <div
                key={exam.id}
                className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-6 shadow-xs flex flex-col justify-between space-y-6 hover:border-[#245A46] transition-all"
              >
                <div className="space-y-3">
                  <div className="flex items-center justify-between">
                    <span className="px-2.5 py-1 rounded-lg bg-[#245A46] text-white text-xs font-mono font-bold">
                      CEFR {exam.targetCefr}
                    </span>
                    <span className="text-xs font-mono text-[#566760] dark:text-[#9FB0A8]">
                      {exam.timeLimitMinutes} min
                    </span>
                  </div>

                  <h3 className="text-lg font-bold text-[#1B3029] dark:text-[#F4F5F0] font-serif">
                    {exam.title}
                  </h3>

                  <p className="text-xs text-[#566760] dark:text-[#9FB0A8] leading-relaxed">
                    {exam.description}
                  </p>

                  <div className="pt-2 border-t border-[#DFD9CC]/60 dark:border-white/[0.06] text-[11px] font-mono text-[#566760] dark:text-[#9FB0A8] space-y-1">
                    <div>• {exam.totalQuestions} Questões Padronizadas</div>
                    <div>• 4 Competências Desacopladas</div>
                    <div>• Nota de Corte: {exam.passingScorePercentage}%</div>
                  </div>
                </div>

                <button
                  onClick={() => startExam(exam)}
                  className="w-full inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl bg-[#245A46] hover:bg-[#1B3029] text-white text-xs font-bold transition-all shadow-xs"
                >
                  <span>Iniciar Exame Oficial</span>
                  <ArrowRight className="h-4 w-4" />
                </button>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Visão 2: Ambiente de Prova (Exam Room) */}
      {isExamActive && selectedAssessment && (
        <div className="space-y-6">
          {/* Barra de Status do Exame */}
          <div className="flex items-center justify-between p-4 rounded-xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 text-xs font-mono">
            <div className="flex items-center gap-2">
              <span className="font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                {selectedAssessment.title}
              </span>
              <span className="px-2 py-0.5 rounded bg-[#ECEAE4] dark:bg-[#1F312B] text-[#245A46] dark:text-[#388A6B]">
                Questão {currentQuestionIdx + 1} de {selectedAssessment.questions.length}
              </span>
            </div>

            <div className="flex items-center gap-2">
              <Clock className="h-4 w-4 text-[#245A46] dark:text-[#388A6B]" />
              <span className={`font-bold ${timeRemainingSeconds < 300 ? 'text-red-500 animate-pulse' : 'text-[#1B3029] dark:text-[#F4F5F0]'}`}>
                {formatTime(timeRemainingSeconds)}
              </span>
            </div>
          </div>

          {/* Card da Questão */}
          {selectedAssessment.questions[currentQuestionIdx] && (() => {
            const q = selectedAssessment.questions[currentQuestionIdx];

            return (
              <div className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-6 sm:p-8 shadow-xs space-y-6">
                <div className="flex items-center justify-between border-b border-[#DFD9CC]/60 dark:border-white/[0.06] pb-3">
                  <span className="px-2.5 py-0.5 rounded-md text-xs font-mono font-bold bg-[#ECEAE4] dark:bg-[#1F312B] text-[#245A46] dark:text-[#388A6B]">
                    Seção: {q.sectionType}
                  </span>

                  {q.audioPromptText && (
                    <div className="flex items-center gap-2">
                      <AudioSpeedControl variant="compact" />
                      <button
                        onClick={() => playAudio(q.audioPromptText!)}
                        className={`inline-flex items-center gap-1.5 px-3 py-1 rounded-lg text-xs font-semibold border transition-all cursor-pointer ${
                          isSpeaking
                            ? 'border-emerald-500 bg-emerald-50 text-emerald-600 dark:bg-emerald-950/40'
                            : 'border-[#DFD9CC] dark:border-white/[0.08] text-[#1B3029] dark:text-[#F4F5F0] hover:bg-[#ECEAE4]'
                        }`}
                      >
                        {isSpeaking ? <VolumeX className="h-3.5 w-3.5" /> : <Volume2 className="h-3.5 w-3.5" />}
                        <span>{isSpeaking ? 'Pausar Áudio' : 'Ouvir Áudio Oficial'}</span>
                      </button>
                    </div>
                  )}
                </div>

                <h3 className="text-base sm:text-lg font-bold text-[#1B3029] dark:text-[#F4F5F0] font-serif leading-snug">
                  {q.promptText}
                </h3>

                {/* Alternativas */}
                <div className="grid grid-cols-1 gap-3">
                  {q.options.map((option, optIdx) => {
                    const isSelected = userAnswers[q.questionId] === optIdx;
                    return (
                      <button
                        key={optIdx}
                        onClick={() => handleSelectOption(q.questionId, optIdx)}
                        className={`p-4 rounded-xl border text-left text-sm transition-all flex items-center justify-between ${
                          isSelected
                            ? 'border-[#245A46] dark:border-[#388A6B] bg-[#245A46]/10 dark:bg-[#2D7359]/20 font-bold text-[#1B3029] dark:text-[#F4F5F0]'
                            : 'border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 text-[#566760] dark:text-[#9FB0A8] hover:bg-[#F6F3EC]'
                        }`}
                      >
                        <div className="flex items-center gap-3">
                          <span className={`flex h-6 w-6 items-center justify-center rounded-full text-xs font-mono font-bold ${isSelected ? 'bg-[#245A46] text-white' : 'bg-[#ECEAE4] dark:bg-[#1F312B] text-[#566760]'}`}>
                            {String.fromCharCode(65 + optIdx)}
                          </span>
                          <span>{option}</span>
                        </div>
                        {isSelected && <Check className="h-4 w-4 text-[#245A46] dark:text-[#388A6B]" />}
                      </button>
                    );
                  })}
                </div>

                {/* Controles de Navegação */}
                <div className="flex items-center justify-between pt-4 border-t border-[#DFD9CC]/60 dark:border-white/[0.06]">
                  <button
                    disabled={currentQuestionIdx === 0}
                    onClick={() => setCurrentQuestionIdx(prev => prev - 1)}
                    className="px-4 py-2 rounded-lg border border-[#DFD9CC] dark:border-white/[0.08] text-xs font-semibold text-[#566760] disabled:opacity-40"
                  >
                    Anterior
                  </button>

                  {currentQuestionIdx < selectedAssessment.questions.length - 1 ? (
                    <button
                      onClick={() => setCurrentQuestionIdx(prev => prev + 1)}
                      className="px-5 py-2 rounded-lg bg-[#245A46] text-white text-xs font-bold hover:bg-[#1B3029]"
                    >
                      Próxima Questão
                    </button>
                  ) : (
                    <button
                      onClick={handleSubmitExam}
                      disabled={submitting || Object.keys(userAnswers).length === 0}
                      className="px-6 py-2.5 rounded-xl bg-emerald-700 hover:bg-emerald-800 text-white text-xs font-bold transition-all shadow-xs"
                    >
                      {submitting ? 'Auditando Respostas...' : 'Finalizar e Submeter Prova'}
                    </button>
                  )}
                </div>
              </div>
            );
          })()}
        </div>
      )}

      {/* Visão 3: Certificado Oficial de Proficiência (Digital Diploma) */}
      {certificate && (
        <div className="space-y-6 animate-fadeIn">
          {certificate.passed ? (
            /* Diploma Oficial Estilo Oxford Scholar Noir */
            <div className="relative rounded-3xl border-4 border-[#245A46] bg-[#FDFBF7] dark:bg-[#121A17] p-8 sm:p-12 text-center shadow-xl space-y-8 overflow-hidden">
              {/* Moldura Interna Clássica */}
              <div className="absolute inset-3 border border-[#245A46]/30 dark:border-[#388A6B]/30 rounded-2xl pointer-events-none" />

              {/* Brasão / Cabeçalho */}
              <div className="space-y-2">
                <span className="flex h-14 w-14 mx-auto items-center justify-center rounded-2xl bg-[#245A46] text-white font-mono text-xl font-bold shadow-md">
                  S
                </span>
                <span className="text-[11px] font-mono tracking-widest uppercase text-[#245A46] dark:text-[#388A6B] font-bold block">
                  SPEC Institute for Applied Language Acquisition
                </span>
                <h2 className="text-2xl sm:text-3xl font-bold tracking-tight text-[#1B3029] dark:text-[#F4F5F0] font-serif uppercase">
                  Certificate of Demonstrated Proficiency
                </h2>
                <p className="text-xs text-[#566760] dark:text-[#9FB0A8] italic font-serif">
                  Common European Framework of Reference for Languages (CEFR)
                </p>
              </div>

              {/* Corpo do Diploma */}
              <div className="space-y-4 max-w-xl mx-auto py-2">
                <p className="text-xs text-[#566760] dark:text-[#9FB0A8] uppercase tracking-wider font-mono">
                  This is to formally certify that
                </p>
                <h3 className="text-2xl sm:text-3xl font-bold text-[#1B3029] dark:text-[#F4F5F0] font-serif border-b border-[#245A46]/30 pb-2">
                  {certificate.studentName}
                </h3>
                <p className="text-sm text-[#1B3029] dark:text-[#F4F5F0] font-serif leading-relaxed">
                  has successfully passed the comprehensive milestone examination and demonstrated certified communicative competence in level
                </p>
                <div className="inline-block px-6 py-2 rounded-xl bg-[#245A46] text-white font-mono text-lg font-bold shadow-xs">
                  CEFR {certificate.targetCefr} — Vantage Competency
                </div>
              </div>

              {/* Seções Avaliadas */}
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 max-w-lg mx-auto text-xs font-mono">
                {Object.entries(certificate.sectionScores).map(([sec, sc]) => (
                  <div key={sec} className="p-2.5 rounded-lg bg-white/80 dark:bg-[#1A2622] border border-[#245A46]/20">
                    <span className="text-[10px] text-[#566760] block">{sec}</span>
                    <strong className="text-sm font-bold text-[#245A46] dark:text-[#388A6B]">{sc}%</strong>
                  </div>
                ))}
              </div>

              {/* Rodapé do Certificado */}
              <div className="pt-6 border-t border-[#245A46]/20 flex flex-col sm:flex-row items-center justify-between gap-4 text-xs font-mono text-[#566760]">
                <div className="text-left">
                  <span>Código de Autenticidade: </span>
                  <strong className="text-[#1B3029] dark:text-[#F4F5F0]">{certificate.verificationCode}</strong>
                </div>

                <div className="text-right">
                  <span>Auditado pelo Learning Intelligence Engine</span>
                </div>
              </div>

              {/* Ações */}
              <div className="flex justify-center gap-3 pt-4">
                <button
                  onClick={handlePrint}
                  className="inline-flex items-center gap-2 px-6 py-2.5 rounded-xl bg-[#245A46] hover:bg-[#1B3029] text-white text-xs font-bold transition-all shadow-xs"
                >
                  <Printer className="h-4 w-4" />
                  <span>Imprimir / Salvar Certificado PDF</span>
                </button>

                <button
                  onClick={() => setCertificate(null)}
                  className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/[0.08] text-xs font-semibold text-[#1B3029] dark:text-[#F4F5F0] hover:bg-[#ECEAE4]"
                >
                  <RotateCcw className="h-3.5 w-3.5" />
                  <span>Voltar aos Exames</span>
                </button>
              </div>
            </div>
          ) : (
            /* Card de Reprovação Formativa */
            <div className="rounded-2xl border border-red-200 dark:border-red-900 bg-red-50/50 dark:bg-red-950/20 p-8 text-center space-y-4">
              <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-red-100 dark:bg-red-900/40 text-red-600">
                <AlertTriangle className="h-7 w-7" />
              </div>

              <div className="space-y-1">
                <h3 className="text-xl font-bold font-serif text-red-900 dark:text-red-300">
                  Limiar de Certificação Não Alcançado ({certificate.overallScore}%)
                </h3>
                <p className="text-xs text-red-700 dark:text-red-400 max-w-md mx-auto">
                  {certificate.pedagogicalVerdict}
                </p>
              </div>

              <div className="pt-4 flex justify-center">
                <button
                  onClick={() => setCertificate(null)}
                  className="inline-flex items-center gap-2 px-6 py-2.5 rounded-xl bg-[#245A46] text-white text-xs font-bold hover:bg-[#1B3029]"
                >
                  <RotateCcw className="h-3.5 w-3.5" />
                  <span>Revisar Conteúdo e Tentar Novamente</span>
                </button>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
};
