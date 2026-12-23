import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../../api/client';
import { useAuthStore } from '../../store/authStore';
import { useThemeStore } from '../../store/themeStore';
import { useSpeech } from '../../hooks/useSpeech';
import { AudioSpeedControl } from '../../components/audio/AudioSpeedControl';
import { LinguisticFeedbackPanel } from '../../components/feedback/LinguisticFeedbackPanel';
import { CefrLevel, LinguisticFeedback } from '../../types';
import {
  CheckCircle2,
  Volume2,
  ArrowRight,
  Sun,
  Moon,
  Headphones,
  BookOpen,
  Layers,
  Award,
  Compass,
  ShieldCheck,
  PenTool,
  Loader2,
  Sparkles
} from 'lucide-react';

interface DiagnosticQuestion {
  id: number;
  category: 'LISTENING' | 'READING' | 'GRAMMAR_IN_USE';
  targetCefr: CefrLevel;
  prompt: string;
  contextText?: string;
  audioSimulationText?: string;
  isPragmatic?: boolean;
  options: {
    label: string;
    points: number;
    isCorrect: boolean;
  }[];
}

const QUESTIONS: DiagnosticQuestion[] = [
  // --- MÓDULO 1: LISTENING COMPREHENSION (Áudio Nativo) ---
  {
    id: 1,
    category: 'LISTENING',
    targetCefr: 'A1',
    prompt: 'Ouça o áudio e identifique qual é o pedido exato do cliente:',
    audioSimulationText: 'Hello! I would like to have a large cappuccino with oat milk, and a chocolate croissant, please.',
    options: [
      { label: 'Um cappuccino grande com leite de aveia e um croissant de chocolate.', points: 3, isCorrect: true },
      { label: 'Um expresso pequeno com leite integral e um bolo de baunilha.', points: 0, isCorrect: false },
      { label: 'Um chá preto com limão e uma fatia de torta.', points: 0, isCorrect: false },
      { label: 'Dois cafés gelados sem açúcar para viagem.', points: 0, isCorrect: false },
    ],
  },
  {
    id: 2,
    category: 'LISTENING',
    targetCefr: 'A2',
    prompt: 'Ouça o anúncio na estação de trem e responda: O que os passageiros para Oxford devem fazer?',
    audioSimulationText: 'Attention passengers on platform four. The twelve forty-five service to Oxford has been delayed by fifteen minutes. Please remain on platform four.',
    options: [
      { label: 'Permanecer na plataforma 4, pois o trem para Oxford está atrasado 15 minutos.', points: 3, isCorrect: true },
      { label: 'Mudar imediatamente para a plataforma 12 devido ao cancelamento do trem.', points: 0, isCorrect: false },
      { label: 'Embarcar no trem para Cambridge que acabou de chegar.', points: 0, isCorrect: false },
      { label: 'Procurar o balcão de atendimento para reembolso do bilhete.', points: 0, isCorrect: false },
    ],
  },
  {
    id: 3,
    category: 'LISTENING',
    targetCefr: 'B1',
    isPragmatic: true,
    prompt: 'Ouça a mensagem de voz e identifique a intenção comunicativa de David:',
    audioSimulationText: 'Hi Sarah, it is David. I was just wondering if you might have a moment before tomorrow morning’s presentation to run through the second slide together. No pressure, only if you are around!',
    options: [
      { label: 'Fazer um pedido educado de revisão rápida do slide 2, atenuando a urgência por cortesia profissional.', points: 4, isCorrect: true },
      { label: 'Informar Sarah que a apresentação de amanhã de manhã foi cancelada pelo cliente.', points: 0, isCorrect: false },
      { label: 'Reclamar de forma agressiva sobre erros encontrados no primeiro slide.', points: 0, isCorrect: false },
      { label: 'Convidar Sarah para um almoço de equipe na sexta-feira.', points: 0, isCorrect: false },
    ],
  },
  {
    id: 4,
    category: 'LISTENING',
    targetCefr: 'B2',
    isPragmatic: true,
    prompt: 'Ouça a fala de um executivo durante uma reunião estratégica e deduza seu posicionamento:',
    audioSimulationText: 'While I take on board your enthusiasm for aggressive market expansion, we simply cannot afford to overlook the liquidity risks highlighted in the auditor’s quarterly forecast. Let’s proceed, but with substantial caution.',
    options: [
      { label: 'Ele reconhece o otimismo da proposta, mas impõe cautela devido a riscos reais de liquidez relatados pelo auditor.', points: 4, isCorrect: true },
      { label: 'Ele rejeita totalmente a ideia de expansão e exige a demissão imediata da equipe de auditoria.', points: 0, isCorrect: false },
      { label: 'Ele autoriza gastos ilimitados sem qualquer necessidade de verificação financeira.', points: 0, isCorrect: false },
      { label: 'Ele não se importa com riscos de liquidez, desde que a expansão ocorra nesta semana.', points: 0, isCorrect: false },
    ],
  },

  // --- MÓDULO 2: READING & PRAGMATIC INFERENCE ---
  {
    id: 5,
    category: 'READING',
    targetCefr: 'A1',
    prompt: 'Leia a mensagem de texto e identifique o horário e local do encontro:',
    contextText: '"Hey Lucas! Let\'s meet outside the library at 5:30 PM. Don\'t forget to bring your laptop. See you soon!"',
    options: [
      { label: 'Às 17h30 em frente à biblioteca.', points: 3, isCorrect: true },
      { label: 'Às 15h00 dentro da cafeteria.', points: 0, isCorrect: false },
      { label: 'Às 17h00 na estação de metrô.', points: 0, isCorrect: false },
      { label: 'Às 18h30 na sala de informática.', points: 0, isCorrect: false },
    ],
  },
  {
    id: 6,
    category: 'READING',
    targetCefr: 'A2',
    prompt: 'Leia o e-mail de onboarding e identifique qual é a primeira ação prioritária exigida:',
    contextText: '"Welcome to the team, Julia! Before you start your project orientation on Wednesday, please make sure to complete your security badge registration online by Monday at 5 PM."',
    options: [
      { label: 'Concluir o cadastro online do crachá de segurança até segunda-feira às 17h.', points: 3, isCorrect: true },
      { label: 'Iniciar a orientação do projeto na segunda-feira pela manhã.', points: 0, isCorrect: false },
      { label: 'Apresentar-se à recepção do edifício na quarta-feira sem documentos.', points: 0, isCorrect: false },
      { label: 'Enviar um e-mail para todos os membros da equipe agendando reuniões.', points: 0, isCorrect: false },
    ],
  },
  {
    id: 7,
    category: 'READING',
    targetCefr: 'B1',
    prompt: 'Qual é o argumento central sustentado pelo autor no trecho sobre trabalho assíncrono?',
    contextText: '"The myth that immediate responses equate to productivity is crumbling. Organizations that embrace asynchronous communication allow their professionals deeper focus, resulting in higher quality output rather than a frantic race to clear inboxes."',
    options: [
      { label: 'A comunicação assíncrona favorece o foco profundo e entregas de maior qualidade, desmistificando a pressa por respostas imediatas.', points: 4, isCorrect: true },
      { label: 'Profissionais que respondem a e-mails instantaneamente são sempre os mais produtivos da empresa.', points: 0, isCorrect: false },
      { label: 'O trabalho remoto deve ser banido porque impede respostas em tempo real.', points: 0, isCorrect: false },
      { label: 'As empresas devem exigir que os funcionários limpem suas caixas de entrada a cada hora.', points: 0, isCorrect: false },
    ],
  },
  {
    id: 8,
    category: 'READING',
    targetCefr: 'B2',
    isPragmatic: true,
    prompt: 'Analise o tom e o subtexto da resposta formal abaixo. O que a oração "I would hesitate to commit..." realmente comunica?',
    contextText: '"Dear Mr. Jenkins, while we genuinely appreciate your ambitious proposal for the joint venture, I would hesitate to commit our technical resources until the regulatory framework in your jurisdiction has been fully clarified."',
    options: [
      { label: 'Uma recusa diplomática provisória: a empresa não alocará recursos técnicos enquanto não houver clareza jurídica e regulatória.', points: 4, isCorrect: true },
      { label: 'Uma aceitação irrestrita e imediata de todos os termos da proposta.', points: 0, isCorrect: false },
      { label: 'Uma reclamação sobre falta de entusiasmo por parte do senhor Jenkins.', points: 0, isCorrect: false },
      { label: 'Um pedido de demissão por parte do signatário da carta.', points: 0, isCorrect: false },
    ],
  },

  // --- MÓDULO 3: LÉXICO-GRAMÁTICA & CHUNKS EM USO ---
  {
    id: 9,
    category: 'GRAMMAR_IN_USE',
    targetCefr: 'A1',
    prompt: 'Escolha as preposições corretas para completar a frase de rotina:',
    contextText: '"Our weekly team meeting takes place ______ Mondays ______ 9:00 AM."',
    options: [
      { label: 'on / at', points: 3, isCorrect: true },
      { label: 'in / on', points: 0, isCorrect: false },
      { label: 'at / in', points: 0, isCorrect: false },
      { label: 'on / in', points: 0, isCorrect: false },
    ],
  },
  {
    id: 10,
    category: 'GRAMMAR_IN_USE',
    targetCefr: 'A2',
    prompt: 'Selecione o conector de contraste que completa a frase com coerência sintática:',
    contextText: '"_______ the heavy rain and cold weather, our flight departed right on schedule."',
    options: [
      { label: 'Despite', points: 3, isCorrect: true },
      { label: 'Although', points: 1, isCorrect: false },
      { label: 'Even though', points: 1, isCorrect: false },
      { label: 'However', points: 0, isCorrect: false },
    ],
  },
  {
    id: 11,
    category: 'GRAMMAR_IN_USE',
    targetCefr: 'B1',
    isPragmatic: true,
    prompt: 'Complete a frase com o chunk idiomático corporativo que significa "cancelar":',
    contextText: '"Due to unforeseen budget cuts, the steering committee had to _______ the global summit."',
    options: [
      { label: 'call off', points: 4, isCorrect: true },
      { label: 'call out', points: 0, isCorrect: false },
      { label: 'put down', points: 0, isCorrect: false },
      { label: 'take over', points: 0, isCorrect: false },
    ],
  },
  {
    id: 12,
    category: 'GRAMMAR_IN_USE',
    targetCefr: 'B2',
    prompt: 'Escolha a estrutura condicional hipotética correta para expressar arrependimento no passado:',
    contextText: '"If we _______ about the sudden change in regulations earlier, we _______ our contracts accordingly."',
    options: [
      { label: 'had known / would have adjusted', points: 4, isCorrect: true },
      { label: 'knew / will adjust', points: 0, isCorrect: false },
      { label: 'have known / would adjust', points: 1, isCorrect: false },
      { label: 'would know / had adjusted', points: 0, isCorrect: false },
    ],
  },
];

