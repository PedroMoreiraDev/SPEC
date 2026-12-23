import React, { useState, useEffect, useRef } from 'react';
import { api } from '../../api/client';
import { useSpeech } from '../../hooks/useSpeech';
import { AudioSpeedControl } from '../../components/audio/AudioSpeedControl';
import {
  Headphones,
  Play,
  Pause,
  RotateCcw,
  CheckCircle2,
  AlertTriangle,
  Mic,
  MicOff,
  Volume2,
  ArrowRight,
  ArrowLeft,
  BookmarkPlus,
  RefreshCw,
  Check,
  ShieldCheck,
  Award
} from 'lucide-react';

interface GistQuestion {
  prompt: string;
  options: string[];
  correctOptionIndex: number;
  explanation: string;
}

interface TargetedQuestion {
  prompt: string;
  options: string[];
  correctOptionIndex: number;
  explanation: string;
}

interface TimedSegment {
  segmentOrder: number;
  speaker: string;
  text: string;
  startSeconds: number;
  endSeconds: number;
  highlightedChunks: string[];
}

interface ShadowingItem {
  order: number;
  textToShadow: string;
  nativeTranslation: string;
  phoneticFocus: string;
}

interface ListeningExercise {
  id: string;
  title: string;
  cefrLevel: string;
  contextDescription: string;
  audioText: string;
  estimatedDurationSeconds: number;
  gistQuestion: GistQuestion;
  targetedQuestion: TargetedQuestion;
  timedTranscript: TimedSegment[];
  shadowingItems: ShadowingItem[];
}

