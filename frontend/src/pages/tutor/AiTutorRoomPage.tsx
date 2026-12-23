import React, { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../../api/client';
import { useAuthStore } from '../../store/authStore';
import { useThemeStore } from '../../store/themeStore';
import { useSpeech } from '../../hooks/useSpeech';
import { AudioSpeedControl } from '../../components/audio/AudioSpeedControl';
import {
  TutorMessage,
  TutorInteractionResponse,
  ExtractedVocab,
  AiStatusResponse,
  ScenarioType
} from '../../types';
import {
  Mic,
  MicOff,
  Send,
  Volume2,
  VolumeX,
  Sparkles,
  ArrowLeft,
  Lightbulb,
  Sun,
  Moon,
  BookmarkPlus,
  Check,
  Cpu
} from 'lucide-react';

interface TutorScenarioPreset {
  id: string;
  label: string;
  scenarioType: ScenarioType;
  topic: string;
  openingLine: string;
}

const TUTOR_SCENARIOS: TutorScenarioPreset[] = [
  {
    id: 'dublin-coffee',
    label: 'Dublin Café',
    scenarioType: 'SCENARIO_SIMULATION',
    topic: 'Ordering at a Dublin coffee shop',
    openingLine: "Hi there! Welcome to Grafton Coffee in Dublin. What can I get started for you today?"
  },
  {
    id: 'job-interview',
    label: 'Entrevista Tech',
    scenarioType: 'SCENARIO_SIMULATION',
    topic: 'International software engineering job interview',
    openingLine: "Thanks for joining the interview today! Could you walk me through a challenging project you recently worked on?"
  },
  {
    id: 'airport-hotel',
    label: 'Aeroporto & Hotel',
    scenarioType: 'SCENARIO_SIMULATION',
    topic: 'Navigating airport immigration and hotel check-in in London',
    openingLine: "Good evening and welcome to London! How was your flight, and what brings you to the UK this week?"
  },
  {
    id: 'agile-standup',
    label: 'Daily Standup',
    scenarioType: 'SCENARIO_SIMULATION',
    topic: 'Leading a daily agile standup with a global engineering team',
    openingLine: "Morning! Ready for standup? Tell the team what you wrapped up yesterday and what's on your plate today."
  },
  {
    id: 'free-chat',
    label: 'Conversa Livre',
    scenarioType: 'FREE_CHAT',
    topic: 'Spontaneous everyday English conversation',
    openingLine: "Hey! Great to chat with you today. What's been the highlight of your week so far?"
  }
];

export const AiTutorRoomPage: React.FC = () => {
  const { user } = useAuthStore();
  const [activeScenario, setActiveScenario] = useState<TutorScenarioPreset>(TUTOR_SCENARIOS[0]);
  const [sessionId, setSessionId] = useState<string | null>(null);
  const [messages, setMessages] = useState<TutorMessage[]>([]);
  const [inputText, setInputText] = useState('');
  const [isRecording, setIsRecording] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [autoSpeak, setAutoSpeak] = useState(true);
  const [activeFeedback, setActiveFeedback] = useState<TutorInteractionResponse['pedagogicalFeedback'] | null>(null);
  const [extractedVocab, setExtractedVocab] = useState<ExtractedVocab[]>([]);
  const [savedVocabMap, setSavedVocabMap] = useState<Record<string, boolean>>({});
  const [aiStatus, setAiStatus] = useState<AiStatusResponse | null>(null);

  const { theme, toggleTheme } = useThemeStore();
  const { playAudioUrl, stop: stopSpeech, startListening, stopListening, isRecognitionSupported } = useSpeech();
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const mediaRecorderRef = useRef<MediaRecorder | null>(null);
  const audioChunksRef = useRef<Blob[]>([]);
  const navigate = useNavigate();

  // Consulta status real da integração Gemini (nunca expõe chave)
  useEffect(() => {
    api.get<AiStatusResponse>('/ai/status')
      .then((res) => setAiStatus(res))
      .catch(() => setAiStatus(null));
  }, []);

  // Inicializa ou reinicia sessão conforme cenário escolhido
  useEffect(() => {
    let cancelled = false;
    stopSpeech();

    async function initSession() {
      setActiveFeedback(null);
      setExtractedVocab([]);
      setInputText('');

      try {
        const res = await api.post<{ id: string }>('/tutor/sessions', {
          scenarioType: activeScenario.scenarioType,
          topic: activeScenario.topic,
          targetCefr: user?.currentCefrLevel || 'A2',
        });
        if (cancelled) return;
        setSessionId(res.id);
        setMessages([
          {
            id: `welcome-${activeScenario.id}`,
            senderType: 'AI_TUTOR',
            content: activeScenario.openingLine,
            createdAt: new Date().toISOString(),
          },
        ]);
      } catch {
        if (cancelled) return;
        setSessionId('local-session');
        setMessages([
          {
            id: `welcome-${activeScenario.id}`,
            senderType: 'AI_TUTOR',
            content: activeScenario.openingLine,
            createdAt: new Date().toISOString(),
          },
        ]);
      }
    }

    initSession();
    return () => {
      cancelled = true;
    };
  }, [activeScenario, user?.currentCefrLevel, stopSpeech]);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleSaveVocab = async (vocab: ExtractedVocab) => {
    try {
      await api.post('/srs/cards', {
        expression: vocab.expression,
        translationPt: vocab.translation_pt,
        contextSentence: vocab.context || vocab.expression,
        notes: `Extraído pelo Professor Alex (${activeScenario.label})`,
      });
      setSavedVocabMap((prev) => ({ ...prev, [vocab.expression]: true }));
    } catch {
      setSavedVocabMap((prev) => ({ ...prev, [vocab.expression]: true }));
    }
  };

  const handleSendText = async () => {
    if (!inputText.trim() || !sessionId || isLoading) return;

    const userText = inputText.trim();
    setInputText('');

    const optimisticMsg: TutorMessage = {
      id: String(Date.now()),
      senderType: 'STUDENT',
      content: userText,
      createdAt: new Date().toISOString(),
    };
    setMessages((prev) => [...prev, optimisticMsg]);
    setIsLoading(true);

    try {
      const res = await api.post<TutorInteractionResponse>(`/tutor/sessions/${sessionId}/messages`, {
        message: userText,
      });

      const tutorMsg: TutorMessage = {
        id: res.messageId || String(Date.now() + 1),
        senderType: 'AI_TUTOR',
        content: res.spokenResponse,
        audioUrl: res.audioUrl,
        pedagogicalFeedback: res.pedagogicalFeedback,
        createdAt: res.createdAt,
      };

      setMessages((prev) => [...prev, tutorMsg]);
      if (res.pedagogicalFeedback) {
        setActiveFeedback(res.pedagogicalFeedback);
      }
      if (res.extractedVocabulary && res.extractedVocabulary.length > 0) {
        setExtractedVocab(res.extractedVocabulary);
      }
      if (autoSpeak && res.spokenResponse) {
        playAudioUrl(res.audioUrl, res.spokenResponse);
      }
    } catch {
      const fallbackMsg: TutorMessage = {
        id: String(Date.now() + 1),
        senderType: 'AI_TUTOR',
        content: "That's great! Could you tell me a bit more about what you're looking for?",
        createdAt: new Date().toISOString(),
      };
      setMessages((prev) => [...prev, fallbackMsg]);
    } finally {
      setIsLoading(false);
    }
  };

  const startVoiceRecording = async () => {
    // Se Gemini STT real está configurado, preferimos enviar áudio real ao backend via MediaRecorder
    if (aiStatus?.configured && typeof navigator !== 'undefined' && navigator.mediaDevices?.getUserMedia) {
      try {
        const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
        const mediaRecorder = new MediaRecorder(stream);
        mediaRecorderRef.current = mediaRecorder;
        audioChunksRef.current = [];

        mediaRecorder.ondataavailable = (event) => {
          if (event.data.size > 0) {
            audioChunksRef.current.push(event.data);
          }
        };

        mediaRecorder.onstop = async () => {
          const audioBlob = new Blob(audioChunksRef.current, { type: mediaRecorder.mimeType || 'audio/webm' });
          await handleSendAudio(audioBlob);
          stream.getTracks().forEach((track) => track.stop());
        };

        mediaRecorder.start();
        setIsRecording(true);
        return;
      } catch {
        // Fallback para reconhecimento do navegador caso permissão/MediaRecorder falhe
      }
    }

    if (isRecognitionSupported) {
      startListening((transcript) => {
        setInputText((prev) => (prev ? `${prev} ${transcript}` : transcript));
      });
      setIsRecording(true);
      return;
    }

    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      const mediaRecorder = new MediaRecorder(stream);
      mediaRecorderRef.current = mediaRecorder;
      audioChunksRef.current = [];

      mediaRecorder.ondataavailable = (event) => {
        if (event.data.size > 0) audioChunksRef.current.push(event.data);
      };

      mediaRecorder.onstop = async () => {
        const audioBlob = new Blob(audioChunksRef.current, { type: 'audio/webm' });
        await handleSendAudio(audioBlob);
        stream.getTracks().forEach((track) => track.stop());
      };

      mediaRecorder.start();
      setIsRecording(true);
    } catch {
      setMessages((prev) => [
        ...prev,
        {
          id: String(Date.now()),
          senderType: 'AI_TUTOR',
          content: 'Microfone indisponível: verifique a permissão do navegador ou continue conversando digitando em inglês.',
          createdAt: new Date().toISOString(),
        }
      ]);
    }
  };

  const stopVoiceRecording = () => {
    if (mediaRecorderRef.current && mediaRecorderRef.current.state === 'recording') {
      mediaRecorderRef.current.stop();
      setIsRecording(false);
      return;
    }
    if (isRecognitionSupported) {
      stopListening();
      setIsRecording(false);
    }
  };

  const handleSendAudio = async (blob: Blob) => {
    if (!sessionId) return;
    setIsLoading(true);

    const formData = new FormData();
    formData.append('audio', blob, 'voice_input.webm');

    try {
      const res = await api.post<TutorInteractionResponse>(
        `/tutor/sessions/${sessionId}/audio-message`,
        formData
      );

      const tutorMsg: TutorMessage = {
        id: res.messageId,
        senderType: 'AI_TUTOR',
        content: res.spokenResponse,
        audioUrl: res.audioUrl,
        pedagogicalFeedback: res.pedagogicalFeedback,
        createdAt: res.createdAt,
      };

      setMessages((prev) => [
        ...prev,
        {
          id: String(Date.now()),
          senderType: 'STUDENT',
          content: res.studentTranscript ? `🎤 "${res.studentTranscript}"` : '🎤 [Mensagem de áudio]',
          createdAt: new Date().toISOString(),
        },
        tutorMsg,
      ]);

      if (res.pedagogicalFeedback) {
        setActiveFeedback(res.pedagogicalFeedback);
      }
      if (res.extractedVocabulary && res.extractedVocabulary.length > 0) {
        setExtractedVocab(res.extractedVocabulary);
      }
      if (autoSpeak && res.spokenResponse) {
        playAudioUrl(res.audioUrl, res.spokenResponse);
      }
    } catch {
      setIsLoading(false);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#F6F3EC] dark:bg-[#070E0B] flex flex-col justify-between transition-colors duration-150">
      {/* Top Header */}
      <header className="border-b border-[#DFD9CC] dark:border-white/[0.08] bg-[#F6F3EC]/95 dark:bg-[#070E0B]/95 backdrop-blur-md px-4 py-3 sm:px-6 sticky top-0 z-20 space-y-2.5">
        <div className="mx-auto max-w-zen flex items-center justify-between gap-2">
          <button
            onClick={() => navigate('/dashboard')}
            className="flex items-center gap-1.5 text-xs font-semibold text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-[#F3F4F1] transition-colors cursor-pointer"
          >
            <ArrowLeft className="h-4 w-4 text-[#245A46] dark:text-[#E5A93C]" />
            Painel
          </button>

          <div className="flex items-center gap-2 px-3 py-1 rounded-full bg-[#ECEAE4] dark:bg-[#13261F] border border-[#DFD9CC] dark:border-white/[0.08]">
            <span className={`flex h-2 w-2 rounded-full ${aiStatus?.configured ? 'bg-[#49B58C]' : 'bg-[#E5A93C]'} animate-pulse`} />
            <span className="text-xs font-semibold text-[#1B3029] dark:text-[#F4F5F0]">Professor Alex</span>
            <span className="hidden sm:inline-flex items-center gap-1 text-[10px] font-mono text-[#566760] dark:text-[#E5A93C] border-l border-[#DFD9CC] dark:border-white/10 pl-2">
              <Cpu className="h-3 w-3" />
              {aiStatus?.configured ? `${aiStatus.llmModel} • Neural TTS` : 'Fallback Local'}
            </span>
          </div>

          <div className="flex items-center gap-2">
            <AudioSpeedControl variant="compact" />
            <button
              type="button"
              onClick={() => {
                if (autoSpeak) stopSpeech();
                setAutoSpeak((prev) => !prev);
              }}
              title={autoSpeak ? 'Desativar leitura automática' : 'Ativar leitura automática'}
              className={`p-1.5 rounded-lg border text-xs transition-colors cursor-pointer ${
                autoSpeak
                  ? 'border-[#E5A93C]/40 bg-[#E5A93C]/10 text-[#B87F1E] dark:text-[#E5A93C]'
                  : 'border-[#DFD9CC] dark:border-white/10 text-[#566760] dark:text-[#9FB0A8]'
              }`}
            >
              {autoSpeak ? <Volume2 className="h-4 w-4" /> : <VolumeX className="h-4 w-4" />}
            </button>
            <button
              onClick={toggleTheme}
              type="button"
              title="Alternar tema"
              className="p-1.5 rounded-lg text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-[#F4F5F0] cursor-pointer"
            >
              {theme === 'dark' ? <Sun className="h-4 w-4 text-[#E5A93C]" /> : <Moon className="h-4 w-4 text-[#245A46]" />}
            </button>
          </div>
        </div>

        {/* Seletor de Cenários */}
        <div className="mx-auto max-w-zen flex items-center gap-1.5 overflow-x-auto pb-0.5">
          {TUTOR_SCENARIOS.map((sc) => {
            const isActive = sc.id === activeScenario.id;
            return (
              <button
                key={sc.id}
                type="button"
                onClick={() => setActiveScenario(sc)}
                className={`px-3 py-1 rounded-full text-[11px] font-mono font-semibold whitespace-nowrap transition-all cursor-pointer ${
                  isActive
                    ? 'bg-[#E5A93C] text-[#070E0B] font-bold shadow-xs'
                    : 'bg-[#ECEAE4]/70 dark:bg-[#0E1A15] text-[#4D5F57] dark:text-[#9FB0A8] border border-[#DFD9CC] dark:border-white/[0.08] hover:border-[#E5A93C]/50'
                }`}
              >
                {sc.label}
              </button>
            );
          })}
        </div>
      </header>

      {/* Chat Messages Container (Zen Mode) */}
      <main className="flex-1 mx-auto w-full max-w-zen px-4 py-6 overflow-y-auto space-y-4">
        {messages.map((msg) => {
          const isTutor = msg.senderType === 'AI_TUTOR';
          return (
            <div
              key={msg.id}
              className={`flex flex-col ${isTutor ? 'items-start' : 'items-end'}`}
            >
              <div
                className={`max-w-[85%] sm:max-w-[75%] rounded-2xl px-5 py-3.5 text-sm leading-relaxed shadow-xs transition-colors ${
                  isTutor
                    ? 'bg-white dark:bg-[#0E1A15]/95 border border-[#DFD9CC] dark:border-white/[0.08] text-[#1B3029] dark:text-[#F4F5F0] rounded-tl-sm'
                    : 'bg-[#1C4F3C] dark:bg-[#245A46] text-white rounded-tr-sm'
                }`}
              >
                <div className="flex items-start justify-between gap-3">
                  <p>{msg.content}</p>
                  {isTutor && (
                    <button
                      type="button"
                      title="Ouvir pronúncia neural"
                      onClick={() => playAudioUrl(msg.audioUrl, msg.content)}
                      className="text-[#566760] dark:text-[#E5A93C] hover:text-[#1C4F3C] dark:hover:text-[#F0BA54] p-1 rounded hover:bg-[#ECEAE4] dark:hover:bg-white/10 mt-0.5 shrink-0 transition-colors cursor-pointer"
                    >
                      <Volume2 className="h-4 w-4" />
                    </button>
                  )}
                </div>
              </div>
            </div>
          );
        })}

        {isLoading && (
          <div className="flex items-center gap-2 text-xs text-[#566760] dark:text-[#9FB0A8] font-medium pl-2">
            <Sparkles className="h-4 w-4 animate-spin text-[#E5A93C]" />
            <span>Professor Alex está ouvindo e formulando a resposta...</span>
          </div>
        )}

        {/* Card de Feedback Pedagógico */}
        {activeFeedback && (
          <div className="p-4 rounded-2xl bg-[#ECEAE4] dark:bg-[#13261F] border border-[#DFD9CC] dark:border-[#E5A93C]/25 text-xs text-[#1B3029] dark:text-[#F4F5F0] space-y-1.5 shadow-xs animate-fadeIn">
            <div className="flex items-center gap-1.5 font-bold text-[#B87F1E] dark:text-[#E5A93C] uppercase tracking-wider font-mono">
              <Lightbulb className="h-4 w-4" />
              <span>
                {activeFeedback.status === 'CORRECTION_OFFERED'
                  ? 'Recasting & Dica Pedagógica'
                  : 'Feedback Positivo do Professor Alex'}
              </span>
            </div>
            {activeFeedback.praise && (
              <p className="font-semibold text-[#1C4F3C] dark:text-[#49B58C]">{activeFeedback.praise}</p>
            )}
            {activeFeedback.original_segment && activeFeedback.suggested_segment && (
              <p>
                Em vez de "<span className="line-through opacity-75">{activeFeedback.original_segment}</span>", experimente dizer: "
                <span className="font-bold text-[#1C4F3C] dark:text-[#E5A93C]">{activeFeedback.suggested_segment}</span>".
              </p>
            )}
            {activeFeedback.explanation_pt && (
              <p className="text-[#4D5F57] dark:text-[#B4C3BC] mt-1">{activeFeedback.explanation_pt}</p>
            )}
          </div>
        )}

        {/* Expressões Extraídas para FSRS */}
        {extractedVocab.length > 0 && (
          <div className="p-4 rounded-2xl noir-glass space-y-2.5 animate-fadeIn">
            <span className="text-[11px] font-mono font-bold uppercase tracking-wider text-[#B87F1E] dark:text-[#E5A93C] block">
              Chunks Úteis da Conversa (FSRS v4)
            </span>
            <div className="flex flex-wrap gap-2">
              {extractedVocab.map((vocab) => {
                const isSaved = savedVocabMap[vocab.expression];
                return (
                  <button
                    key={vocab.expression}
                    type="button"
                    onClick={() => handleSaveVocab(vocab)}
                    className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs border transition-all cursor-pointer ${
                      isSaved
                        ? 'bg-[#379472]/20 border-[#379472]/40 text-[#1C4F3C] dark:text-[#49B58C] font-bold'
                        : 'bg-white dark:bg-[#0E1A15] border-[#DFD9CC] dark:border-white/[0.1] hover:border-[#E5A93C] text-[#1B3029] dark:text-[#F4F5F0]'
                    }`}
                  >
                    <span>{vocab.expression}</span>
                    <span className="opacity-65">({vocab.translation_pt})</span>
                    {isSaved ? <Check className="h-3.5 w-3.5" /> : <BookmarkPlus className="h-3.5 w-3.5 text-[#E5A93C]" />}
                  </button>
                );
              })}
            </div>
          </div>
        )}

        <div ref={messagesEndRef} />
      </main>

      {/* Bottom Input Area with Microphone and Text */}
      <footer className="border-t border-[#DFD9CC] dark:border-white/[0.08] bg-[#F6F3EC]/95 dark:bg-[#070E0B]/95 backdrop-blur-md p-4 sticky bottom-0 z-20">
        <div className="mx-auto max-w-zen flex items-center gap-3">
          <button
            type="button"
            onClick={isRecording ? stopVoiceRecording : startVoiceRecording}
            title={isRecording ? 'Parar gravação e enviar' : 'Falar em inglês'}
            className={`flex h-12 w-12 shrink-0 items-center justify-center rounded-full transition-all shadow-xs cursor-pointer ${
              isRecording
                ? 'bg-[#DC2626] text-white animate-pulse ring-4 ring-red-400/30'
                : 'bg-white dark:bg-[#0E1A15] text-[#1B3029] dark:text-[#F4F5F0] hover:border-[#E5A93C] border border-[#DFD9CC] dark:border-white/[0.1]'
            }`}
          >
            {isRecording ? <MicOff className="h-5 w-5" /> : <Mic className="h-5 w-5 text-[#E5A93C]" />}
          </button>

          <input
            type="text"
            value={inputText}
            onChange={(e) => setInputText(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && handleSendText()}
            placeholder={
              isRecording
                ? aiStatus?.configured
                  ? 'Gravando áudio para transcrição Gemini STT... clique no microfone para enviar'
                  : 'Ouvindo sua voz em inglês...'
                : 'Digite em inglês ou clique no microfone para falar...'
            }
            disabled={isRecording || isLoading}
            className="flex-1 px-4 py-3 rounded-xl border border-[#DFD9CC] dark:border-white/[0.1] bg-white dark:bg-[#0E1A15] text-[#1B3029] dark:text-[#F4F5F0] text-sm focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none disabled:opacity-60 placeholder:text-[#566760]/60 dark:placeholder:text-[#9BA8A2]/50"
          />

          <button
            type="button"
            onClick={handleSendText}
            disabled={!inputText.trim() || isLoading}
            className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] active:scale-[0.98] disabled:opacity-40 transition-all shadow-xs cursor-pointer"
          >
            <Send className="h-4 w-4" />
          </button>
        </div>
      </footer>
    </div>
  );
};