interface HybridProductionPrompt {
  band: CefrLevel;
  title: string;
  instructionPtBr: string;
  placeholder: string;
  expectedKeywords: string[];
}

const PRODUCTION_PROMPTS_BY_BAND: Record<'A1' | 'A2' | 'B1' | 'B2', HybridProductionPrompt> = {
  A1: {
    band: 'A1',
    title: 'Apresentação & Rotina Diária',
    instructionPtBr:
      'Escreva 2 a 3 frases curtas em inglês apresentando-se para um novo vizinho: diga seu nome, de onde você é, um comentário sobre o bairro e um hábito da sua rotina.',
    placeholder: "Ex: Hi! I'm Lucas, nice to meet you. I'm from Brazil and it's very nice here. I usually wake up at seven and work from home.",
    expectedKeywords: ["i'm", 'from', "it's", 'usually', 'work', 'live']
  },
  A2: {
    band: 'A2',
    title: 'Planos & Fim de Semana',
    instructionPtBr:
      'Escreva 2 a 3 frases em inglês contando a um amigo internacional o que você fez ou vai fazer no fim de semana e convidando-o para tomar um café ou ver um filme.',
    placeholder: "Ex: Last weekend I visited my family and made dinner at home. On Sunday I'm going to relax — are you up for grabbing coffee?",
    expectedKeywords: ['weekend', 'going to', 'make', 'do', 'coffee', 'movie', 'up for']
  },
  B1: {
    band: 'B1',
    title: 'Opinião & Argumentação Polida',
    instructionPtBr:
      'Um colega disse que trabalhar 100% presencial é sempre melhor. Responda em 3 frases em inglês validando um ponto positivo, apresentando sua perspectiva e justificando com um exemplo.',
    placeholder: 'Ex: I see your point about team connection; however, from my perspective remote work saves hours of commuting and improves focus. I tend to favor a hybrid model.',
    expectedKeywords: ['point', 'however', 'perspective', 'remote', 'office', 'hybrid', 'agree']
  },
  B2: {
    band: 'B2',
    title: 'Negociação Diplomática de Prazo',
    instructionPtBr:
      'Um cliente estratégico pediu uma funcionalidade extra a 3 dias do lançamento. Redija uma resposta executiva de 3 a 4 frases em inglês validando o pedido, explicando o trade-off com transparência e propondo uma entrega faseada.',
    placeholder: "Ex: I completely understand how valuable this feature is for Monday's launch. To be fully transparent, squeezing it in creates a trade-off with QA. What I propose is a phased rollout without compromising quality.",
    expectedKeywords: ['understand', 'transparent', 'trade-off', 'quality', 'phased', 'propose']
  }
};