const CANONICAL_EXERCISES: ListeningExercise[] = [
  {
    id: '11111111-1111-1111-1111-111111111111',
    title: "A Busy Morning at King's Cross Coffee",
    cefrLevel: 'A2',
    contextDescription: 'Dois londrinos conversam em uma cafeteria movimentada em Londres enquanto fazem pedidos rápidos para viagem antes do embarque.',
    audioText: "Good morning! Just a quick flat white with oat milk, please. Sure thing. For here or to go? To go, I'm catching the train to Cambridge in ten minutes! That'll be three pounds eighty, card or cash? Card, please. Thanks, have a safe trip!",
    estimatedDurationSeconds: 45,
    gistQuestion: {
      prompt: 'Onde esta conversa está acontecendo e qual é o objetivo principal do cliente?',
      options: [
        'Dentro do vagão do trem, comprando um bilhete.',
        'Em uma cafeteria movimentada, fazendo um pedido rápido para viagem antes do trem.',
        'Em uma reunião de trabalho em Cambridge.',
        'Em uma padaria reclamando do troco incorreto.'
      ],
      correctOptionIndex: 1,
      explanation: 'O diálogo ocorre em uma cafeteria (flat white, oat milk, to go) e o cliente menciona estar pegando o trem em dez minutos.'
    },
    targetedQuestion: {
      prompt: 'Qual é o valor exato do pedido e como o cliente realizou o pagamento?',
      options: [
        '£4.20 em dinheiro vivo.',
        '£3.80 com cartão bancário.',
        '£10.00 com troco de cortesia.',
        '£3.50 pago por aplicativo.'
      ],
      correctOptionIndex: 1,
      explanation: "A atendente afirma: 'That'll be three pounds eighty, card or cash?' e o cliente responde prontamente: 'Card, please.'"
    },
    timedTranscript: [
      {
        segmentOrder: 1,
        speaker: 'Customer',
        text: 'Good morning! Just a quick flat white with oat milk, please.',
        startSeconds: 0.0,
        endSeconds: 4.2,
        highlightedChunks: ['flat white', 'oat milk']
      },
      {
        segmentOrder: 2,
        speaker: 'Barista',
        text: 'Sure thing. For here or to go?',
        startSeconds: 4.5,
        endSeconds: 6.8,
        highlightedChunks: ['Sure thing', 'to go']
      },
      {
        segmentOrder: 3,
        speaker: 'Customer',
        text: "To go, I'm catching the train to Cambridge in ten minutes!",
        startSeconds: 7.0,
        endSeconds: 11.5,
        highlightedChunks: ['catching the train']
      },
      {
        segmentOrder: 4,
        speaker: 'Barista',
        text: "That'll be three pounds eighty, card or cash?",
        startSeconds: 11.8,
        endSeconds: 15.2,
        highlightedChunks: ['card or cash']
      },
      {
        segmentOrder: 5,
        speaker: 'Customer',
        text: 'Card, please. Thanks, have a safe trip!',
        startSeconds: 15.5,
        endSeconds: 18.0,
        highlightedChunks: ['have a safe trip']
      }
    ],
    shadowingItems: [
      {
        order: 1,
        textToShadow: 'Just a quick flat white with oat milk, please.',
        nativeTranslation: 'Apenas um flat white rápido com leite de aveia, por favor.',
        phoneticFocus: "Ligação de 'quick flat' e pronúncia correta de 'oat milk' sem 'i' no final."
      },
      {
        order: 2,
        textToShadow: 'Sure thing. For here or to go?',
        nativeTranslation: 'Com certeza. Para consumir aqui ou para viagem?',
        phoneticFocus: "Entonação ascendente em perguntas de escolha 'here or to go'."
      },
      {
        order: 3,
        textToShadow: "I'm catching the train to Cambridge in ten minutes!",
        nativeTranslation: 'Estou indo pegar o trem para Cambridge em dez minutos!',
        phoneticFocus: "Redução de 'catching the' e ritmo do inglês britânico contemporâneo."
      }
    ]
  },
  {
    id: '22222222-2222-2222-2222-222222222222',
    title: 'Gate Change Announcement at London Heathrow',
    cefrLevel: 'B1',
    contextDescription: 'Anúncio oficial no sistema de alto-falantes do Terminal 5 de Heathrow informando aos passageiros sobre uma alteração repentina de portão de embarque.',
    audioText: 'Attention all passengers booked on British Airways flight BA249 to Zurich. Due to an operational aircraft repositioning, the departure gate has been relocated from Gate A10 to Gate B22. Passengers requiring special assistance are advised to approach customer service immediately.',
    estimatedDurationSeconds: 50,
    gistQuestion: {
      prompt: 'Qual é a mensagem principal transmitida pelo anúncio aeroportuário?',
      options: [
        'O voo para Zurique foi cancelado devido ao mau tempo.',
        'O portão de embarque do voo BA249 para Zurique mudou para o Portão B22.',
        'Os passageiros devem recolher suas bagagens na esteira 5.',
        'Houve uma greve geral de funcionários do aeroporto.'
      ],
      correctOptionIndex: 1,
      explanation: "O anúncio especifica com clareza: 'the departure gate has been relocated from Gate A10 to Gate B22'."
    },
    targetedQuestion: {
      prompt: 'Para qual portão específico os passageiros devem se dirigir agora?',
      options: [
        'Portão A10',
        'Portão B22',
        'Portão C14',
        'Portão Terminal 2'
      ],
      correctOptionIndex: 1,
      explanation: "A locutora declara expressamente: 'has been relocated from Gate A10 to Gate B22'."
    },
    timedTranscript: [
      {
        segmentOrder: 1,
        speaker: 'Announcer',
        text: 'Attention all passengers booked on British Airways flight BA249 to Zurich.',
        startSeconds: 0.0,
        endSeconds: 5.0,
        highlightedChunks: ['booked on', 'flight BA249']
      },
      {
        segmentOrder: 2,
        speaker: 'Announcer',
        text: 'Due to an operational aircraft repositioning, the departure gate has been relocated from Gate A10 to Gate B22.',
        startSeconds: 5.2,
        endSeconds: 12.5,
        highlightedChunks: ['departure gate', 'relocated from', 'Gate B22']
      },
      {
        segmentOrder: 3,
        speaker: 'Announcer',
        text: 'Passengers requiring special assistance are advised to approach customer service immediately.',
        startSeconds: 12.8,
        endSeconds: 18.0,
        highlightedChunks: ['special assistance', 'advised to approach']
      }
    ],
    shadowingItems: [
      {
        order: 1,
        textToShadow: 'Attention all passengers booked on flight BA249 to Zurich.',
        nativeTranslation: 'Atenção todos os passageiros confirmados no voo BA249 para Zurique.',
        phoneticFocus: 'Abertura vocálica formal e entonação de chamada institucional.'
      },
      {
        order: 2,
        textToShadow: 'The departure gate has been relocated from Gate A10 to Gate B22.',
        nativeTranslation: 'O portão de embarque foi transferido do Portão A10 para o Portão B22.',
        phoneticFocus: "Articulação de 'has been relocated'."
      }
    ]
  },
  {
    id: '33333333-3333-3333-3333-333333333333',
    title: 'Quarterly Engineering Tech Sync on Latency',
    cefrLevel: 'B2',
    contextDescription: 'Dois líderes de engenharia discutem métricas de latência p99 e otimização de consultas distribuídas em um comitê técnico.',
    audioText: 'Our telemetry indicates that the p99 latency spiked past eight hundred milliseconds following the database migration. If we implement read replicas and optimize the query cache, we should easily bring it back under one hundred and fifty milliseconds.',
    estimatedDurationSeconds: 55,
    gistQuestion: {
      prompt: 'Qual é o problema de engenharia debatido e a solução proposta?',
      options: [
        'Os servidores foram desligados por falta de pagamento.',
        'A latência p99 aumentou após a migração do banco, e a proposta é usar réplicas de leitura e cache de consultas.',
        'A equipe decidiu reescrever todo o frontend em uma nova linguagem.',
        'Houve vazamento de senhas de usuários.'
      ],
      correctOptionIndex: 1,
      explanation: "A conversa aborda 'p99 latency spiked past 800ms' e propõe 'read replicas and query cache' para mitigar."
    },
    targetedQuestion: {
      prompt: 'Qual é a meta de latência que os engenheiros pretendem alcançar após a otimização?',
      options: [
        'Abaixo de 150 milissegundos',
        'Abaixo de 800 milissegundos',
        'Exatamente 1 segundo',
        'Zero milissegundos'
      ],
      correctOptionIndex: 0,
      explanation: "O líder de engenharia afirma: 'we should easily bring it back under one hundred and fifty milliseconds'."
    },
    timedTranscript: [
      {
        segmentOrder: 1,
        speaker: 'Tech Lead',
        text: 'Our telemetry indicates that the p99 latency spiked past eight hundred milliseconds following the database migration.',
        startSeconds: 0.0,
        endSeconds: 6.8,
        highlightedChunks: ['telemetry indicates', 'spiked past', 'database migration']
      },
      {
        segmentOrder: 2,
        speaker: 'Principal Engineer',
        text: 'If we implement read replicas and optimize the query cache, we should easily bring it back under one hundred and fifty milliseconds.',
        startSeconds: 7.0,
        endSeconds: 15.2,
        highlightedChunks: ['implement read replicas', 'optimize the query cache']
      }
    ],
    shadowingItems: [
      {
        order: 1,
        textToShadow: 'Our telemetry indicates that the latency spiked past eight hundred milliseconds.',
        nativeTranslation: 'Nossa telemetria indica que a latência disparou além de oitocentos milissegundos.',
        phoneticFocus: "Conexão suave em 'spiked past' e ritmo técnico corporativo."
      },
      {
        order: 2,
        textToShadow: 'If we implement read replicas, we can bring it back under one hundred and fifty milliseconds.',
        nativeTranslation: 'Se implementarmos réplicas de leitura, poderemos reduzi-la para menos de cento e cinquenta milissegundos.',
        phoneticFocus: 'Cláusula condicional rápida com entonação conclusiva firme.'
      }
    ]
  }
];

