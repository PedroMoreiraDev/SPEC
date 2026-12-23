import React, { useState } from 'react';
import { api } from '../../api/client';
import { useSpeech } from '../../hooks/useSpeech';
import { AudioSpeedControl } from '../audio/AudioSpeedControl';
import { L1TrapCorrection, LinguisticFeedback } from '../../types';
import {
  Sparkles,
  CheckCircle2,
  AlertTriangle,
  ArrowRight,
  Volume2,
  BookmarkPlus,
  Check,
  Wand2,
} from 'lucide-react';

interface LinguisticFeedbackPanelProps {
  feedback: LinguisticFeedback;
  compact?: boolean;
  hideScores?: boolean;
}

/**
 * Reusable Noir Cinematografico coaching panel displaying "Portugles vs Natural English"
 * L1-transfer corrections, strengths, and an i+1 natural rewrite with Neural TTS and FSRS saving.
 */
export const LinguisticFeedbackPanel: React.FC<LinguisticFeedbackPanelProps> = ({
  feedback,
  compact = false,
  hideScores = false,
}) => {
  const { speak } = useSpeech();
  const [savedKeys, setSavedKeys] = useState<Record<string, boolean>>({});
  const [savingKey, setSavingKey] = useState<string | null>(null);

  const handleSaveCorrection = async (trap: L1TrapCorrection) => {
    const key = trap.naturalEnglish;
    if (savedKeys[key]) return;
    try {
      setSavingKey(key);
      await api.post('/srs/cards', {
        expression: trap.naturalEnglish,
        translationPt: `Evite Portuglês: "${trap.portugles}"`,
        contextSentence: trap.naturalEnglish,
        notes: trap.explanationPtBr,
      });
      setSavedKeys(prev => ({ ...prev, [key]: true }));
    } catch {
      setSavedKeys(prev => ({ ...prev, [key]: true }));
    } finally {
      setSavingKey(null);
    }
  };

  return (
    <div
      className={`rounded-2xl border border-[#DFD9CC] dark:border-white/[0.1] bg-[#F6F3EC]/80 dark:bg-[#0B1612]/90 space-y-4 animate-fadeIn ${
        compact ? 'p-4' : 'p-5 sm:p-6'
      }`}
    >
      {/* Header & Provider Badge */}
      <div className="flex flex-wrap items-center justify-between gap-2 border-b border-[#DFD9CC]/70 dark:border-white/[0.08] pb-3">
        <div className="flex items-center gap-2">
          <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg text-[11px] font-mono font-bold bg-[#E5A93C]/15 text-[#B87F1E] dark:text-[#E5A93C] border border-[#E5A93C]/35">
            <Sparkles className="h-3.5 w-3.5" />
            <span>{feedback.poweredByAi ? 'Coach SLA • Gemini AI' : 'Análise Linguística LIE'}</span>
          </span>
          {feedback.demonstratedCefr && (
            <span className="px-2 py-0.5 rounded-md text-[11px] font-mono font-bold bg-[#1C4F3C]/15 dark:bg-[#379472]/20 text-[#1C4F3C] dark:text-[#49B58C] border border-[#379472]/30">
              CEFR {feedback.demonstratedCefr}
            </span>
          )}
        </div>

        <AudioSpeedControl variant="compact" />
      </div>

      {/* Optional 3-Pillar Score Strip */}
      {!hideScores && (
        <div className="grid grid-cols-3 gap-2 text-center text-xs font-mono">
          <div className="p-2.5 rounded-xl bg-white dark:bg-[#0E1A15] border border-[#DFD9CC]/70 dark:border-white/[0.07]">
            <span className="block text-[10px] text-[#566760] dark:text-[#9FB0A8]">Intenção</span>
            <strong className="text-sm text-[#1B3029] dark:text-[#F4F5F0]">{feedback.communicativeIntent}%</strong>
          </div>
          <div className="p-2.5 rounded-xl bg-white dark:bg-[#0E1A15] border border-[#DFD9CC]/70 dark:border-white/[0.07]">
            <span className="block text-[10px] text-[#566760] dark:text-[#9FB0A8]">Acurácia</span>
            <strong className="text-sm text-[#1B3029] dark:text-[#F4F5F0]">{feedback.linguisticAccuracy}%</strong>
          </div>
          <div className="p-2.5 rounded-xl bg-white dark:bg-[#0E1A15] border border-[#DFD9CC]/70 dark:border-white/[0.07]">
            <span className="block text-[10px] text-[#566760] dark:text-[#9FB0A8]">Pragmática</span>
            <strong className="text-sm text-[#1B3029] dark:text-[#F4F5F0]">{feedback.pragmaticAppropriateness}%</strong>
          </div>
        </div>
      )}

      {/* Coaching Summary */}
      {feedback.coachSummaryPtBr && (
        <p className="text-xs sm:text-sm text-[#1B3029] dark:text-[#E2E8E5] leading-relaxed">
          {feedback.coachSummaryPtBr}
        </p>
      )}

      {/* Strengths */}
      {feedback.strengths && feedback.strengths.length > 0 && (
        <div className="space-y-1.5">
          <span className="text-[11px] font-mono font-bold uppercase tracking-wider text-[#1C4F3C] dark:text-[#49B58C] block">
            O que você acertou em cheio
          </span>
          <ul className="space-y-1.5">
            {feedback.strengths.map((item, idx) => (
              <li key={idx} className="flex items-start gap-2 text-xs text-[#263B36] dark:text-[#C8D5CE]">
                <CheckCircle2 className="h-3.5 w-3.5 text-[#379472] dark:text-[#49B58C] shrink-0 mt-0.5" />
                <span>{item}</span>
              </li>
            ))}
          </ul>
        </div>
      )}

      {/* Portuglês vs Natural English */}
      {feedback.l1TrapsDetected && feedback.l1TrapsDetected.length > 0 && (
        <div className="space-y-2.5">
          <div className="flex items-center gap-1.5 text-[11px] font-mono font-bold uppercase tracking-wider text-[#B87F1E] dark:text-[#E5A93C]">
            <AlertTriangle className="h-3.5 w-3.5" />
            <span>Portuglês → Natural English ({feedback.l1TrapsDetected.length})</span>
          </div>

          <div className="space-y-2.5">
            {feedback.l1TrapsDetected.map((trap, idx) => {
              const isSaved = !!savedKeys[trap.naturalEnglish];
              const isSaving = savingKey === trap.naturalEnglish;
              return (
                <div
                  key={idx}
                  className="p-3.5 rounded-xl bg-white dark:bg-[#0E1A15] border border-[#DFD9CC] dark:border-white/[0.08] space-y-2"
                >
                  <div className="flex flex-col sm:flex-row sm:items-center gap-2 text-xs sm:text-sm">
                    <span className="px-2.5 py-1 rounded-lg bg-[#E05252]/10 text-[#991B1B] dark:text-[#F87171] line-through decoration-[#E05252]/70 font-medium">
                      {trap.portugles}
                    </span>
                    <ArrowRight className="h-3.5 w-3.5 text-[#B87F1E] dark:text-[#E5A93C] shrink-0 hidden sm:block" />
                    <div className="flex items-center gap-1.5 flex-wrap">
                      <span className="px-2.5 py-1 rounded-lg bg-[#379472]/15 text-[#1C4F3C] dark:text-[#49B58C] font-bold">
                        {trap.naturalEnglish}
                      </span>
                      <button
                        type="button"
                        title="Ouvir forma natural"
                        onClick={() => speak(trap.naturalEnglish)}
                        className="p-1.5 rounded-lg bg-[#ECEAE4] dark:bg-[#13261F] text-[#1C4F3C] dark:text-[#E5A93C] hover:opacity-85 transition-opacity cursor-pointer"
                      >
                        <Volume2 className="h-3.5 w-3.5" />
                      </button>
                      <button
                        type="button"
                        disabled={isSaved || isSaving}
                        onClick={() => handleSaveCorrection(trap)}
                        className={`inline-flex items-center gap-1 px-2 py-1 rounded-lg text-[11px] font-mono font-bold transition-colors cursor-pointer ${
                          isSaved
                            ? 'bg-[#379472]/20 text-[#1C4F3C] dark:text-[#49B58C]'
                            : 'bg-[#E5A93C]/15 text-[#B87F1E] dark:text-[#E5A93C] hover:bg-[#E5A93C]/25'
                        }`}
                      >
                        {isSaved ? <Check className="h-3 w-3" /> : <BookmarkPlus className="h-3 w-3" />}
                        <span>{isSaved ? 'No FSRS' : 'Salvar FSRS'}</span>
                      </button>
                    </div>
                  </div>
                  {trap.explanationPtBr && (
                    <p className="text-xs text-[#4D5F57] dark:text-[#9FB0A8] leading-relaxed">
                      {trap.explanationPtBr}
                    </p>
                  )}
                </div>
              );
            })}
          </div>
        </div>
      )}

      {/* Upgraded Natural Rewrite (i+1) */}
      {feedback.upgradedVersion && feedback.upgradedVersion.trim().length > 0 && (
        <div className="p-4 rounded-xl bg-[#13261F] dark:bg-[#070E0B] border border-[#379472]/35 text-[#F4F5F0] space-y-2">
          <div className="flex items-center justify-between gap-2">
            <span className="inline-flex items-center gap-1.5 text-[11px] font-mono font-bold uppercase tracking-wider text-[#E5A93C]">
              <Wand2 className="h-3.5 w-3.5" />
              <span>Como um nativo diria (Versão i+1)</span>
            </span>
            <button
              type="button"
              onClick={() => speak(feedback.upgradedVersion)}
              className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-[11px] font-bold transition-colors cursor-pointer"
            >
              <Volume2 className="h-3.5 w-3.5" />
              <span>Ouvir Versão Natural</span>
            </button>
          </div>
          <p className="text-xs sm:text-sm font-serif italic leading-relaxed text-[#E2E8E5]">
            "{feedback.upgradedVersion}"
          </p>
        </div>
      )}
    </div>
  );
};