export const DiagnosticPage: React.FC = () => {
  const [currentStep, setCurrentStep] = useState(0);
  const [selectedAnswers, setSelectedAnswers] = useState<number[]>([]);
  const [isProductionPhase, setIsProductionPhase] = useState(false);
  const [preliminaryLevel, setPreliminaryLevel] = useState<'A1' | 'A2' | 'B1' | 'B2'>('A1');
  const [productionText, setProductionText] = useState('');
  const [isEvaluatingProduction, setIsEvaluatingProduction] = useState(false);
  const [productionFeedback, setProductionFeedback] = useState<LinguisticFeedback | null>(null);
  const [isCompleted, setIsCompleted] = useState(false);
  const [determinedLevel, setDeterminedLevel] = useState<CefrLevel>('A1');
  const [selectedOptionIndex, setSelectedOptionIndex] = useState<number | null>(null);

  // Métricas Multidimensionais calculadas pelo LIE
  const [dimensionScores, setDimensionScores] = useState({
    listening: 0,
    reading: 0,
    grammar: 0,
    pragmatics: 0,
    production: null as number | null,
    total: 0,
  });

  const { updateUserLevel } = useAuthStore();
  const { theme, toggleTheme } = useThemeStore();
  const { speak } = useSpeech();
  const navigate = useNavigate();

  const totalSteps = QUESTIONS.length + 1; // 12 MCQ + 1 Mini-Produção Híbrida
  const currentQ = QUESTIONS[currentStep];
  const activeProductionPrompt = PRODUCTION_PROMPTS_BY_BAND[preliminaryLevel];

  const handleSelectOption = (index: number) => {
    setSelectedOptionIndex(index);
  };

  const finalizeDiagnostic = async (
    baseLevel: 'A1' | 'A2' | 'B1' | 'B2',
    totalScore: number,
    prodEval: LinguisticFeedback | null
  ) => {
    // Soberania Determinística LIE: produção pode apenas desempatar casos de fronteira (±2 pts), nunca saltar níveis arbitrariamente
    let finalLevel: CefrLevel = baseLevel;
    if (prodEval) {
      if (baseLevel === 'A1' && totalScore >= 10 && prodEval.overallScore >= 85) {
        finalLevel = 'A2';
      } else if (baseLevel === 'A2' && totalScore >= 21 && prodEval.overallScore >= 85) {
        finalLevel = 'B1';
      } else if (baseLevel === 'B1' && totalScore >= 32 && prodEval.overallScore >= 88) {
        finalLevel = 'B2';
      } else if (baseLevel === 'B2' && totalScore <= 35 && prodEval.overallScore < 55) {
        finalLevel = 'B1';
      }
    }

    setProductionFeedback(prodEval);
    setDimensionScores(prev => ({
      ...prev,
      production: prodEval ? prodEval.overallScore : null,
    }));
    setDeterminedLevel(finalLevel);
    updateUserLevel(finalLevel);
    setIsProductionPhase(false);
    setIsCompleted(true);

    try {
      await api.put('/student/cefr-level', {
        cefrLevel: finalLevel,
        score: totalScore,
      });
    } catch (err) {
      console.warn('Backend sincronizando ou indisponível:', err);
    }
  };

  const handleSubmitProduction = async () => {
    if (productionText.trim().length < 15) return;
    setIsEvaluatingProduction(true);
    try {
      const evalRes = await api.post<LinguisticFeedback>('/intelligence/evaluate-production', {
        studentText: productionText.trim(),
        contextPrompt: `${activeProductionPrompt.title}: ${activeProductionPrompt.instructionPtBr}`,
        targetCefr: preliminaryLevel,
        activityMode: 'DIAGNOSTIC',
        expectedKeywords: activeProductionPrompt.expectedKeywords,
      });
      await finalizeDiagnostic(preliminaryLevel, dimensionScores.total, evalRes);
    } catch (err) {
      console.warn('Erro na avaliação da mini-produção, concluindo com base determinística:', err);
      await finalizeDiagnostic(preliminaryLevel, dimensionScores.total, null);
    } finally {
      setIsEvaluatingProduction(false);
    }
  };

  const handleNextQuestion = async () => {
    if (selectedOptionIndex === null) return;

    const opt = currentQ.options[selectedOptionIndex];
    const updatedAnswers = [...selectedAnswers, opt.points];
    setSelectedAnswers(updatedAnswers);
    setSelectedOptionIndex(null);

    if (currentStep + 1 < QUESTIONS.length) {
      setCurrentStep((prev) => prev + 1);
    } else {
      // Computa pontuações dimensionais das 12 questões objetivas e abre Etapa 13 (Mini-Produção Híbrida)
      let listeningPoints = 0;
      let listeningMax = 0;
      let readingPoints = 0;
      let readingMax = 0;
      let grammarPoints = 0;
      let grammarMax = 0;
      let pragmaticPoints = 0;
      let pragmaticMax = 0;

      QUESTIONS.forEach((q, idx) => {
        const p = updatedAnswers[idx] || 0;
        const maxP = Math.max(...q.options.map(o => o.points));

        if (q.category === 'LISTENING') {
          listeningPoints += p;
          listeningMax += maxP;
        } else if (q.category === 'READING') {
          readingPoints += p;
          readingMax += maxP;
        } else if (q.category === 'GRAMMAR_IN_USE') {
          grammarPoints += p;
          grammarMax += maxP;
        }

        if (q.isPragmatic) {
          pragmaticPoints += p;
          pragmaticMax += maxP;
        }
      });

      const totalScore = updatedAnswers.reduce((a, b) => a + b, 0);

      const listeningPct = Math.round((listeningPoints / (listeningMax || 1)) * 100);
      const readingPct = Math.round((readingPoints / (readingMax || 1)) * 100);
      const grammarPct = Math.round((grammarPoints / (grammarMax || 1)) * 100);
      const pragmaticPct = Math.round((pragmaticPoints / (pragmaticMax || 1)) * 100);

      setDimensionScores({
        listening: listeningPct,
        reading: readingPct,
        grammar: grammarPct,
        pragmatics: pragmaticPct,
        production: null,
        total: totalScore,
      });

      let prelim: 'A1' | 'A2' | 'B1' | 'B2' = 'A1';
      if (totalScore >= 34) {
        prelim = 'B2';
      } else if (totalScore >= 23) {
        prelim = 'B1';
      } else if (totalScore >= 12) {
        prelim = 'A2';
      } else {
        prelim = 'A1';
      }

      setPreliminaryLevel(prelim);
      setIsProductionPhase(true);
    }
  };

  const getLevelDetails = (lvl: CefrLevel) => {
    switch (lvl) {
      case 'B2':
        return {
          title: 'B2 — Vantage / Independente Avançado',
          subtitle: 'Capacidade de argumentação complexa, nuances de polidez e linguagem idiomática.',
          description: 'Você compreende o subtexto de comunicações formais, negocia com sofisticação e domina conectores lógicos avançados. Sua jornada no SPEC focará em refinamento estilístico e fluência profissional espontânea.',
          recommendedTrack: 'Profissional & Carreira Global (B1 - B2)',
          recommendedAdventure: 'The Alpine Midnight Connection (Alpes Suíços)'
        };
      case 'B1':
        return {
          title: 'B1 — Threshold / Intermediário Sólido',
          subtitle: 'Comunicação independente em viagens, trabalho e situações imprevistas.',
          description: 'Você já ultrapassou o estágio das frases literais e compreende mensagens com linguagem indireta e phrasal verbs comuns. Seu foco agora é acelerar o tempo de resposta e consolidar estruturas hipotéticas sem hesitação.',
          recommendedTrack: 'Profissional & Carreira Global (B1 - B2)',
          recommendedAdventure: 'The Missing Witness (Londres)'
        };
      case 'A2':
        return {
          title: 'A2 — Waystage / Básico Funcional',
          subtitle: 'Compreensão de tarefas rotineiras, instruções práticas e diálogos diretos.',
          description: 'Você lida bem com rotinas diárias, pedidos em restaurantes e direções no trânsito. Sua prioridade será expandir repertório lexical com chunks autênticos e conectar ideias com naturalidade.',
          recommendedTrack: 'Fundação & Cotidiano (A1 - A2)',
          recommendedAdventure: 'Stranded on the North Sea Coast (Escócia)'
        };
      default:
        return {
          title: 'A1 — Breakthrough / Fundação Inicial',
          subtitle: 'Primeiros passos sólidos na aquisição natural da língua inglesa.',
          description: 'Excelente momento para iniciar sem vícios de tradução mecânica. Seu aprendizado será baseado em blocos lexicais de alta frequência, escuta imersiva e pronúncia límpida desde a primeira lição.',
          recommendedTrack: 'Fundação & Cotidiano (A1 - A2)',
          recommendedAdventure: 'Ordering Coffee in Dublin (Lição 1)'
        };
    }
  };

  const levelInfo = getLevelDetails(determinedLevel);

  return (
    <div className="min-h-screen flex items-center justify-center bg-[#F6F3EC] dark:bg-[#070E0B] px-4 py-8 transition-colors duration-150 relative">
      {/* Botão de Tema no Topo */}
      <button
        onClick={toggleTheme}
        type="button"
        title="Alternar tema"
        className="absolute top-5 right-5 p-2 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC] dark:border-white/[0.08] text-[#566760] dark:text-[#9FB0A8] hover:text-[#1B3029] dark:hover:text-[#F3F4F1] shadow-2xs transition-all"
      >
        {theme === 'dark' ? <Sun className="h-4 w-4 text-[#E5A93C]" /> : <Moon className="h-4 w-4 text-[#245A46]" />}
      </button>

      <div className="w-full max-w-3xl bg-white dark:bg-[#0E1A15]/90 rounded-2xl border border-[#DFD9CC] dark:border-white/[0.08] p-6 sm:p-10 shadow-xs transition-colors">
        {!isCompleted && !isProductionPhase ? (
          <div>
            {/* Header do Diagnóstico */}
            <div className="border-b border-[#DFD9CC] dark:border-white/[0.08] pb-4 mb-6">
              <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
                <div className="flex items-center gap-2.5">
                  <span className="p-2 rounded-lg bg-[#245A46]/10 dark:bg-[#2D7359]/20 text-[#245A46] dark:text-[#388A6B]">
                    {currentQ.category === 'LISTENING' && <Headphones className="h-4 w-4" />}
                    {currentQ.category === 'READING' && <BookOpen className="h-4 w-4" />}
                    {currentQ.category === 'GRAMMAR_IN_USE' && <Layers className="h-4 w-4" />}
                  </span>
                  <div>
                    <span className="text-[10px] font-mono font-bold tracking-widest uppercase text-[#245A46] dark:text-[#388A6B] block">
                      Diagnóstico CEFR Híbrido • Módulo {currentQ.category}
                    </span>
                    <h1 className="text-base font-bold font-serif text-[#1B3029] dark:text-[#F4F5F0]">
                      Etapa {currentStep + 1} de {totalSteps}
                    </h1>
                  </div>
                </div>

                <div className="flex items-center gap-3">
                  <div className="w-28 bg-[#ECEAE4] dark:bg-[#1F312B] h-2 rounded-full overflow-hidden">
                    <div
                      className="bg-[#245A46] dark:bg-[#388A6B] h-full transition-all duration-300"
                      style={{ width: `${((currentStep + 1) / totalSteps) * 100}%` }}
                    />
                  </div>
                  <span className="text-xs font-mono font-semibold text-[#566760] dark:text-[#9FB0A8]">
                    {Math.round(((currentStep + 1) / totalSteps) * 100)}%
                  </span>
                </div>
              </div>
            </div>

            {/* Conteúdo da Questão */}
            <div className="space-y-5 animate-fadeIn">
              <p className="text-sm sm:text-base font-semibold text-[#1B3029] dark:text-[#F4F5F0] leading-snug">
                {currentQ.prompt}
              </p>

              {/* Bloco de Áudio para questões de Listening */}
              {currentQ.audioSimulationText && (
                <div className="p-4 rounded-xl bg-[#E8F0EC] dark:bg-[#1D352B] border border-[#DFD9CC] dark:border-white/[0.08] flex flex-col sm:flex-row sm:items-center justify-between gap-3 shadow-2xs">
                  <div className="flex items-center gap-3">
                    <button
                      type="button"
                      title="Ouvir áudio com pronúncia nativa"
                      onClick={() => speak(currentQ.audioSimulationText!)}
                      className="p-3 rounded-full bg-[#245A46] dark:bg-[#2D7359] text-white hover:bg-[#1B4334] transition-all shrink-0 shadow-xs cursor-pointer hover:scale-105 active:scale-95"
                    >
                      <Volume2 className="h-5 w-5" />
                    </button>
                    <div>
                      <span className="text-xs font-bold text-[#1B3029] dark:text-[#F4F5F0] block">
                        Áudio Nativo Gravado
                      </span>
                      <span className="text-xs text-[#566760] dark:text-[#9FB0A8]">
                        Clique no alto-falante para escutar quantas vezes precisar
                      </span>
                    </div>
                  </div>
                  <AudioSpeedControl variant="compact" className="self-end sm:self-auto" />
                </div>
              )}

              {/* Bloco de Contexto para questões de Reading ou Gramática */}
              {currentQ.contextText && (
                <div className="p-4 sm:p-5 rounded-xl bg-[#ECEAE4]/60 dark:bg-[#1F312B]/60 border border-[#DFD9CC] dark:border-white/[0.08] text-sm text-[#1B3029] dark:text-[#F4F5F0] italic font-serif leading-relaxed">
                  {currentQ.contextText}
                </div>
              )}

              {/* Lista de Alternativas */}
              <div className="space-y-2.5 pt-1">
                {currentQ.options.map((opt, idx) => {
                  const isSelected = selectedOptionIndex === idx;
                  return (
                    <button
                      key={idx}
                      type="button"
                      onClick={() => handleSelectOption(idx)}
                      className={`w-full text-left p-4 rounded-xl border text-sm font-medium transition-all flex items-center justify-between cursor-pointer ${isSelected
                        ? 'border-[#245A46] dark:border-[#388A6B] bg-[#E8F0EC] dark:bg-[#1D352B] text-[#1B3029] dark:text-[#F4F5F0] font-bold shadow-xs'
                        : 'border-[#DFD9CC] dark:border-white/[0.08] hover:border-[#245A46]/60 dark:hover:border-[#388A6B]/60 hover:bg-[#ECEAE4]/40 dark:hover:bg-[#1F312B]/40 text-[#1B3029] dark:text-[#F4F5F0]'
                        }`}
                    >
                      <span>{opt.label}</span>
                      {isSelected && (
                        <CheckCircle2 className="h-4 w-4 text-[#245A46] dark:text-[#388A6B] shrink-0 ml-2" />
                      )}
                    </button>
                  );
                })}
              </div>

              {/* Botão de Avanço da Questão */}
              <div className="pt-4 flex justify-end border-t border-[#DFD9CC] dark:border-white/[0.08]">
                <button
                  type="button"
                  onClick={handleNextQuestion}
                  disabled={selectedOptionIndex === null}
                  className={`inline-flex items-center gap-2 px-6 py-2.5 rounded-xl text-xs font-bold transition-all shadow-xs ${selectedOptionIndex !== null
                    ? 'bg-[#245A46] text-white hover:bg-[#1B3029] active:scale-[0.99] cursor-pointer'
                    : 'bg-[#ECEAE4] dark:bg-[#1F312B] text-[#566760] dark:text-[#9FB0A8] cursor-not-allowed opacity-60'
                    }`}
                >
                  <span>{currentStep === QUESTIONS.length - 1 ? 'Avançar para Mini-Produção (Etapa Final)' : 'Confirmar Resposta'}</span>
                  <ArrowRight className="h-4 w-4" />
                </button>
              </div>
            </div>
          </div>
        ) : isProductionPhase ? (
          /* ETAPA 13 DE 13: MINI-PRODUÇÃO ATIVA HÍBRIDA (GEMINI 2.5 + LIE) */
          <div className="space-y-6 animate-fadeIn">
            <div className="border-b border-[#DFD9CC] dark:border-white/[0.08] pb-4">
              <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
                <div className="flex items-center gap-2.5">
                  <span className="p-2 rounded-lg bg-[#E5A93C]/15 text-[#B87F1E] dark:text-[#E5A93C]">
                    <PenTool className="h-4 w-4" />
                  </span>
                  <div>
                    <span className="text-[10px] font-mono font-bold tracking-widest uppercase text-[#B87F1E] dark:text-[#E5A93C] block">
                      Diagnóstico Híbrido • Produção Ativa (Calibrado a {preliminaryLevel})
                    </span>
                    <h1 className="text-base font-bold font-serif text-[#1B3029] dark:text-[#F4F5F0]">
                      Etapa {totalSteps} de {totalSteps} — {activeProductionPrompt.title}
                    </h1>
                  </div>
                </div>

                <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg bg-[#E5A93C]/15 text-[#B87F1E] dark:text-[#E5A93C] text-[11px] font-mono font-bold">
                  <Sparkles className="h-3.5 w-3.5" />
                  <span>Gemini AI + LIE</span>
                </span>
              </div>
            </div>

            <div className="p-5 rounded-2xl bg-[#E8F0EC] dark:bg-[#13261F] border border-[#DFD9CC] dark:border-white/[0.08] space-y-2">
              <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#245A46] dark:text-[#49B58C] block">
                Desafio Real de Escrita Livre
              </span>
              <p className="text-sm text-[#1B3029] dark:text-[#F4F5F0] leading-relaxed">
                {activeProductionPrompt.instructionPtBr}
              </p>
            </div>

            <div className="space-y-2">
              <textarea
                rows={5}
                value={productionText}
                onChange={e => setProductionText(e.target.value)}
                disabled={isEvaluatingProduction}
                placeholder={activeProductionPrompt.placeholder}
                className="w-full p-4 rounded-2xl border border-[#DFD9CC] dark:border-white/[0.1] bg-[#F6F3EC]/50 dark:bg-[#0B1612] text-sm text-[#1B3029] dark:text-[#F4F5F0] font-serif leading-relaxed focus:outline-hidden focus:ring-2 focus:ring-[#E5A93C] transition-all"
              />
              <div className="flex items-center justify-between text-xs text-[#566760] dark:text-[#9FB0A8]">
                <span>Escreva em inglês naturalmente — detectaremos padrões de Portuglês e geraremos sua versão i+1.</span>
                <span className="font-mono">{productionText.trim().split(/\s+/).filter(Boolean).length} palavras</span>
              </div>
            </div>

            <div className="pt-4 border-t border-[#DFD9CC] dark:border-white/[0.08] flex flex-col sm:flex-row items-center justify-between gap-3">
              <button
                type="button"
                disabled={isEvaluatingProduction}
                onClick={() => finalizeDiagnostic(preliminaryLevel, dimensionScores.total, null)}
                className="text-xs font-semibold text-[#566760] dark:text-[#9FB0A8] hover:underline cursor-pointer"
              >
                Pular mini-produção e usar apenas as 12 questões
              </button>

              <button
                type="button"
                disabled={isEvaluatingProduction || productionText.trim().length < 15}
                onClick={handleSubmitProduction}
                className={`inline-flex items-center gap-2 px-6 py-3 rounded-xl text-xs font-bold transition-all shadow-xs ${!isEvaluatingProduction && productionText.trim().length >= 15
                  ? 'bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] cursor-pointer'
                  : 'bg-[#ECEAE4] dark:bg-[#1F312B] text-[#566760] dark:text-[#9FB0A8] cursor-not-allowed opacity-60'
                  }`}
              >
                {isEvaluatingProduction ? (
                  <>
                    <Loader2 className="h-4 w-4 animate-spin" />
                    <span>Analisando Produção com Gemini AI...</span>
                  </>
                ) : (
                  <>
                    <span>Avaliar Produção & Gerar Dossiê CEFR</span>
                    <ArrowRight className="h-4 w-4" />
                  </>
                )}
              </button>
            </div>
          </div>
        ) : (
          /* DOSSIÊ DIAGNÓSTICO PROFUNDO CONCLUÍDO (LIE REPORT) */
          <div className="py-4 space-y-8 animate-fadeIn">
            {/* Topo do Dossiê */}
            <div className="text-center space-y-3">
              <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-2xl bg-[#E8F0EC] dark:bg-[#1D352B] text-[#245A46] dark:text-[#388A6B] border border-[#DFD9CC] dark:border-white/[0.08]">
                <Award className="h-8 w-8 text-[#245A46] dark:text-[#388A6B]" />
              </div>

              <div>
                <span className="text-xs font-mono font-bold uppercase tracking-wider text-[#D97706]">
                  Relatório Diagnóstico Oficial LIE
                </span>
                <h2 className="text-2xl sm:text-3xl font-bold font-serif text-[#1B3029] dark:text-[#F4F5F0] mt-1">
                  Seu Nível Inicial CEFR
                </h2>
              </div>

              {/* Badge de Nível Canônico */}
              <div className="inline-flex items-center gap-3 px-6 py-3 rounded-2xl bg-[#1B3029] dark:bg-[#1F312B] text-white shadow-md border border-[#245A46] dark:border-[#388A6B]">
                <span className="text-xs font-mono font-bold uppercase tracking-widest text-[#A7D7C5]">CEFR</span>
                <span className="text-3xl font-black font-mono text-white">{determinedLevel}</span>
                <span className="text-xs text-[#E6E4DD] border-l border-white/20 pl-3 font-serif">
                  {levelInfo.title.split('—')[1]}
                </span>
              </div>

              <p className="text-xs sm:text-sm text-[#566760] dark:text-[#9FB0A8] max-w-xl mx-auto pt-1">
                {levelInfo.description}
              </p>
            </div>

            {/* Painel das 4 Dimensões Linguísticas Avaliadas */}
            <div className="p-6 rounded-2xl bg-[#F6F3EC] dark:bg-[#121D19] border border-[#DFD9CC] dark:border-white/[0.08] space-y-4">
              <div className="flex items-center justify-between border-b border-[#DFD9CC] dark:border-white/[0.08] pb-3">
                <span className="text-xs font-bold font-serif text-[#1B3029] dark:text-[#F4F5F0]">
                  Aproveitamento por Competência Desacoplada
                </span>
                <span className="text-xs font-mono text-[#245A46] dark:text-[#388A6B] font-bold">
                  Score Total: {dimensionScores.total}/40 pts
                </span>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs">
                {/* Listening */}
                <div className="space-y-1.5">
                  <div className="flex justify-between font-medium">
                    <span className="text-[#566760] dark:text-[#9FB0A8] flex items-center gap-1.5">
                      <Headphones className="h-3.5 w-3.5 text-[#245A46] dark:text-[#388A6B]" />
                      Listening (Compreensão Oral)
                    </span>
                    <strong className="font-mono text-[#1B3029] dark:text-[#F4F5F0]">{dimensionScores.listening}%</strong>
                  </div>
                  <div className="h-2 w-full rounded-full bg-[#E6E4DD] dark:bg-[#273E36] overflow-hidden">
                    <div
                      className="h-full bg-[#245A46] dark:bg-[#388A6B] rounded-full transition-all duration-500"
                      style={{ width: `${dimensionScores.listening}%` }}
                    />
                  </div>
                </div>

                {/* Reading */}
                <div className="space-y-1.5">
                  <div className="flex justify-between font-medium">
                    <span className="text-[#566760] dark:text-[#9FB0A8] flex items-center gap-1.5">
                      <BookOpen className="h-3.5 w-3.5 text-[#245A46] dark:text-[#388A6B]" />
                      Reading (Leitura & Inferência)
                    </span>
                    <strong className="font-mono text-[#1B3029] dark:text-[#F4F5F0]">{dimensionScores.reading}%</strong>
                  </div>
                  <div className="h-2 w-full rounded-full bg-[#E6E4DD] dark:bg-[#273E36] overflow-hidden">
                    <div
                      className="h-full bg-[#245A46] dark:bg-[#388A6B] rounded-full transition-all duration-500"
                      style={{ width: `${dimensionScores.reading}%` }}
                    />
                  </div>
                </div>

                {/* Gramática em Uso */}
                <div className="space-y-1.5">
                  <div className="flex justify-between font-medium">
                    <span className="text-[#566760] dark:text-[#9FB0A8] flex items-center gap-1.5">
                      <Layers className="h-3.5 w-3.5 text-[#245A46] dark:text-[#388A6B]" />
                      Léxico & Estrutura (Grammar in Use)
                    </span>
                    <strong className="font-mono text-[#1B3029] dark:text-[#F4F5F0]">{dimensionScores.grammar}%</strong>
                  </div>
                  <div className="h-2 w-full rounded-full bg-[#E6E4DD] dark:bg-[#273E36] overflow-hidden">
                    <div
                      className="h-full bg-[#245A46] dark:bg-[#388A6B] rounded-full transition-all duration-500"
                      style={{ width: `${dimensionScores.grammar}%` }}
                    />
                  </div>
                </div>

                {/* Pragmática */}
                <div className="space-y-1.5">
                  <div className="flex justify-between font-medium">
                    <span className="text-[#566760] dark:text-[#9FB0A8] flex items-center gap-1.5">
                      <ShieldCheck className="h-3.5 w-3.5 text-[#D97706]" />
                      Pragmática & Cortesia Situacional
                    </span>
                    <strong className="font-mono text-[#1B3029] dark:text-[#F4F5F0]">{dimensionScores.pragmatics}%</strong>
                  </div>
                  <div className="h-2 w-full rounded-full bg-[#E6E4DD] dark:bg-[#273E36] overflow-hidden">
                    <div
                      className="h-full bg-[#D97706] rounded-full transition-all duration-500"
                      style={{ width: `${dimensionScores.pragmatics}%` }}
                    />
                  </div>
                </div>

                {/* 5ª Dimensão Híbrida: Produção Ativa */}
                {dimensionScores.production !== null && (
                  <div className="sm:col-span-2 space-y-1.5 pt-2 border-t border-[#DFD9CC]/60 dark:border-white/[0.06]">
                    <div className="flex justify-between font-medium">
                      <span className="text-[#566760] dark:text-[#9FB0A8] flex items-center gap-1.5">
                        <PenTool className="h-3.5 w-3.5 text-[#E5A93C]" />
                        Produção Ativa (Escrita Real Avaliada por IA + LIE)
                      </span>
                      <strong className="font-mono text-[#1B3029] dark:text-[#F4F5F0]">{dimensionScores.production}%</strong>
                    </div>
                    <div className="h-2 w-full rounded-full bg-[#E6E4DD] dark:bg-[#273E36] overflow-hidden">
                      <div
                        className="h-full bg-gradient-to-r from-[#245A46] to-[#E5A93C] rounded-full transition-all duration-500"
                        style={{ width: `${dimensionScores.production}%` }}
                      />
                    </div>
                  </div>
                )}
              </div>
            </div>

            {/* Coaching Imediato da Mini-Produção (Portuglês vs Natural English) */}
            {productionFeedback && (
              <LinguisticFeedbackPanel feedback={productionFeedback} compact hideScores />
            )}

            {/* Recomendações Imediatas de Aprendizagem */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs">
              <div className="p-4 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC] dark:border-white/[0.08] space-y-2">
                <span className="font-bold text-[#245A46] dark:text-[#388A6B] flex items-center gap-1.5">
                  <BookOpen className="h-4 w-4" />
                  Trilha Curricular Recomendada
                </span>
                <p className="text-sm font-serif font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                  {levelInfo.recommendedTrack}
                </p>
                <p className="text-[#566760] dark:text-[#9FB0A8]">
                  Lições calibradas com input compreensível exatamente no nível i+1 para seu estágio atual.
                </p>
              </div>

              <div className="p-4 rounded-xl bg-white dark:bg-[#0E1A15]/90 border border-[#DFD9CC] dark:border-white/[0.08] space-y-2">
                <span className="font-bold text-[#D97706] flex items-center gap-1.5">
                  <Compass className="h-4 w-4" />
                  Aventura Interativa Ideal
                </span>
                <p className="text-sm font-serif font-bold text-[#1B3029] dark:text-[#F4F5F0]">
                  {levelInfo.recommendedAdventure}
                </p>
                <p className="text-[#566760] dark:text-[#9FB0A8]">
                  Pratique tomadas de decisão e diálogo real onde o nível linguístico corresponde ao seu diagnóstico.
                </p>
              </div>
            </div>

            {/* Ações Finais */}
            <div className="pt-2 flex flex-col sm:flex-row items-center justify-center gap-3">
              <button
                onClick={() => navigate('/dashboard')}
                className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-8 py-3.5 rounded-xl bg-[#245A46] text-white font-bold text-sm hover:bg-[#1B3029] active:scale-[0.99] transition-all shadow-md cursor-pointer"
              >
                <span>Acessar Meu Painel Personalizado</span>
                <ArrowRight className="h-4 w-4" />
              </button>
              <button
                onClick={() => navigate('/lessons')}
                className="w-full sm:w-auto px-6 py-3.5 rounded-xl border border-[#DFD9CC] dark:border-white/[0.08] text-[#1B3029] dark:text-[#F4F5F0] font-semibold text-sm hover:bg-[#ECEAE4] dark:hover:bg-[#1F312B] transition-colors cursor-pointer"
              >
                Ver Trilha de Lições
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