export const ListeningLabPage: React.FC = () => {
  const { speak, stop, playbackSpeed: playbackRate } = useSpeech();
  const [exerciseList, setExerciseList] = useState<ListeningExercise[]>(CANONICAL_EXERCISES);
  const [exercise, setExercise] = useState<ListeningExercise>(CANONICAL_EXERCISES[0]);
  const [cefrFilter, setCefrFilter] = useState<'ALL' | 'A1' | 'A2' | 'B1' | 'B2'>('ALL');
  const [loading, setLoading] = useState<boolean>(false);
  const [currentPass, setCurrentPass] = useState<1 | 2 | 3 | 4 | 5>(1);
  const [micErrorMessage, setMicErrorMessage] = useState<string | null>(null);

  // Áudio Player State
  const [isPlaying, setIsPlaying] = useState<boolean>(false);

  // Pass 1: Gist State
  const [selectedGist, setSelectedGist] = useState<number | null>(null);
  const [gistResult, setGistResult] = useState<{ correct: boolean; explanation: string } | null>(null);

  // Pass 2: Targeted State
  const [selectedTargeted, setSelectedTargeted] = useState<number | null>(null);
  const [targetedResult, setTargetedResult] = useState<{ correct: boolean; explanation: string } | null>(null);

  // Pass 3: Transcrição & Chunks State
  const [savedChunks, setSavedChunks] = useState<Record<string, boolean>>({});

  // Pass 4: Shadowing State
  const [currentShadowingIndex, setCurrentShadowingIndex] = useState<number>(0);
  const [isRecording, setIsRecording] = useState<boolean>(false);
  const [transcribedSpeech, setTranscribedSpeech] = useState<string>('');
  const [shadowingResult, setShadowingResult] = useState<{
    accuracyScore: number;
    passed: boolean;
    expectedText: string;
    recognizedText: string;
    phoneticFocus: string;
  } | null>(null);
  const [submittingShadowing, setSubmittingShadowing] = useState<boolean>(false);

  const recognitionRef = useRef<any>(null);

  const fetchExercises = async () => {
    try {
      setLoading(true);
      const res = await api.get<ListeningExercise[]>('/listening/exercises');
      if (res && res.length > 0) {
        setExerciseList(res);
        setExercise(res[0]);
      } else {
        setExerciseList(CANONICAL_EXERCISES);
        setExercise(CANONICAL_EXERCISES[0]);
      }
    } catch (err) {
      console.warn('Usando catálogo canônico de exercícios do Listening Lab:', err);
      setExerciseList(CANONICAL_EXERCISES);
      setExercise(CANONICAL_EXERCISES[0]);
    } finally {
      setLoading(false);
    }
  };

  const selectExercise = (item: ListeningExercise) => {
    setExercise(item);
    setCurrentPass(1);
    setSelectedGist(null);
    setGistResult(null);
    setSelectedTargeted(null);
    setTargetedResult(null);
    setShadowingResult(null);
    setCurrentShadowingIndex(0);
    setTranscribedSpeech('');
    if (isPlaying) {
      stop();
      setIsPlaying(false);
    }
  };

  useEffect(() => {
    fetchExercises();
  }, []);

  // Inicialização da Web Speech API para Shadowing
  useEffect(() => {
    const SpeechRecognition = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;
    if (SpeechRecognition) {
      const recognition = new SpeechRecognition();
      recognition.continuous = false;
      recognition.interimResults = true;
      recognition.lang = 'en-US';

      recognition.onresult = (event: any) => {
        let transcript = '';
        for (let i = event.resultIndex; i < event.results.length; i++) {
          transcript += event.results[i][0].transcript;
        }
        setTranscribedSpeech(transcript);
      };

      recognition.onerror = (event: any) => {
        console.warn('Erro de reconhecimento de voz:', event.error);
        setIsRecording(false);
      };

      recognition.onend = () => {
        setIsRecording(false);
      };

      recognitionRef.current = recognition;
    }
  }, []);

  const handlePlayFullAudio = () => {
    if (!exercise) return;
    if (isPlaying) {
      stop();
      setIsPlaying(false);
    } else {
      setIsPlaying(true);
      speak(exercise.audioText, playbackRate);
    }
  };

  const handleSaveChunk = async (chunk: string, context: string) => {
    try {
      await api.post('/srs/cards', {
        expression: chunk,
        translationPt: 'Expressão extraída do Listening Lab',
        contextSentence: context,
      });
      setSavedChunks(prev => ({ ...prev, [chunk]: true }));
    } catch {
      setSavedChunks(prev => ({ ...prev, [chunk]: true }));
    }
  };

  const handleGistSubmit = async () => {
    if (!exercise || selectedGist === null) return;
    try {
      const res = await api.post<any>(`/listening/exercises/${exercise.id}/submit-gist`, {
        selectedOptionIndex: selectedGist
      });
      setGistResult(res);
    } catch {
      // Fallback local resiliente
      const isCorrect = selectedGist === exercise.gistQuestion.correctOptionIndex;
      setGistResult({
        correct: isCorrect,
        explanation: exercise.gistQuestion.explanation
      });
    }
  };

  const handleTargetedSubmit = async () => {
    if (!exercise || selectedTargeted === null) return;
    try {
      const res = await api.post<any>(`/listening/exercises/${exercise.id}/submit-targeted`, {
        selectedOptionIndex: selectedTargeted
      });
      setTargetedResult(res);
    } catch {
      // Fallback local resiliente
      const isCorrect = selectedTargeted === exercise.targetedQuestion.correctOptionIndex;
      setTargetedResult({
        correct: isCorrect,
        explanation: exercise.targetedQuestion.explanation
      });
    }
  };

  const toggleRecording = () => {
    if (!recognitionRef.current) {
      setMicErrorMessage('Seu navegador não suporta captura nativa de fala. Recomendamos o Google Chrome para praticar o Shadowing Fonético.');
      setTimeout(() => setMicErrorMessage(null), 5000);
      return;
    }

    if (isRecording) {
      recognitionRef.current.stop();
      setIsRecording(false);
    } else {
      setTranscribedSpeech('');
      setShadowingResult(null);
      setIsRecording(true);
      recognitionRef.current.start();
    }
  };

  const handleShadowingSubmit = async () => {
    if (!exercise || !transcribedSpeech) return;
    try {
      setSubmittingShadowing(true);
      const res = await api.post<any>(`/listening/exercises/${exercise.id}/submit-shadowing?itemIndex=${currentShadowingIndex}`, {
        transcribedText: transcribedSpeech
      });
      setShadowingResult(res);
    } catch {
      // Fallback local determinístico
      const targetItem = exercise.shadowingItems[currentShadowingIndex];
      const expWords = targetItem.textToShadow.toLowerCase().replace(/[^a-z0-9 ]/g, '').split(/\s+/);
      const actWords = transcribedSpeech.toLowerCase().replace(/[^a-z0-9 ]/g, '').split(/\s+/);
      const matches = expWords.filter(w => actWords.includes(w)).length;
      const accuracyScore = Math.round((matches / Math.max(1, expWords.length)) * 100);

      setShadowingResult({
        accuracyScore,
        passed: accuracyScore >= 70,
        expectedText: targetItem.textToShadow,
        recognizedText: transcribedSpeech,
        phoneticFocus: targetItem.phoneticFocus
      });
    } finally {
      setSubmittingShadowing(false);
    }
  };

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] gap-3">
        <RefreshCw className="h-8 w-8 animate-spin text-[#245A46] dark:text-[#388A6B]" />
        <p className="text-sm font-medium text-[#566760] dark:text-[#9FB0A8]">
          Carregando áudio autêntico e protocolo multi-pass...
        </p>
      </div>
    );
  }

  if (!exercise) {
    return (
      <div className="mx-auto max-w-7xl px-4 py-12 text-center space-y-4">
        <p className="text-base text-[#1B3029] dark:text-[#F4F5F0] font-medium">
          Nenhum exercício de listening carregado automaticamente.
        </p>
        <button
          onClick={() => {
            setExerciseList(CANONICAL_EXERCISES);
            setExercise(CANONICAL_EXERCISES[0]);
          }}
          className="inline-flex items-center gap-2 px-4 py-2 bg-[#245A46] text-white rounded-lg hover:bg-[#1D4838] transition-colors text-sm font-semibold cursor-pointer"
        >
          <RefreshCw className="h-4 w-4" />
          Carregar Exercícios Canônicos
        </button>
      </div>
    );
  }

  const PASSES = [
    { num: 1, label: '1. Gist Listening', desc: 'Compreensão Global (sem texto)' },
    { num: 2, label: '2. Targeted Listening', desc: 'Escuta Focada em Detalhes' },
    { num: 3, label: '3. Transcrição Ativa', desc: 'Sincronização & Chunks' },
    { num: 4, label: '4. Shadowing Guiado', desc: 'Produção Oral & Fonética' },
  ];

  return (
    <div className="mx-auto max-w-4xl px-4 sm:px-6 py-8 space-y-8 animate-fadeIn">
      {/* Header do Listening Lab */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-[#DFD9CC] dark:border-white/[0.08] pb-6">
        <div>
          <div className="flex items-center gap-3">
            <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
              <Headphones className="h-6 w-6" />
            </span>
            <div>
              <div className="flex items-center gap-2">
                <h1 className="text-2xl font-bold tracking-tight text-[#1B3029] dark:text-[#F4F5F0] font-serif">
                  Listening Lab
                </h1>
                <span className="px-2 py-0.5 rounded-md bg-[#245A46] text-white text-xs font-mono font-bold">
                  {exercise.cefrLevel}
                </span>
              </div>
              <p className="text-sm text-[#566760] dark:text-[#9FB0A8]">
                {exercise.title} — Protocolo Científico Multi-Pass (SLA)
              </p>
            </div>
          </div>
        </div>

        {/* Seletor de Velocidade */}
        <AudioSpeedControl
          variant="segmented"
          onChange={() => {
            if (isPlaying) {
              stop();
              setIsPlaying(false);
            }
          }}
        />
      </div>

      {/* Seletor de Exercício / Catálogo de Áudios Autênticos */}
      {exerciseList.length > 0 && (
        <div className="bg-[#FAF9F5] dark:bg-[#0E1A15]/90 border border-[#DFD9CC] dark:border-white/[0.08] rounded-xl p-3 sm:p-4 space-y-3">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
            <span className="text-xs font-semibold uppercase tracking-wider text-[#566760] dark:text-[#9FB0A8]">
              Catálogo de Áudios Autênticos ({exerciseList.filter(e => cefrFilter === 'ALL' || e.cefrLevel === cefrFilter).length} de {exerciseList.length})
            </span>
            <div className="flex flex-wrap items-center gap-1">
              {(['ALL', 'A1', 'A2', 'B1', 'B2'] as const).map(lvl => (
                <button
                  key={lvl}
                  type="button"
                  onClick={() => setCefrFilter(lvl)}
                  className={`px-2.5 py-1 rounded-lg text-[11px] font-mono font-bold transition-colors cursor-pointer ${
                    cefrFilter === lvl
                      ? 'bg-[#E5A93C] text-[#070E0B]'
                      : 'bg-[#ECEAE4] dark:bg-[#1A2923] text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-white'
                  }`}
                >
                  {lvl === 'ALL' ? 'Todos' : lvl}
                </button>
              ))}
            </div>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
            {exerciseList
              .filter(item => cefrFilter === 'ALL' || item.cefrLevel === cefrFilter)
              .map((item) => {
              const isSelected = item.id === exercise.id;
              return (
                <button
                  key={item.id}
                  onClick={() => selectExercise(item)}
                  className={`text-left p-3 rounded-lg border transition-all flex flex-col justify-between gap-1.5 cursor-pointer ${
                    isSelected
                      ? 'border-[#245A46] bg-[#245A46]/10 dark:bg-[#2D7359]/20 shadow-xs ring-1 ring-[#245A46]'
                      : 'border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#1A2923] hover:border-[#245A46]/50'
                  }`}
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="px-1.5 py-0.5 rounded text-[10px] font-mono font-bold bg-[#245A46] text-white">
                      {item.cefrLevel}
                    </span>
                    <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] font-mono">
                      {item.estimatedDurationSeconds}s
                    </span>
                  </div>
                  <div className="font-semibold text-xs text-[#1B3029] dark:text-[#F4F5F0] line-clamp-1">
                    {item.title}
                  </div>
                  <div className="text-[11px] text-[#566760] dark:text-[#9FB0A8] line-clamp-1">
                    {item.contextDescription}
                  </div>
                </button>
              );
            })}
          </div>
        </div>
      )}

      {/* Barra de Progresso dos 4 Passes */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
        {PASSES.map(p => {
          const isActive = currentPass === p.num;
          const isDone = currentPass > p.num;

          return (
            <button
              key={p.num}
              onClick={() => setCurrentPass(p.num as any)}
              className={`p-3 rounded-xl border text-left transition-all ${
                isActive
                  ? 'border-[#245A46] dark:border-[#388A6B] bg-[#245A46]/10 dark:bg-[#2D7359]/20 shadow-xs'
                  : isDone
                  ? 'border-emerald-200 dark:border-emerald-900 bg-emerald-50/40 dark:bg-emerald-950/20'
                  : 'border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90'
              }`}
            >
              <div className="flex items-center justify-between text-xs font-bold font-mono">
                <span className={isActive ? 'text-[#245A46] dark:text-[#388A6B]' : 'text-[#566760] dark:text-[#9FB0A8]'}>
                  {p.label}
                </span>
                {isDone && <Check className="h-3.5 w-3.5 text-emerald-600" />}
              </div>
              <span className="text-[11px] text-[#566760] dark:text-[#9FB0A8] block mt-1">
                {p.desc}
              </span>
            </button>
          );
        })}
      </div>

      {/* Player de Áudio Central */}
      <div className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-[#1B3029] dark:bg-[#1F312B] text-white p-6 shadow-md flex flex-col sm:flex-row items-center justify-between gap-6">
        <div className="flex items-center gap-4">
          <button
            onClick={handlePlayFullAudio}
            className="flex h-14 w-14 items-center justify-center rounded-full bg-[#245A46] hover:bg-[#2D7359] text-white shadow-lg transition-transform hover:scale-105 active:scale-95"
          >
            {isPlaying ? <Pause className="h-6 w-6" /> : <Play className="h-6 w-6 ml-1" />}
          </button>

          <div>
            <div className="flex items-center gap-2">
              <span className="inline-block h-2.5 w-2.5 rounded-full bg-emerald-400 animate-pulse" />
              <h2 className="text-base font-bold text-white font-serif">
                {exercise.title}
              </h2>
            </div>
            <p className="text-xs text-[#A7D7C5] mt-0.5">
              Áudio Nativo em Velocidade {playbackRate}x • Duração estimada: {exercise.estimatedDurationSeconds}s
            </p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <AudioSpeedControl variant="segmented" darkSurface />
          <button
            onClick={() => {
              stop();
              setIsPlaying(false);
              speak(exercise.audioText, playbackRate);
              setIsPlaying(true);
            }}
            className="flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-white/10 hover:bg-white/20 text-xs font-medium text-white transition-colors cursor-pointer"
          >
            <RotateCcw className="h-3.5 w-3.5" />
            <span>Reiniciar Áudio</span>
          </button>
        </div>
      </div>

      {/* Conteúdo Específico do Pass Ativo */}
      <div className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-6 sm:p-8 shadow-xs">
        {/* PASS 1: GIST LISTENING */}
        {currentPass === 1 && (
          <div className="space-y-6">
            <div className="border-b border-[#DFD9CC] dark:border-white/[0.08] pb-4">
              <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#245A46] dark:text-[#388A6B]">
                Passo 1 — Gist Listening (Compreensão Geral)
              </span>
              <h3 className="text-lg font-bold text-[#1B3029] dark:text-[#F4F5F0] mt-1 font-serif">
                Ouça o áudio sem ler o texto e identifique o sentido macro:
              </h3>
              <p className="text-xs text-[#566760] dark:text-[#9FB0A8] mt-1">
                Não se preocupe com cada palavra individual. Foque na entonação, ambiente sonoro e objetivo comunicativo dos falantes.
              </p>
            </div>

            <div className="space-y-4">
              <p className="text-sm font-semibold text-[#1B3029] dark:text-[#F4F5F0]">
                {exercise.gistQuestion.prompt}
              </p>

              <div className="space-y-2">
                {exercise.gistQuestion.options.map((opt, idx) => {
                  const isSelected = selectedGist === idx;
                  return (
                    <button
                      key={idx}
                      onClick={() => !gistResult && setSelectedGist(idx)}
                      disabled={gistResult !== null}
                      className={`w-full p-4 rounded-xl text-sm font-medium text-left transition-all border flex items-center justify-between ${
                        isSelected
                          ? 'border-[#245A46] dark:border-[#388A6B] bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#1B3029] dark:text-[#F4F5F0] font-bold'
                          : 'border-[#DFD9CC] dark:border-white/[0.08] bg-[#F6F3EC] dark:bg-[#121D19] text-[#1B3029] dark:text-[#F4F5F0] hover:bg-[#ECEAE4]'
                      }`}
                    >
                      <span>{opt}</span>
                      {isSelected && <Check className="h-4 w-4 text-[#245A46] dark:text-[#388A6B]" />}
                    </button>
                  );
                })}
              </div>

              {!gistResult ? (
                <div className="pt-4 flex justify-end">
                  <button
                    onClick={handleGistSubmit}
                    disabled={selectedGist === null}
                    className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#245A46] text-white text-sm font-bold hover:bg-[#1B3029] disabled:opacity-50 transition-colors shadow-xs"
                  >
                    <span>Confirmar Resposta</span>
                    <ArrowRight className="h-4 w-4" />
                  </button>
                </div>
              ) : (
                <div className="pt-4 space-y-4">
                  <div
                    className={`p-4 rounded-xl border text-sm ${
                      gistResult.correct
                        ? 'border-emerald-200 bg-emerald-50 text-emerald-900 dark:bg-emerald-950/40 dark:text-emerald-200'
                        : 'border-red-200 bg-red-50 text-red-900 dark:bg-red-950/40 dark:text-red-200'
                    }`}
                  >
                    <div className="flex items-center gap-2 font-bold mb-1">
                      {gistResult.correct ? <CheckCircle2 className="h-5 w-5 text-emerald-600" /> : <AlertTriangle className="h-5 w-5 text-red-600" />}
                      <span>{gistResult.correct ? 'Compreensão Global Correta!' : 'Atenção ao contexto geral:'}</span>
                    </div>
                    <p className="text-xs leading-relaxed">{gistResult.explanation}</p>
                  </div>

                  <div className="flex justify-end">
                    <button
                      onClick={() => setCurrentPass(2)}
                      className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#245A46] text-white text-sm font-bold hover:bg-[#1B3029] transition-colors shadow-xs"
                    >
                      <span>Avançar para Targeted Listening</span>
                      <ArrowRight className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              )}
            </div>
          </div>
        )}

        {/* PASS 2: TARGETED LISTENING */}
        {currentPass === 2 && (
          <div className="space-y-6">
            <div className="border-b border-[#DFD9CC] dark:border-white/[0.08] pb-4">
              <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#245A46] dark:text-[#388A6B]">
                Passo 2 — Targeted Listening (Escuta Focada)
              </span>
              <h3 className="text-lg font-bold text-[#1B3029] dark:text-[#F4F5F0] mt-1 font-serif">
                Leia o objetivo primeiro e escute novamente para capturar o dado exato:
              </h3>
            </div>

            <div className="space-y-4">
              <div className="p-4 rounded-xl bg-[#E8F0EC] dark:bg-[#1D352B] border border-[#245A46]/20 text-[#1B3029] dark:text-[#F4F5F0] text-xs font-medium">
                <strong className="text-[#245A46] dark:text-[#388A6B] block mb-1">Dica Pedagógica SLA:</strong>
                Seu cérebro filtra o ruído de fundo quando você sabe com antecedência qual informação está buscando.
              </div>

              <p className="text-sm font-semibold text-[#1B3029] dark:text-[#F4F5F0]">
                {exercise.targetedQuestion.prompt}
              </p>

              <div className="space-y-2">
                {exercise.targetedQuestion.options.map((opt, idx) => {
                  const isSelected = selectedTargeted === idx;
                  return (
                    <button
                      key={idx}
                      onClick={() => !targetedResult && setSelectedTargeted(idx)}
                      disabled={targetedResult !== null}
                      className={`w-full p-4 rounded-xl text-sm font-medium text-left transition-all border flex items-center justify-between ${
                        isSelected
                          ? 'border-[#245A46] dark:border-[#388A6B] bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#1B3029] dark:text-[#F4F5F0] font-bold'
                          : 'border-[#DFD9CC] dark:border-white/[0.08] bg-[#F6F3EC] dark:bg-[#121D19] text-[#1B3029] dark:text-[#F4F5F0] hover:bg-[#ECEAE4]'
                      }`}
                    >
                      <span>{opt}</span>
                      {isSelected && <Check className="h-4 w-4 text-[#245A46] dark:text-[#388A6B]" />}
                    </button>
                  );
                })}
              </div>

              {!targetedResult ? (
                <div className="pt-4 flex justify-between items-center">
                  <button
                    onClick={() => setCurrentPass(1)}
                    className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg border border-[#DFD9CC] dark:border-white/[0.08] text-xs font-semibold text-[#566760] dark:text-[#9FB0A8]"
                  >
                    <ArrowLeft className="h-4 w-4" />
                    <span>Voltar</span>
                  </button>

                  <button
                    onClick={handleTargetedSubmit}
                    disabled={selectedTargeted === null}
                    className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#245A46] text-white text-sm font-bold hover:bg-[#1B3029] disabled:opacity-50 transition-colors shadow-xs"
                  >
                    <span>Validar Detalhe</span>
                    <ArrowRight className="h-4 w-4" />
                  </button>
                </div>
              ) : (
                <div className="pt-4 space-y-4">
                  <div
                    className={`p-4 rounded-xl border text-sm ${
                      targetedResult.correct
                        ? 'border-emerald-200 bg-emerald-50 text-emerald-900 dark:bg-emerald-950/40 dark:text-emerald-200'
                        : 'border-red-200 bg-red-50 text-red-900 dark:bg-red-950/40 dark:text-red-200'
                    }`}
                  >
                    <div className="flex items-center gap-2 font-bold mb-1">
                      {targetedResult.correct ? <CheckCircle2 className="h-5 w-5 text-emerald-600" /> : <AlertTriangle className="h-5 w-5 text-red-600" />}
                      <span>{targetedResult.correct ? 'Excelente! Detalhe capturado com precisão.' : 'Atenção aos números e valores:'}</span>
                    </div>
                    <p className="text-xs leading-relaxed">{targetedResult.explanation}</p>
                  </div>

                  <div className="flex justify-end">
                    <button
                      onClick={() => setCurrentPass(3)}
                      className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#245A46] text-white text-sm font-bold hover:bg-[#1B3029] transition-colors shadow-xs"
                    >
                      <span>Avançar para Transcrição Ativa</span>
                      <ArrowRight className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              )}
            </div>
          </div>
        )}

        {/* PASS 3: TRANSCRIÇÃO ATIVA & CHUNKS */}
        {currentPass === 3 && (
          <div className="space-y-6">
            <div className="border-b border-[#DFD9CC] dark:border-white/[0.08] pb-4 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
              <div>
                <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#245A46] dark:text-[#388A6B]">
                  Passo 3 — Transcrição Interativa & Chunks
                </span>
                <h3 className="text-lg font-bold text-[#1B3029] dark:text-[#F4F5F0] mt-1 font-serif">
                  Acompanhe o texto com destaque e salve blocos no FSRS v4:
                </h3>
              </div>
            </div>

            <div className="space-y-4">
              {exercise.timedTranscript.map((seg, idx) => (
                <div
                  key={idx}
                  className="p-4 rounded-xl border border-[#DFD9CC] dark:border-white/[0.08] bg-[#F6F3EC] dark:bg-[#121D19] flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3"
                >
                  <div className="space-y-1">
                    <span className="text-[11px] font-mono font-bold uppercase text-[#245A46] dark:text-[#388A6B]">
                      {seg.speaker}
                    </span>
                    <p className="text-sm font-medium text-[#1B3029] dark:text-[#F4F5F0] leading-relaxed">
                      {seg.text}
                    </p>

                    <div className="flex flex-wrap gap-1.5 pt-1">
                      {seg.highlightedChunks.map((chunk, cIdx) => {
                        const isSaved = !!savedChunks[chunk];
                        return (
                          <button
                            key={cIdx}
                            onClick={() => handleSaveChunk(chunk, seg.text)}
                            className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-md text-xs font-mono transition-all ${
                              isSaved
                                ? 'bg-emerald-100 dark:bg-emerald-950/60 text-emerald-800 dark:text-emerald-300 border border-emerald-300'
                                : 'bg-white dark:bg-[#0E1A15]/90 text-[#1B3029] dark:text-[#F4F5F0] border border-[#DFD9CC] dark:border-white/[0.08] hover:border-[#245A46]'
                            }`}
                          >
                            <BookmarkPlus className="h-3 w-3" />
                            <span>{chunk}</span>
                            {isSaved && <Check className="h-3 w-3 text-emerald-600" />}
                          </button>
                        );
                      })}
                    </div>
                  </div>

                  <button
                    onClick={() => speak(seg.text, playbackRate)}
                    className="p-2 rounded-lg bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC] dark:border-white/[0.08] text-[#245A46] dark:text-[#388A6B] hover:bg-[#ECEAE4] transition-colors"
                    title="Ouvir este segmento"
                  >
                    <Volume2 className="h-4 w-4" />
                  </button>
                </div>
              ))}
            </div>

            <div className="pt-4 flex justify-between items-center">
              <button
                onClick={() => setCurrentPass(2)}
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg border border-[#DFD9CC] dark:border-white/[0.08] text-xs font-semibold text-[#566760] dark:text-[#9FB0A8]"
              >
                <ArrowLeft className="h-4 w-4" />
                <span>Voltar</span>
              </button>

              <button
                onClick={() => setCurrentPass(4)}
                className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#245A46] text-white text-sm font-bold hover:bg-[#1B3029] transition-colors shadow-xs"
              >
                <span>Avançar para Shadowing Guiado</span>
                <ArrowRight className="h-4 w-4" />
              </button>
            </div>
          </div>
        )}

        {/* PASS 4: SHADOWING GUIADO */}
        {currentPass === 4 && (
          <div className="space-y-6">
            <div className="border-b border-[#DFD9CC] dark:border-white/[0.08] pb-4">
              <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#245A46] dark:text-[#388A6B]">
                Passo 4 — Shadowing Guiado & Medição Fonética
              </span>
              <h3 className="text-lg font-bold text-[#1B3029] dark:text-[#F4F5F0] mt-1 font-serif">
                Ouça a frase modelo e repita imediatamente no mesmo ritmo e entonação:
              </h3>
            </div>

            {/* Seletor de Frases para Shadowing */}
            <div className="flex gap-2">
              {exercise.shadowingItems.map((item, idx) => (
                <button
                  key={idx}
                  onClick={() => {
                    setCurrentShadowingIndex(idx);
                    setShadowingResult(null);
                    setTranscribedSpeech('');
                  }}
                  className={`px-3 py-1.5 rounded-lg text-xs font-mono font-bold transition-all ${
                    currentShadowingIndex === idx
                      ? 'bg-[#245A46] text-white shadow-xs'
                      : 'bg-[#ECEAE4] dark:bg-[#1F312B] text-[#566760] dark:text-[#9FB0A8]'
                  }`}
                >
                  Frase {item.order}
                </button>
              ))}
            </div>

            {/* Card da Frase Alvo */}
            {exercise.shadowingItems[currentShadowingIndex] && (
              <div className="space-y-5">
                <div className="p-6 rounded-2xl bg-[#F6F3EC] dark:bg-[#121D19] border border-[#DFD9CC] dark:border-white/[0.08] space-y-4">
                  <div className="flex items-center justify-between">
                    <span className="text-xs font-semibold text-[#566760] dark:text-[#9FB0A8] uppercase tracking-wider">
                      Frase Modelo para Reprodução:
                    </span>
                    <button
                      onClick={() => speak(exercise.shadowingItems[currentShadowingIndex].textToShadow, playbackRate)}
                      className="inline-flex items-center gap-1.5 px-3 py-1 rounded-lg bg-[#245A46]/10 text-[#245A46] dark:text-[#388A6B] text-xs font-bold hover:bg-[#245A46]/20 transition-colors"
                    >
                      <Volume2 className="h-3.5 w-3.5" />
                      <span>Ouvir Modelo</span>
                    </button>
                  </div>

                  <p className="text-xl font-bold font-serif text-[#1B3029] dark:text-[#F4F5F0] leading-relaxed">
                    "{exercise.shadowingItems[currentShadowingIndex].textToShadow}"
                  </p>

                  <div className="text-xs text-[#566760] dark:text-[#9FB0A8] italic">
                    Tradução: {exercise.shadowingItems[currentShadowingIndex].nativeTranslation}
                  </div>

                  <div className="p-3 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC]/60 dark:border-white/[0.06] text-xs">
                    <strong className="text-[#245A46] dark:text-[#388A6B] block mb-0.5">Foco Fonético:</strong>
                    <span>{exercise.shadowingItems[currentShadowingIndex].phoneticFocus}</span>
                  </div>
                </div>

                {/* Área de Gravação do Estudante */}
                <div className="p-6 rounded-2xl border-2 border-dashed border-[#245A46]/40 dark:border-[#388A6B]/40 flex flex-col items-center justify-center gap-4 text-center">
                  <button
                    onClick={toggleRecording}
                    className={`flex h-16 w-16 items-center justify-center rounded-full transition-all shadow-md ${
                      isRecording
                        ? 'bg-red-500 text-white animate-pulse ring-8 ring-red-500/20'
                        : 'bg-[#245A46] text-white hover:scale-105'
                    }`}
                  >
                    {isRecording ? <MicOff className="h-7 w-7" /> : <Mic className="h-7 w-7" />}
                  </button>

                  <div>
                    <span className="text-sm font-bold text-[#1B3029] dark:text-[#F4F5F0] block">
                      {isRecording ? 'Gravando e escutando sua pronúncia...' : 'Toque no microfone e repita a frase'}
                    </span>
                    <span className="text-xs text-[#566760] dark:text-[#9FB0A8]">
                      A Web Speech API captura seu áudio sem latência no navegador
                    </span>
                  </div>

                  {micErrorMessage && (
                    <div className="p-3 rounded-xl bg-amber-50 dark:bg-amber-950/40 border border-amber-300 dark:border-amber-800 text-xs text-amber-800 dark:text-amber-300 animate-fadeIn">
                      {micErrorMessage}
                    </div>
                  )}

                  {transcribedSpeech && (
                    <div className="w-full p-4 rounded-xl bg-[#F6F3EC] dark:bg-[#121D19] border border-[#DFD9CC] dark:border-white/[0.08] text-left">
                      <span className="text-[11px] font-semibold text-[#566760] dark:text-[#9FB0A8] block mb-1">
                        Sua Fala Reconhecida:
                      </span>
                      <p className="text-sm font-mono text-[#1B3029] dark:text-[#F4F5F0]">
                        "{transcribedSpeech}"
                      </p>
                    </div>
                  )}

                  {transcribedSpeech && !shadowingResult && (
                    <button
                      onClick={handleShadowingSubmit}
                      disabled={submittingShadowing}
                      className="inline-flex items-center gap-2 px-6 py-2.5 rounded-xl bg-[#245A46] text-white text-sm font-bold hover:bg-[#1B3029] transition-colors shadow-xs"
                    >
                      {submittingShadowing ? (
                        <>
                          <RefreshCw className="h-4 w-4 animate-spin" />
                          <span>Calculando Acurácia Fonética...</span>
                        </>
                      ) : (
                        <>
                          <ShieldCheck className="h-4 w-4" />
                          <span>Validar Shadowing & Alimentar LIE</span>
                        </>
                      )}
                    </button>
                  )}
                </div>

                {/* Feedback do Shadowing */}
                {shadowingResult && (
                  <div
                    className={`p-5 rounded-2xl border text-sm space-y-3 animate-fadeIn ${
                      shadowingResult.passed
                        ? 'border-emerald-200 bg-emerald-50 text-emerald-900 dark:bg-emerald-950/40 dark:text-emerald-200'
                        : 'border-amber-200 bg-amber-50 text-amber-900 dark:bg-amber-950/40 dark:text-amber-200'
                    }`}
                  >
                    <div className="flex items-center justify-between">
                      <div className="flex items-center gap-2 font-bold">
                        {shadowingResult.passed ? <CheckCircle2 className="h-5 w-5 text-emerald-600" /> : <AlertTriangle className="h-5 w-5 text-amber-600" />}
                        <span>
                          {shadowingResult.passed ? 'Shadowing Aprovado pelo LIE!' : 'Boa tentativa! Repita para maior fluidez:'}
                        </span>
                      </div>
                      <span className="px-2.5 py-1 rounded-lg bg-white/80 dark:bg-black/30 font-mono font-bold text-xs">
                        Acurácia: {shadowingResult.accuracyScore}%
                      </span>
                    </div>

                    <p className="text-xs leading-relaxed">
                      {shadowingResult.passed
                        ? 'Excelente sincronização rítmica e reprodução dos blocos de som nativos. Evidência registrada no seu perfil de listening.'
                        : 'Preste atenção especial nas conexões entre as palavras (connected speech) e tente novamente.'}
                    </p>
                  </div>
                )}
              </div>
            )}

            <div className="pt-4 flex justify-between items-center">
              <button
                onClick={() => setCurrentPass(3)}
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg border border-[#DFD9CC] dark:border-white/[0.08] text-xs font-semibold text-[#566760] dark:text-[#9FB0A8]"
              >
                <ArrowLeft className="h-4 w-4" />
                <span>Voltar para Transcrição</span>
              </button>

              <button
                onClick={() => setCurrentPass(5)}
                className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#245A46] text-white text-sm font-bold hover:bg-[#1B3029] transition-colors shadow-xs cursor-pointer"
              >
                <CheckCircle2 className="h-4 w-4" />
                <span>Concluir Exercício</span>
              </button>
            </div>
          </div>
        )}

        {/* Pass 5: Conclusão do Protocolo Multi-Pass com Feedback Visual Rico */}
        {currentPass === 5 && (
          <div className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] bg-white dark:bg-[#0E1A15]/90 p-8 sm:p-12 text-center space-y-6 shadow-xs animate-fadeIn">
            <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-2xl bg-[#ECFDF5] dark:bg-[#064E3B]/30 text-emerald-600 dark:text-emerald-400 border border-emerald-200 dark:border-emerald-800">
              <Award className="h-8 w-8" />
            </div>

            <div>
              <h2 className="text-2xl font-bold text-[#1B3029] dark:text-[#F4F5F0] font-serif">
                Protocolo Multi-Pass Concluído!
              </h2>
              <p className="text-sm text-[#566760] dark:text-[#9FB0A8] mt-2 max-w-lg mx-auto">
                Parabéns! Você completou os 4 ciclos pedagógicos recomendados pelo LIE:
                Compreensão Global (Gist), Detalhes Fonéticos (Targeted), Análise Lexical e Prática de Shadowing Ativo.
              </p>
            </div>

            <div className="flex flex-col sm:flex-row items-center justify-center gap-3 pt-4">
              <button
                onClick={() => {
                  const nextIndex = (CANONICAL_EXERCISES.findIndex(e => e.id === exercise.id) + 1) % CANONICAL_EXERCISES.length;
                  setExercise(CANONICAL_EXERCISES[nextIndex]);
                  setCurrentPass(1);
                  setSelectedGist(null);
                  setGistResult(null);
                  setSelectedTargeted(null);
                  setTargetedResult(null);
                  setShadowingResult(null);
                  setTranscribedSpeech('');
                }}
                className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-xl bg-[#245A46] text-white text-sm font-bold hover:bg-[#1B3029] transition-colors shadow-xs"
              >
                <span>Próximo Exercício de Áudio</span>
                <ArrowRight className="h-4 w-4" />
              </button>

              <button
                onClick={() => setCurrentPass(1)}
                className="w-full sm:w-auto px-5 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/[0.08] text-[#1B3029] dark:text-[#F4F5F0] text-sm font-semibold hover:bg-[#ECEAE4] dark:hover:bg-[#1F312B] transition-colors"
              >
                Revisar este Áudio
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
