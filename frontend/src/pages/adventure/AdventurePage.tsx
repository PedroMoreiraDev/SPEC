import React, { useState, useEffect } from 'react';
import { createPortal } from 'react-dom';
import { api } from '../../api/client';
import { useSpeech } from '../../hooks/useSpeech';
import { AudioSpeedControl } from '../../components/audio/AudioSpeedControl';
import { CinemaReveal, TiltSpotlightCard } from '../../components/cinema/MotionPrimitives';
import {
  ArrowLeft,
  Play,
  MapPin,
  Volume2,
  VolumeX,
  RotateCcw,
  Trophy,
  ChevronRight,
  RefreshCw,
  BookOpen,
  Search,
  Users,
  CheckSquare,
  History,
  X,
  BookmarkPlus,
  Check,
  Sparkles,
  Eye,
  EyeOff,
  GitBranch,
  Undo2,
  Award,
  MessageSquareQuote,
  Flame,
  Rocket,
  ShieldAlert,
  Crown,
  Compass,
  UserCheck,
  Ghost,
  Heart,
  Laugh,
  Scale,
  Clock,
  Library
} from 'lucide-react';

interface AdventureChoice {
  choiceId: string;
  label: string;
  spokenPrompt: string;
  targetRegister: string;
  targetChunk: string;
  nextNodeId: string;
  consequenceSummary: string;
}

interface AdventureNode {
  nodeId: string;
  sceneTitle: string;
  locationName: string;
  characterName: string;
  narrativeText: string;
  audioPromptText: string;
  choices: AdventureChoice[];
  isTerminal: boolean;
  resolutionType: string | null;
  sceneImageUrl?: string;
  characterAvatarUrl?: string;
}

interface AdventureStory {
  id: string;
  title: string;
  synopsis: string;
  targetCefr: string;
  genre: string;
  setting: string;
  estimatedMinutes: number;
  totalNodes: number;
  initialNodeId: string;
  coverImageUrl?: string;
}

interface ClueItem {
  id: string;
  title: string;
  description: string;
  unlockedAt?: string;
  imageUrl?: string;
}

interface TurnLog {
  id: string;
  speaker: 'CHARACTER' | 'STUDENT';
  speakerName: string;
  text: string;
  timestamp: string;
  characterAvatarUrl?: string;
  recastedSentence?: string;
  pedagogicalNote?: string;
  communicativeIntent?: string;
  scores?: {
    comprehension: number;
    accuracy: number;
    pragmatics: number;
    clarity: number;
  };
}

const STORY_COVER_MAP: Record<string, string> = {
  'adv-heathrow-01': '/images/adventures/covers/adv-heathrow-01.jpg',
  'adv-silicon-pitch': '/images/adventures/covers/adv-silicon-pitch.jpg',
  'adv-dublin-morning': '/images/adventures/covers/adv-dublin-morning.jpg',
  'adv-missing-witness': '/images/adventures/covers/adv-missing-witness.jpg',
  'adv-north-sea-survival': '/images/adventures/covers/adv-north-sea-survival.jpg',
  'adv-alpine-connection': '/images/adventures/covers/adv-alpine-connection.jpg',
  'adv-kingdom-of-ashes': '/images/adventures/covers/adv-kingdom-of-ashes.jpg',
  'adv-last-signal-earth': '/images/adventures/covers/adv-last-signal-earth.jpg',
  'adv-thirty-days-fall': '/images/adventures/covers/adv-thirty-days-fall.jpg',
  'adv-rise-of-emperor': '/images/adventures/covers/adv-rise-of-emperor.jpg',
  'adv-lost-city-eldoria': '/images/adventures/covers/adv-lost-city-eldoria.jpg',
  'adv-operation-black-mirror': '/images/adventures/covers/adv-operation-black-mirror.jpg',
  'adv-house-that-remembers': '/images/adventures/covers/adv-house-that-remembers.jpg',
  'adv-letters-never-sent': '/images/adventures/covers/adv-letters-never-sent.jpg',
  'adv-terrible-week-london': '/images/adventures/covers/adv-terrible-week-london.jpg',
  'adv-beyond-reasonable-doubt': '/images/adventures/covers/adv-beyond-reasonable-doubt.jpg',
  'adv-ashes-chronicles-ep2': '/images/adventures/covers/adv-ashes-chronicles-ep2.jpg',
  'adv-black-mirror-ep2': '/images/adventures/covers/adv-black-mirror-ep2.jpg',
  'adv-europa-echoes-ep2': '/images/adventures/covers/adv-europa-echoes-ep2.jpg',
  'adv-old-bailey-appeal-ep2': '/images/adventures/covers/adv-old-bailey-appeal-ep2.jpg'
};

const STORY_TOTAL_ENDINGS: Record<string, number> = {
  'adv-heathrow-01': 4,
  'adv-silicon-pitch': 4,
  'adv-dublin-morning': 4,
  'adv-missing-witness': 4,
  'adv-north-sea-survival': 4,
  'adv-alpine-connection': 4,
  'adv-kingdom-of-ashes': 4,
  'adv-last-signal-earth': 4,
  'adv-thirty-days-fall': 4,
  'adv-rise-of-emperor': 4,
  'adv-lost-city-eldoria': 4,
  'adv-operation-black-mirror': 4,
  'adv-house-that-remembers': 4,
  'adv-letters-never-sent': 4,
  'adv-terrible-week-london': 4,
  'adv-beyond-reasonable-doubt': 4,
  'adv-ashes-chronicles-ep2': 4,
  'adv-black-mirror-ep2': 4,
  'adv-europa-echoes-ep2': 4,
  'adv-old-bailey-appeal-ep2': 4
};

const SEQUEL_SERIES_META: Record<
  string,
  { seriesName: string; prequelTitle: string; recurringCast: string }
> = {
  'adv-ashes-chronicles-ep2': {
    seriesName: 'Crônicas de Valen • Ep. 2',
    prequelTitle: 'The Last Kingdom of Ashes',
    recurringCast: 'Commander Lyra, Ignis & King Alaric'
  },
  'adv-black-mirror-ep2': {
    seriesName: 'Black Mirror • Ep. 2',
    prequelTitle: 'Operation Black Mirror',
    recurringCast: 'Envoy Natalia K.'
  },
  'adv-europa-echoes-ep2': {
    seriesName: 'Relay-9 • Ep. 2',
    prequelTitle: 'The Last Signal from Earth',
    recurringCast: 'AI Core ARIA-7'
  },
  'adv-old-bailey-appeal-ep2': {
    seriesName: 'Old Bailey • Ep. 2',
    prequelTitle: 'Beyond Reasonable Doubt',
    recurringCast: 'Lord Justice Sterling'
  }
};

type GenreKey =
  | 'FANTASY'
  | 'SCI_FI'
  | 'SURVIVAL'
  | 'HISTORICAL'
  | 'ADVENTURE'
  | 'ESPIONAGE'
  | 'HORROR'
  | 'ROMANCE_DRAMA'
  | 'COMEDY_SLICE_OF_LIFE'
  | 'CRIME_LEGAL';

interface GenreMeta {
  key: GenreKey;
  label: string;
  shortLabel: string;
  tagline: string;
  linguisticFocus: string;
  icon: React.ComponentType<{ className?: string }>;
}

const GENRE_LIBRARY: GenreMeta[] = [
  {
    key: 'FANTASY',
    label: 'Fantasia & Magia',
    shortLabel: 'Fantasia',
    tagline: 'Reinos em cinzas, dragões antigos, profecias e diplomacia sob fogo.',
    linguisticFocus: 'Narrativa épica, promessas e vocabulário mítico',
    icon: Flame
  },
  {
    key: 'SCI_FI',
    label: 'Ficção Científica',
    shortLabel: 'Sci-Fi',
    tagline: 'Estações orbitais, inteligência artificial e transmissões impossíveis.',
    linguisticFocus: 'Vocabulário tecnológico, hipóteses e pensamento científico',
    icon: Rocket
  },
  {
    key: 'SURVIVAL',
    label: 'Sobrevivência',
    shortLabel: 'Sobrevivência',
    tagline: 'Colapsos sociais, tempestades costeiras e escolhas para continuar vivo.',
    linguisticFocus: 'Comunicação sob pressão, negociação de recursos e urgência',
    icon: ShieldAlert
  },
  {
    key: 'HISTORICAL',
    label: 'Ficção Histórica',
    shortLabel: 'Histórica',
    tagline: 'Senados imperiais, legiões em marcha e intrigas de sucessão.',
    linguisticFocus: 'Retórica política, diplomacia formal e vocabulário estratégico',
    icon: Crown
  },
  {
    key: 'ADVENTURE',
    label: 'Aventura & Exploração',
    shortLabel: 'Aventura',
    tagline: 'Cidades perdidas, expedições arqueológicas e travessias continentais.',
    linguisticFocus: 'Exploração dinâmica, diálogos de ação e negociação em viagem',
    icon: Compass
  },
  {
    key: 'ESPIONAGE',
    label: 'Espionagem & Thriller',
    shortLabel: 'Espionagem',
    tagline: 'Agentes duplos, cifras diplomáticas, negociações de alto risco e conspirações.',
    linguisticFocus: 'Persuasão sutil, leitura nas entrelinhas e negociação estratégica',
    icon: UserCheck
  },
  {
    key: 'HORROR',
    label: 'Terror & Suspense',
    shortLabel: 'Terror',
    tagline: 'Mansões antigas, fitas inexplicáveis e suspense psicológico intenso.',
    linguisticFocus: 'Descrição sensorial, dedução e reações sob tensão',
    icon: Ghost
  },
  {
    key: 'ROMANCE_DRAMA',
    label: 'Romance & Drama',
    shortLabel: 'Romance & Drama',
    tagline: 'Cartas guardadas, reencontros inesperados e escolhas do coração.',
    linguisticFocus: 'Emoções, empatia, memórias e conversação natural',
    icon: Heart
  },
  {
    key: 'COMEDY_SLICE_OF_LIFE',
    label: 'Comédia & Cotidiano',
    shortLabel: 'Comédia',
    tagline: 'Primeira semana em Londres, gafes de viagem e humor britânico autêntico.',
    linguisticFocus: 'Inglês informal, expressões idiomáticas e situações do dia a dia',
    icon: Laugh
  },
  {
    key: 'CRIME_LEGAL',
    label: 'Crime & Jurídico',
    shortLabel: 'Crime & Jurídico',
    tagline: 'Tribunais do Old Bailey, testemunhas desaparecidas e dilemas éticos.',
    linguisticFocus: 'Argumentação rigorosa, interrogatório e raciocínio crítico',
    icon: Scale
  }
];

const GENRE_META_MAP: Record<GenreKey, GenreMeta> = GENRE_LIBRARY.reduce(
  (acc, item) => {
    acc[item.key] = item;
    return acc;
  },
  {} as Record<GenreKey, GenreMeta>
);

const CEFR_FILTERS = ['ALL', 'A1', 'A2', 'B1', 'B2', 'C1', 'C2'] as const;

const normalizeStoryGenre = (rawGenre: string, storyId?: string): GenreKey => {
  const g = (rawGenre || '').toUpperCase().trim();
  if (g in GENRE_META_MAP) return g as GenreKey;
  if (g === 'MYSTERY_INVESTIGATION' || g === 'BUSINESS_NEGOTIATION') return 'ESPIONAGE';
  if (g === 'MYSTERY') return 'CRIME_LEGAL';
  if (g === 'EVERYDAY_SURVIVAL' || g === 'EVERYDAY') return 'COMEDY_SLICE_OF_LIFE';
  if (g === 'TRAVEL') return 'ADVENTURE';
  if (storyId === 'adv-dublin-morning') return 'COMEDY_SLICE_OF_LIFE';
  return 'ADVENTURE';
};

const REGISTER_META: Record<
  string,
  { label: string; badgeClass: string; hoverBorder: string }
> = {
  DIPLOMATIC: {
    label: 'Diplomático',
    badgeClass:
      'bg-[#E1EFEA] text-[#1B4332] border-[#245A46]/30 dark:bg-[#1D352B] dark:text-emerald-300 dark:border-emerald-500/30',
    hoverBorder: 'hover:border-[#245A46] dark:hover:border-emerald-500'
  },
  ANALYTICAL: {
    label: 'Analítico',
    badgeClass:
      'bg-[#E4EDF3] text-[#1E3F54] border-[#2B5773]/30 dark:bg-[#162936] dark:text-sky-300 dark:border-sky-500/30',
    hoverBorder: 'hover:border-[#2B5773] dark:hover:border-sky-500'
  },
  EMPATHETIC: {
    label: 'Empático',
    badgeClass:
      'bg-[#E1F1EE] text-[#154F47] border-[#1D6F63]/30 dark:bg-[#152F2C] dark:text-teal-300 dark:border-teal-500/30',
    hoverBorder: 'hover:border-[#1D6F63] dark:hover:border-teal-500'
  },
  ASSERTIVE: {
    label: 'Direto / Firme',
    badgeClass:
      'bg-[#FEF3C7] text-[#92400E] border-[#D97706]/30 dark:bg-[#33230A] dark:text-amber-300 dark:border-amber-500/30',
    hoverBorder: 'hover:border-[#D97706] dark:hover:border-amber-500'
  },
  CASUAL: {
    label: 'Informal',
    badgeClass:
      'bg-[#ECEAE4] text-[#44524C] border-[#566760]/30 dark:bg-[#1F312B] dark:text-[#9BA8A2] dark:border-[#3A5249]',
    hoverBorder: 'hover:border-[#566760] dark:hover:border-[#6E7D77]'
  }
};

const RESOLUTION_META: Record<
  string,
  { badge: string; title: string; badgeClass: string; iconBg: string }
> = {
  VICTORY_DEAL: {
    badge: 'Desfecho Ouro',
    title: 'Vitória Plena',
    badgeClass: 'bg-amber-100 text-amber-900 dark:bg-amber-950/50 dark:text-amber-200 border border-amber-300/60 dark:border-amber-700/50',
    iconBg: 'bg-[#245A46] text-amber-200'
  },
  DIPLOMATIC_SUCCESS: {
    badge: 'Desfecho Diplomático',
    title: 'Solução Estratégica',
    badgeClass: 'bg-[#E1EFEA] text-[#1B4332] dark:bg-[#1D352B] dark:text-emerald-300 border border-[#245A46]/30',
    iconBg: 'bg-[#245A46] text-white'
  },
  EXILE_COMPROMISE: {
    badge: 'Desfecho Alternativo',
    title: 'Rota de Compromisso',
    badgeClass: 'bg-[#E4EDF3] text-[#1E3F54] dark:bg-[#162936] dark:text-sky-300 border border-[#2B5773]/30',
    iconBg: 'bg-[#2B5773] text-white'
  },
  DEAD_END: {
    badge: 'Desfecho Crítico',
    title: 'Reviravolta Inesperada',
    badgeClass: 'bg-[#FEF3C7] text-[#92400E] dark:bg-[#33230A] dark:text-amber-300 border border-[#D97706]/30',
    iconBg: 'bg-[#D97706] text-white'
  }
};

interface AdventureActiveSession {
  storyId: string;
  currentNodeId: string;
  totalDecisions: number;
  attemptNumber: number;
  decisionHistory: Array<{
    fromNodeId?: string;
    choiceId?: string;
    label?: string;
    targetRegister?: string;
    targetChunk?: string;
    nextNodeId?: string;
    timestamp?: string;
  }>;
  updatedAt?: string;
}

interface AdventureProgressResponse {
  unlockedEndingsByStory: Record<string, string[]>;
  activeSessionsByStory: Record<string, AdventureActiveSession>;
  totalEndingsUnlocked: number;
  totalDecisionsMade: number;
}

const SCENE_ATMOSPHERE: Record<string, string> = {
  'adv-heathrow-01:lost-property-desk': 'Terminal 5 ao cair da tarde. O balcão de achados e perdidos está movimentado — sua postura diplomática pode abrir portas.',
  'adv-heathrow-01:cctv-room': 'Sala de monitoramento interno de Heathrow. Nos monitores, o rastro da maleta de couro grafite segue rumo ao Portão A14.',
  'adv-heathrow-01:gate-resolution-victory': 'Portão A14 antes do embarque para Zurique. O momento decisivo de recuperar o protótipo com elegância.',
  'adv-heathrow-01:zurich-courier-compromise': 'Balcão prioritário de Heathrow. A contingência internacional garantiu o lacre seguro da maleta na chegada à Suíça.',
  'adv-heathrow-01:security-checkpoint-hold': 'Corredor de trânsito internacional sob alerta de segurança. A pressa custou caro na conexão.',
  'adv-heathrow-01:security-interrogation': 'Sala formal de entrevista da segurança aeroportuária. Credenciais sob verificação rigorosa.',
  'adv-silicon-pitch:partner-opening': 'Sala de reuniões em Menlo Park com vista para as colinas douradas da Califórnia. Os sócios aguardam números sólidos.',
  'adv-silicon-pitch:due-diligence-deepdive': 'A mesa de investidores se inclina à frente: agora a discussão decisiva gira em torno de margens de IA e valuation.',
  'adv-silicon-pitch:term-sheet-discussion': 'Lounge privado dos sócios no fim da tarde. O term sheet da Série A está sobre a mesa.',
  'adv-silicon-pitch:strategic-bridge-offer': 'Fim de tarde dourado em Menlo Park. Uma parceria estratégica inteligente por marcos foi estruturada.',
  'adv-silicon-pitch:valuation-standoff': 'A sala esfriou após o ultimato de valuation. Na mesa de Sand Hill Road, alavancagem exige precisão diplomática.',
  'adv-silicon-pitch:skeptical-pushback': 'Corredor silencioso de vidro e travertino em Sand Hill Road após um pitch sem evidências quantitativas.',
  'adv-dublin-morning:bus-plaza-arrival': 'Amanhecer dourado na praça central de ônibus de Dublin. O ar fresco irlandês e um atendente simpático dão início à sua primeira manhã falando inglês.',
  'adv-dublin-morning:breakfast-cafe-counter': 'Cafeteria histórica de tijolos em Temple Bar com vapor de espresso e croissants quentinhos na vitrine.',
  'adv-dublin-morning:hostel-reception-early': 'Recepção acolhedora do hostel às margens do Rio Liffey logo após atravessar a Ha’penny Bridge.',
  'adv-dublin-morning:dublin-local-guide-ending': 'Sol da manhã na janela da cafeteria enquanto a barista Aoife anota dicas secretas de Dublin no seu caderno.',
  'adv-dublin-morning:dublin-cozy-checkin-ending': 'Check-in tranquilo, café da manhã quentinho e confiança total no seu inglês de viagem!',
  'adv-dublin-morning:dublin-rainy-detour': 'Uma garoa irlandesa inesperada no caminho errado — lembrar de usar "Excuse me, is there..." faz toda a diferença!',
  'adv-missing-witness:soho-interview': 'Meia-noite chuvosa em Soho. A luz âmbar dos lampiões reflete nas pedras molhadas enquanto Sarah observa a rua com cautela.',
  'adv-missing-witness:soho-clue-discovery': 'Londres envolta em névoa. Cada pista encontrada no apartamento de Julian aponta para uma fuga iminente.',
  'adv-missing-witness:docklands-informant': 'Noite fria às margens do Tâmisa em Canary Wharf. Confiança e discrição definem quem fala e quem silencia.',
  'adv-missing-witness:cold-trail-deadend': 'Névoa densa sobre as docas de Canary Wharf. O informante desapareceu e a pista esfriou antes da meia-noite.',
  'adv-missing-witness:kings-cross-interception': 'Plataforma noturna sob névoa e luz de estação. O trem internacional está prestes a partir.',
  'adv-missing-witness:scotland-yard-triumph': 'Amanhecer sobre Londres. As provas estão seguras e a testemunha sob proteção integral.',
  'adv-missing-witness:vienna-exile-escape': 'As luzes do trem noturno desaparecem na névoa rumo à Europa continental. O denunciante escapa ileso.',
  'adv-north-sea-survival:cold-shore-arrival': 'Tempestade feroz na costa rochosa da Escócia. O barco encalhou no basalto negro e o farol no penhasco é sua única proteção.',
  'adv-north-sea-survival:abandoned-lighthouse': 'Interior circular de granito do velho farol. O fogo na lareira combate o frio enquanto a chuva açoita a janela.',
  'adv-north-sea-survival:radio-transmitter-tower': 'Galeria superior do farol contra o temporal do Mar do Norte. O Canal 16 está aberto para o pedido de Mayday.',
  'adv-north-sea-survival:rescue-evacuation-victory': 'O céu começa a abrir sobre os penhascos escoceses com a chegada do helicóptero da Guarda Costeira.',
  'adv-north-sea-survival:lifeboat-dawn-rescue': 'Ao amanhecer, o barco de resgate RNLI surge guiado pelos seus sinalizadores vermelhos na enseada.',
  'adv-north-sea-survival:hypothermia-warning': 'A maré e o vento gelado tornaram a espera na praia crítica — buscar abrigo no farol teria evitado o risco.',
  'adv-alpine-connection:couchette-dispute': 'Cabine 12 do Nightjet Munique–Viena à meia-noite. Dois bilhetes impressos disputam o mesmo leito sob a neve bávara.',
  'adv-alpine-connection:conductor-negotiation': 'Corredor do expresso alpino sob luz âmbar. Diplomacia e clareza podem transformar um erro de sistema em um upgrade.',
  'adv-alpine-connection:border-customs-check': 'Fronteira nevada de Salzburgo durante a madrugada. Controle de passaportes e declaração formal de viagem.',
  'adv-alpine-connection:vienna-hauptbahnhof-triumph': 'Manhã clara na chegada a Viena após uma travessia alpina conduzida com fluência e cortesia exemplares.',
  'adv-alpine-connection:vienna-vip-arrival': 'Chegada impecável ao Lounge de Primeira Classe em Viena graças ao preparo impecável na fronteira.',
  'adv-alpine-connection:customs-secondary-delay': 'Inspeção secundária na plataforma gelada de Salzburgo após respostas imprecisas no controle de fronteira.',
  'adv-alpine-connection:rail-police-mediation': 'Vagão comum de poltronas durante a madrugada alpina — a hostilidade fechou a porta para soluções diplomáticas.',
  'adv-kingdom-of-ashes:citadel-war-council': 'Cidadela de obsidiana em Valen sob cinzas incandescentes. Sem espada, suas palavras diante do Conselho decidem o destino de dois impérios.',
  'adv-last-signal-earth:europa-signal-alert': 'Estação orbital Relay-9 sobre a lua gelada Europa. Uma transmissão humana criptografada surge após quarenta anos de silêncio absoluto da Terra.',
  'adv-thirty-days-fall:overpass-checkpoint': 'Trinta dias após o apagão continental. No viaduto arruinado ao cair da noite, confiar na pessoa certa vale a sobrevivência.',
  'adv-rise-of-emperor:senate-marble-hall': 'Senado Imperial de Aurélia sob luz de tochas. Três legiões marcham sobre a capital enquanto senadores negociam alianças antes do amanhecer.',
  'adv-lost-city-eldoria:jungle-temple-gate': 'Névoa densa na cordilheira andina. O portão dourado de Eldoria acaba de surgir — e mercenários rivais se aproximam com tochas.',
  'adv-operation-black-mirror:geneva-embassy-gala': 'Cúpula diplomática sob chuva em Genebra. Meia chave criptográfica acaba de mudar de mãos — exponha o infiltrado sem causar uma crise internacional.',
  'adv-house-that-remembers:manor-foyer-tape': 'Mansão Blackwood nas Terras Altas da Escócia. Uma fita cassete de 1984 acaba de pronunciar o seu nome no corredor silencioso.',
  'adv-letters-never-sent:rainy-bookshop-reunion': 'Livraria antiga sob chuva na Rue des Écoles em Paris. Um maço de cartas nunca enviadas traz de volta uma voz que você não ouvia há cinco anos.',
  'adv-terrible-week-london:london-umbrella-disaster': 'Segunda-feira caótica em Londres: guarda-chuva quebrado, ônibus errado e um café prestes a cair no paletó do seu novo chefe.',
  'adv-beyond-reasonable-doubt:old-bailey-cross-exam': 'Tribunal 4 do Old Bailey em Londres. A testemunha-chave acabou de se contradizer diante do júri — é o momento decisivo do contra-interrogatório.',
  'adv-ashes-chronicles-ep2:ember-crown-theft': 'Salão do Conselho de Obsidiana em Valen. Três meses após o pacto com Ignis, o roubo da Coroa de Brasas ameaça acender uma nova guerra.',
  'adv-black-mirror-ep2:vienna-cipher-colonnade': 'Pátio chuvoso do Palais Coburg em Viena à meia-noite. A enviada Natalia K. traz a continuação da cifra de Genebra — retórica e diplomacia de nível C2.',
  'adv-europa-echoes-ep2:quantum-bridge-window': 'Deck de observação da estação Relay-9 sobre Europa. Um feixe quântico efêmero de doze minutos conecta você diretamente ao Conselho da Biosfera da Terra.',
  'adv-old-bailey-appeal-ep2:supreme-court-opening': 'Suprema Corte do Reino Unido em Westminster sob chuva de fim de tarde. Lord Justice Sterling conduz um julgamento constitucional histórico sobre responsabilidade algorítmica.'
};

const CANONICAL_STORIES: AdventureStory[] = [
  {
    id: 'adv-missing-witness',
    title: 'The Missing Witness',
    synopsis: 'A high-stakes investigative mystery in rain-slicked London. As private detective Vance, interrogate key witnesses, inspect crime scenes and piece together clues before an international corporate trial begins.',
    targetCefr: 'B1',
    genre: 'MYSTERY',
    setting: 'Soho & Canary Wharf, London',
    estimatedMinutes: 40,
    totalNodes: 6,
    initialNodeId: 'soho-interview',
    coverImageUrl: '/images/adventures/covers/adv-missing-witness.jpg'
  },
  {
    id: 'adv-north-sea-survival',
    title: 'Stranded on the North Sea Coast',
    synopsis: 'After your boat engine stalls in a violent gale off the Scottish coast, manage hypothermia, secure emergency shelter in an abandoned lighthouse, and transmit a Mayday distress signal.',
    targetCefr: 'A2',
    genre: 'SURVIVAL',
    setting: 'Black Rock Cove, Scottish Coast',
    estimatedMinutes: 35,
    totalNodes: 4,
    initialNodeId: 'cold-shore-arrival',
    coverImageUrl: '/images/adventures/covers/adv-north-sea-survival.jpg'
  },
  {
    id: 'adv-alpine-connection',
    title: 'The Alpine Midnight Connection',
    synopsis: 'Travel through Central Europe on an overnight sleeper train. Resolve a double-booked couchette dispute diplomatically with fellow international passengers, negotiate with conductors and cross Alpine border checkpoints.',
    targetCefr: 'B1',
    genre: 'TRAVEL',
    setting: 'Munich-Vienna Nightjet Train',
    estimatedMinutes: 30,
    totalNodes: 4,
    initialNodeId: 'couchette-dispute',
    coverImageUrl: '/images/adventures/covers/adv-alpine-connection.jpg'
  }
];

const CANONICAL_NODES: Record<string, Record<string, AdventureNode>> = {
  'adv-missing-witness': {
    'soho-interview': {
      nodeId: 'soho-interview',
      sceneTitle: 'Scene 1: The Soho Corridor',
      locationName: 'Bloomsbury / Soho Corridor, London',
      characterName: 'Sarah Lin',
      narrativeText: "I saw Julian leaving the building around midnight. He seemed very nervous and was holding a charcoal briefcase.",
      audioPromptText: "I saw him leaving the building around midnight. He seemed very nervous.",
      sceneImageUrl: '/images/adventures/scenes/adv-missing-witness/soho-interview.jpg',
      characterAvatarUrl: '/images/adventures/characters/sarah-lin.jpg',
      isTerminal: false,
      resolutionType: null,
      choices: [
        {
          choiceId: 'inquire-nervousness',
          label: 'Perguntar sobre o nervosismo',
          spokenPrompt: "Could you tell me why he was so nervous?",
          targetRegister: 'DIPLOMATIC',
          targetChunk: 'why he was',
          nextNodeId: 'soho-clue-discovery',
          consequenceSummary: "Sarah reveals Julian received a threatening phone call regarding Vault 14."
        },
        {
          choiceId: 'inquire-direction',
          label: 'Perguntar para onde ele foi',
          spokenPrompt: "Which direction did he take when he left?",
          targetRegister: 'ANALYTICAL',
          targetChunk: 'which direction',
          nextNodeId: 'soho-clue-discovery',
          consequenceSummary: "Sarah confirms he fled on foot towards St. Giles Circus."
        },
        {
          choiceId: 'offer-protection',
          label: 'Garantir proteção e sigilo',
          spokenPrompt: "You can trust me. Did he mention any associate or contact?",
          targetRegister: 'DIPLOMATIC',
          targetChunk: 'trust me',
          nextNodeId: 'docklands-informant',
          consequenceSummary: "Sarah mentions Julian trusted Arthur Finch at Canary Wharf."
        }
      ]
    },
    'soho-clue-discovery': {
      nodeId: 'soho-clue-discovery',
      sceneTitle: 'Scene 2: Following the Clues',
      locationName: "Julian's Apartment, London",
      characterName: 'Officer Davies',
      narrativeText: "Detective, we secured the perimeter. We found a torn ticket stub and a pub matchbook near the desk.",
      audioPromptText: "Detective, we found a torn ticket stub and a pub matchbook near the desk.",
      sceneImageUrl: '/images/adventures/covers/adv-missing-witness.jpg',
      characterAvatarUrl: '/images/adventures/characters/officer-davies.jpg',
      isTerminal: false,
      resolutionType: null,
      choices: [
        {
          choiceId: 'inspect-ticket',
          label: 'Examinar bilhete de trem',
          spokenPrompt: "Could I inspect the ticket stub to check his destination?",
          targetRegister: 'ANALYTICAL',
          targetChunk: 'inspect the ticket',
          nextNodeId: 'kings-cross-interception',
          consequenceSummary: "The stub confirms Nightjet Berth 24 to Vienna leaving at 01:15!"
        },
        {
          choiceId: 'investigate-matchbook',
          label: 'Investigar o fósforo do pub',
          spokenPrompt: "Let us look at the Rusty Anchor matchbook from Canary Wharf.",
          targetRegister: 'ANALYTICAL',
          targetChunk: 'look at the matchbook',
          nextNodeId: 'docklands-informant',
          consequenceSummary: "Handwriting indicates a midnight meeting with Finch."
        }
      ]
    },
    'docklands-informant': {
      nodeId: 'docklands-informant',
      sceneTitle: 'Scene 3: The Waterfront Informant',
      locationName: 'The Rusty Anchor Pub, Canary Wharf',
      characterName: 'Arthur Finch',
      narrativeText: "London is cold tonight, detective, and curious people catch pneumonia. What makes you think I know anything about Julian?",
      audioPromptText: "What makes you think I know anything about Julian?",
      sceneImageUrl: '/images/adventures/covers/adv-missing-witness.jpg',
      characterAvatarUrl: undefined,
      isTerminal: false,
      resolutionType: null,
      choices: [
        {
          choiceId: 'present-credentials',
          label: 'Apresentar credenciais com discrição',
          spokenPrompt: "I am investigating corporate fraud and need to ensure Julian's safety.",
          targetRegister: 'DIPLOMATIC',
          targetChunk: 'ensure his safety',
          nextNodeId: 'kings-cross-interception',
          consequenceSummary: "Finch confirms Julian has the encrypted master drive at King's Cross Platform 3!"
        }
      ]
    },
    'kings-cross-interception': {
      nodeId: 'kings-cross-interception',
      sceneTitle: 'Scene 4: Platform Confrontation',
      locationName: "King's Cross Platform 3",
      characterName: 'Julian Vance',
      narrativeText: "Are you the investigator? I have the encrypted drive, but people are watching. If I stay in London, I won't make it to morning.",
      audioPromptText: "Are you the investigator? I have the encrypted drive, but I need protection.",
      sceneImageUrl: '/images/adventures/covers/adv-alpine-connection.jpg',
      characterAvatarUrl: undefined,
      isTerminal: false,
      resolutionType: null,
      choices: [
        {
          choiceId: 'offer-protection-deal',
          label: 'Oferecer custódia e proteção integral',
          spokenPrompt: "We have secured full witness protection for you. Scotland Yard is ready.",
          targetRegister: 'DIPLOMATIC',
          targetChunk: 'witness protection',
          nextNodeId: 'scotland-yard-triumph',
          consequenceSummary: "Julian hands over the titanium drive and agrees to testify!"
        },
        {
          choiceId: 'advise-exile',
          label: 'Aconselhar embarque e exílio seguro',
          spokenPrompt: "You should board the train and stay safe abroad until trial.",
          targetRegister: 'DIPLOMATIC',
          targetChunk: 'board the train',
          nextNodeId: 'vienna-exile-escape',
          consequenceSummary: "Julian boards the train safely into the European night."
        }
      ]
    },
    'scotland-yard-triumph': {
      nodeId: 'scotland-yard-triumph',
      sceneTitle: 'Resolution: Justice Served',
      locationName: 'New Scotland Yard',
      characterName: 'Chief Inspector Sterling',
      narrativeText: "Brilliant detective work. The master drive holds indisputable evidence. Julian Vance is secure under witness protection and arrest warrants have just been served across the City.",
      audioPromptText: "Brilliant work. Julian Vance is safe and the indictments are confirmed.",
      sceneImageUrl: '/images/adventures/covers/adv-missing-witness.jpg',
      characterAvatarUrl: undefined,
      choices: [],
      isTerminal: true,
      resolutionType: 'VICTORY_DEAL'
    },
    'vienna-exile-escape': {
      nodeId: 'vienna-exile-escape',
      sceneTitle: 'Resolution: The Shadow Departure',
      locationName: "King's Cross Station",
      characterName: 'Officer Davies',
      narrativeText: "The train has cleared the station limits. Julian is out of reach of the syndicate. The whistleblower lives to fight another day.",
      audioPromptText: "The whistleblower lives to fight another day.",
      sceneImageUrl: '/images/adventures/covers/adv-vienna-express.jpg',
      characterAvatarUrl: '/images/adventures/characters/officer-davies.jpg',
      choices: [],
      isTerminal: true,
      resolutionType: 'EXILE_COMPROMISE'
    }
  },
  'adv-north-sea-survival': {
    'cold-shore-arrival': {
      nodeId: 'cold-shore-arrival',
      sceneTitle: 'Scene 1: The Wreckage Shore',
      locationName: 'Black Rock Cove, Scottish Coast',
      characterName: 'Captain Murdoch',
      narrativeText: "Our engine is completely flooded! The gale is getting worse and night is falling. We need to find shelter before hypothermia sets in!",
      audioPromptText: "Our engine is completely flooded! We need to find shelter before hypothermia sets in!",
      sceneImageUrl: '/images/adventures/scenes/adv-north-sea-survival/cold-shore-arrival.jpg',
      characterAvatarUrl: undefined,
      isTerminal: false,
      resolutionType: null,
      choices: [
        {
          choiceId: 'climb-lighthouse',
          label: 'Subir o penhasco até o farol',
          spokenPrompt: "Let us climb up the rocks to the old lighthouse for shelter.",
          targetRegister: 'ASSERTIVE',
          targetChunk: 'climb up to the lighthouse',
          nextNodeId: 'abandoned-lighthouse',
          consequenceSummary: "You ascend the bluffs and reach the solid granite lighthouse."
        },
        {
          choiceId: 'salvage-boat',
          label: 'Resgatar sinalizadores do barco',
          spokenPrompt: "Let us check the boat emergency box for flares before leaving.",
          targetRegister: 'ANALYTICAL',
          targetChunk: 'check the boat for flares',
          nextNodeId: 'abandoned-lighthouse',
          consequenceSummary: "You secure two marine flares and a dry woolen blanket."
        }
      ]
    },
    'abandoned-lighthouse': {
      nodeId: 'abandoned-lighthouse',
      sceneTitle: 'Scene 2: Inside the Granite Tower',
      locationName: 'Lighthouse Quarters',
      characterName: 'Captain Murdoch',
      narrativeText: "The granite walls block the gale, but my hands are shivering. We must build a fire and check if the radio transmitter still has battery.",
      audioPromptText: "We must build a fire and check if the radio transmitter still has battery.",
      sceneImageUrl: '/images/adventures/scenes/adv-north-sea-survival/abandoned-lighthouse.jpg',
      characterAvatarUrl: undefined,
      isTerminal: false,
      resolutionType: null,
      choices: [
        {
          choiceId: 'start-fire',
          label: 'Acender fogueira com madeira seca',
          spokenPrompt: "I will start a fire with the dry driftwood in the hearth.",
          targetRegister: 'DIPLOMATIC',
          targetChunk: 'start a fire with dry wood',
          nextNodeId: 'radio-transmitter-tower',
          consequenceSummary: "The warm fire restores your core body heat and illuminates the staircase."
        }
      ]
    },
    'radio-transmitter-tower': {
      nodeId: 'radio-transmitter-tower',
      sceneTitle: 'Scene 3: The Mayday Call',
      locationName: 'Lantern Gallery',
      characterName: 'Captain Murdoch',
      narrativeText: "The meter shows green on emergency Channel 16! Press the microphone key and state our Mayday distress call clearly!",
      audioPromptText: "Press the microphone key and state our Mayday distress call clearly!",
      sceneImageUrl: '/images/adventures/covers/adv-north-sea-survival.jpg',
      characterAvatarUrl: undefined,
      isTerminal: false,
      resolutionType: null,
      choices: [
        {
          choiceId: 'send-mayday',
          label: 'Transmitir pedido de socorro Mayday',
          spokenPrompt: "Mayday, Mayday, we are stranded at Black Rock Lighthouse coordinates.",
          targetRegister: 'ASSERTIVE',
          targetChunk: 'mayday, mayday',
          nextNodeId: 'rescue-evacuation-victory',
          consequenceSummary: "Coast Guard SAR confirms receipt and deploys Rescue Helicopter 193!"
        }
      ]
    },
    'rescue-evacuation-victory': {
      nodeId: 'rescue-evacuation-victory',
      sceneTitle: 'Resolution: Coastal Salvation',
      locationName: 'Lighthouse Helipad',
      characterName: 'Flight Paramedic Ross',
      narrativeText: "Fantastic discipline down there! You secured shelter, stabilized body heat and gave perfect radio coordinates. You are heading home safe!",
      audioPromptText: "You are heading home safe!",
      sceneImageUrl: '/images/adventures/covers/adv-north-sea-survival.jpg',
      characterAvatarUrl: undefined,
      choices: [],
      isTerminal: true,
      resolutionType: 'VICTORY_DEAL'
    }
  },
  'adv-alpine-connection': {
    'couchette-dispute': {
      nodeId: 'couchette-dispute',
      sceneTitle: 'Scene 1: The Disputed Couchette',
      locationName: 'Carriage 12, Nightjet Munich-Vienna',
      characterName: 'Herr Weber',
      narrativeText: "Excuse me! I believe there is an error. You are occupying Berth 42, but my reservation printout clearly states this berth was assigned to me in Munich.",
      audioPromptText: "Excuse me! I believe there is an error regarding Berth 42.",
      sceneImageUrl: '/images/adventures/scenes/adv-alpine-connection/couchette-dispute.jpg',
      characterAvatarUrl: undefined,
      isTerminal: false,
      resolutionType: null,
      choices: [
        {
          choiceId: 'diplomatic-check',
          label: 'Comparar reservas e chamar o condutor',
          spokenPrompt: "Could we compare our reservation slips and ask the conductor for assistance?",
          targetRegister: 'DIPLOMATIC',
          targetChunk: 'compare our reservation slips',
          nextNodeId: 'conductor-negotiation',
          consequenceSummary: "Herr Weber appreciates your polite composure and calls conductor Franz."
        }
      ]
    },
    'conductor-negotiation': {
      nodeId: 'conductor-negotiation',
      sceneTitle: 'Scene 2: Conductor Negotiation',
      locationName: 'Carriage Corridor',
      characterName: 'Conductor Franz',
      narrativeText: "Guten Abend. I see the central booking server duplicated Berth 42. Unfortunately, all standard berths in this carriage are occupied.",
      audioPromptText: "All standard berths are occupied due to a booking glitch.",
      sceneImageUrl: '/images/adventures/scenes/adv-vienna-express/couchette-dispute.jpg',
      characterAvatarUrl: undefined,
      isTerminal: false,
      resolutionType: null,
      choices: [
        {
          choiceId: 'request-upgrade',
          label: 'Solicitar upgrade de cortesia',
          spokenPrompt: "Would it be possible to arrange a complimentary upgrade given the booking error?",
          targetRegister: 'DIPLOMATIC',
          targetChunk: 'complimentary upgrade',
          nextNodeId: 'border-customs-check',
          consequenceSummary: "Franz grants you a private Deluxe Sleeper compartment in Car 14!"
        }
      ]
    },
    'border-customs-check': {
      nodeId: 'border-customs-check',
      sceneTitle: 'Scene 3: Alpine Border Crossing',
      locationName: 'Salzburg Frontier',
      characterName: 'Officer Schmidt',
      narrativeText: "Guten Abend. Austrian Border Control. Please state the primary purpose of your trip to Vienna and present your identification.",
      audioPromptText: "Please state the primary purpose of your trip to Vienna.",
      sceneImageUrl: '/images/adventures/covers/adv-alpine-connection.jpg',
      characterAvatarUrl: undefined,
      isTerminal: false,
      resolutionType: null,
      choices: [
        {
          choiceId: 'declare-purpose',
          label: 'Declarar propósito de viagem com clareza',
          spokenPrompt: "I am traveling to Vienna for business meetings and cultural exploration.",
          targetRegister: 'DIPLOMATIC',
          targetChunk: 'traveling to vienna for business',
          nextNodeId: 'vienna-hauptbahnhof-triumph',
          consequenceSummary: "Officer Schmidt stamps your passport with an approving smile."
        }
      ]
    },
    'vienna-hauptbahnhof-triumph': {
      nodeId: 'vienna-hauptbahnhof-triumph',
      sceneTitle: 'Resolution: Ringstrasse Morning',
      locationName: 'Wien Hauptbahnhof Platform 7',
      characterName: 'Conductor Franz',
      narrativeText: "Here we are, Vienna Central Station! Thank you for handling last night's misunderstanding with such exemplary elegance and English fluency. Welcome to Vienna!",
      audioPromptText: "Welcome to Vienna Central Station!",
      sceneImageUrl: '/images/adventures/covers/adv-vienna-express.jpg',
      characterAvatarUrl: undefined,
      choices: [],
      isTerminal: true,
      resolutionType: 'VICTORY_DEAL'
    }
  }
};

export const AdventurePage: React.FC = () => {
  const [stories, setStories] = useState<AdventureStory[]>([]);
  const [selectedStory, setSelectedStory] = useState<AdventureStory | null>(null);
  const [currentNode, setCurrentNode] = useState<AdventureNode | null>(null);
  const [nodeStack, setNodeStack] = useState<AdventureNode[]>([]);
  const [nodeHistory, setNodeHistory] = useState<string[]>([]);
  const [dialogueLog, setDialogueLog] = useState<TurnLog[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [submittingChoiceId, setSubmittingChoiceId] = useState<string | null>(null);
  const [showTranscript, setShowTranscript] = useState<boolean>(false);
  const [sceneEnteredAt, setSceneEnteredAt] = useState<number>(Date.now());

  // Estados do Teatro Cinematográfico em Tela Cheia
  const [isArtFocusMode, setIsArtFocusMode] = useState<boolean>(false);

  // Estados do Case Notebook Retrátil
  const [isNotebookOpen, setIsNotebookOpen] = useState<boolean>(false);
  const [notebookTab, setNotebookTab] = useState<'clues' | 'characters' | 'objectives' | 'journal' | 'vocabulary'>('clues');
  const [collectedClues, setCollectedClues] = useState<ClueItem[]>([]);
  const [discoveredVocabulary, setDiscoveredVocabulary] = useState<Array<{ word: string; saved: boolean }>>([]);
  const [savedSuccessMessage, setSavedSuccessMessage] = useState<string | null>(null);

  // Finais desbloqueados e sessões ativas sincronizados com o banco de dados
  const [unlockedEndings, setUnlockedEndings] = useState<Record<string, string[]>>({});
  const [activeSessions, setActiveSessions] = useState<Record<string, AdventureActiveSession>>({});

  // Filtros da Biblioteca de 10 Gêneros, Níveis CEFR (A1 -> C2) e Séries
  const [selectedGenre, setSelectedGenre] = useState<'ALL' | GenreKey>('ALL');
  const [selectedCefr, setSelectedCefr] = useState<(typeof CEFR_FILTERS)[number]>('ALL');
  const [onlySequels, setOnlySequels] = useState<boolean>(false);

  // Feedback da última decisão escolhida
  const [lastDecisionOutcome, setLastDecisionOutcome] = useState<{
    feedbackTitle: string;
    feedback: string;
    chosenPrompt: string;
    chosenRegister: string;
    targetChunk?: string;
    pragmaticScore: number;
    lieRecorded: boolean;
  } | null>(null);

  const { speak, stop: stopSpeech, isSpeaking } = useSpeech();

  const registerUnlockedEnding = (storyId: string, terminalNodeId: string) => {
    setUnlockedEndings(prev => {
      const existing = prev[storyId] || [];
      if (existing.includes(terminalNodeId)) return prev;
      return { ...prev, [storyId]: [...existing, terminalNodeId] };
    });
    setActiveSessions(prev => {
      if (!prev[storyId]) return prev;
      const next = { ...prev };
      delete next[storyId];
      return next;
    });
  };

  const getRegisterMeta = (register?: string) => {
    const key = (register || 'DIPLOMATIC').toUpperCase();
    return REGISTER_META[key] || REGISTER_META.DIPLOMATIC;
  };

  const getResolutionMeta = (resolutionType?: string | null) => {
    const key = (resolutionType || 'VICTORY_DEAL').toUpperCase();
    return RESOLUTION_META[key] || RESOLUTION_META.VICTORY_DEAL;
  };

  const getStoryCoverUrl = (story: AdventureStory): string => {
    return story.coverImageUrl || STORY_COVER_MAP[story.id] || '/images/adventures/covers/adv-missing-witness.jpg';
  };

  const getSceneImageUrl = (node: AdventureNode | null, story: AdventureStory | null): string => {
    if (node?.sceneImageUrl) return node.sceneImageUrl;
    if (story) return getStoryCoverUrl(story);
    return '/images/adventures/covers/adv-missing-witness.jpg';
  };

  const getSceneAtmosphere = (story: AdventureStory | null, node: AdventureNode | null): string => {
    if (!node) return '';
    const key = story ? `${story.id}:${node.nodeId}` : '';
    return (
      SCENE_ATMOSPHERE[key] ||
      `Ambiente em ${node.locationName} — observe os detalhes da cena e escolha o tom ideal para conduzir o diálogo.`
    );
  };

  const getCharacterInitials = (name: string): string => {
    const parts = name.trim().split(/\s+/).filter(Boolean);
    if (parts.length === 0) return 'IA';
    if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
    return `${parts[0][0]}${parts[parts.length - 1][0]}`.toUpperCase();
  };

  const exitTheater = () => {
    stopSpeech();
    setSelectedStory(null);
    setCurrentNode(null);
    setIsArtFocusMode(false);
    setShowTranscript(false);
    setIsNotebookOpen(false);
  };

  // Trava scroll da página de fundo e trata ESC no modo tela cheia
  useEffect(() => {
    if (!selectedStory) return;
    const prevOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';

    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (isNotebookOpen) {
          setIsNotebookOpen(false);
        } else if (showTranscript) {
          setShowTranscript(false);
        } else if (isArtFocusMode) {
          setIsArtFocusMode(false);
        } else {
          exitTheater();
        }
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => {
      document.body.style.overflow = prevOverflow;
      window.removeEventListener('keydown', handleKeyDown);
    };
  }, [selectedStory, isNotebookOpen, showTranscript, isArtFocusMode]);

  const fetchProgress = async () => {
    try {
      const progress = await api.get<AdventureProgressResponse>('/adventures/progress');
      if (progress) {
        setUnlockedEndings(progress.unlockedEndingsByStory || {});
        setActiveSessions(progress.activeSessionsByStory || {});
      }
    } catch {
      // Mantém estado atual caso não autenticado ou offline
    }
  };

  // Carregar Catálogo de Histórias e Progresso Persistido no Banco
  const fetchStories = async () => {
    try {
      setLoading(true);
      const [storiesRes, progressRes] = await Promise.all([
        api.get<AdventureStory[]>('/adventures'),
        api.get<AdventureProgressResponse>('/adventures/progress').catch(() => null)
      ]);
      if (storiesRes && storiesRes.length > 0) {
        setStories(storiesRes);
      } else {
        setStories(CANONICAL_STORIES);
      }
      if (progressRes) {
        setUnlockedEndings(progressRes.unlockedEndingsByStory || {});
        setActiveSessions(progressRes.activeSessionsByStory || {});
      }
    } catch {
      setStories(CANONICAL_STORIES);
    } finally {
      setLoading(false);
    }
  };

  const selectStory = async (story: AdventureStory, forceFreshStart = false) => {
    stopSpeech();
    setSelectedStory(story);
    setIsArtFocusMode(false);
    setNodeStack([]);
    setNodeHistory([]);
    setDialogueLog([]);
    setCollectedClues([]);
    setDiscoveredVocabulary([]);
    setLastDecisionOutcome(null);
    setShowTranscript(false);
    setSubmittingChoiceId(null);

    const savedSession = !forceFreshStart ? activeSessions[story.id] : undefined;
    const activeNodeId = savedSession?.currentNodeId || story.initialNodeId;

    if (savedSession?.decisionHistory?.length) {
      const restoredClues: ClueItem[] = savedSession.decisionHistory.map((item, idx) => ({
        id: `restored-${idx}-${item.choiceId || idx}`,
        title: `${item.label || 'Decisão anterior'} (${getRegisterMeta(item.targetRegister).label})`,
        description: item.targetChunk
          ? `Expressão-chave utilizada: "${item.targetChunk}"`
          : 'Decisão salva na sua sessão em andamento.',
        unlockedAt: item.timestamp ? new Date(item.timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) : undefined
      }));
      setCollectedClues(restoredClues);

      const restoredVocab = savedSession.decisionHistory
        .map(item => item.targetChunk)
        .filter((w): w is string => Boolean(w))
        .filter((w, i, arr) => arr.findIndex(x => x.toLowerCase() === w.toLowerCase()) === i)
        .map(word => ({ word, saved: false }));
      setDiscoveredVocabulary(restoredVocab);
    }

    try {
      const node = await api.get<AdventureNode>(`/adventures/${story.id}/nodes/${activeNodeId}`);
      const resolvedNode =
        node && node.nodeId
          ? node
          : CANONICAL_NODES[story.id]?.[activeNodeId] || CANONICAL_NODES['adv-missing-witness']['soho-interview'];

      setCurrentNode(resolvedNode);
      setSceneEnteredAt(Date.now());
      setNodeHistory([resolvedNode.sceneTitle]);
      setDialogueLog([
        {
          id: 'init-' + Date.now(),
          speaker: 'CHARACTER',
          speakerName: resolvedNode.characterName,
          characterAvatarUrl: resolvedNode.characterAvatarUrl,
          text: resolvedNode.narrativeText,
          timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
        }
      ]);
    } catch {
      const fallbackNode =
        CANONICAL_NODES[story.id]?.[activeNodeId] || CANONICAL_NODES['adv-missing-witness']['soho-interview'];
      setCurrentNode(fallbackNode);
      setSceneEnteredAt(Date.now());
      setNodeHistory([fallbackNode.sceneTitle]);
      setDialogueLog([
        {
          id: 'init-' + Date.now(),
          speaker: 'CHARACTER',
          speakerName: fallbackNode.characterName,
          characterAvatarUrl: fallbackNode.characterAvatarUrl,
          text: fallbackNode.narrativeText,
          timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
        }
      ]);
    }
  };

  useEffect(() => {
    fetchStories();
  }, []);

  // Processar Escolha Ramificada em Card
  const handleSelectChoice = async (choice: AdventureChoice) => {
    if (!selectedStory || !currentNode || submittingChoiceId) return;

    stopSpeech();
    setSubmittingChoiceId(choice.choiceId);
    const reactionTimeMs = Math.max(500, Math.min(60000, Date.now() - sceneEnteredAt));

    const previousNode = currentNode;

    // Registra fala escolhida no histórico da jornada
    setDialogueLog(prev => [
      ...prev,
      {
        id: 'student-' + Date.now(),
        speaker: 'STUDENT',
        speakerName: 'Você',
        text: choice.spokenPrompt,
        communicativeIntent: getRegisterMeta(choice.targetRegister).label,
        timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
      }
    ]);

    try {
      const result: any = await api.post(
        `/adventures/${selectedStory.id}/nodes/${currentNode.nodeId}/decide`,
        {
          selectedChoiceId: choice.choiceId,
          studentSpokenText: choice.spokenPrompt,
          reactionTimeMs
        }
      );

      const nextNode: AdventureNode =
        result?.nextNode && result.nextNode.nodeId
          ? result.nextNode
          : CANONICAL_NODES[selectedStory.id]?.[choice.nextNodeId] || previousNode;

      setNodeStack(prev => [...prev, previousNode]);
      setCurrentNode(nextNode);
      setSceneEnteredAt(Date.now());
      setNodeHistory(prev => [...prev, nextNode.sceneTitle]);

      setDialogueLog(prev => [
        ...prev,
        {
          id: 'char-' + Date.now(),
          speaker: 'CHARACTER',
          speakerName: nextNode.characterName,
          characterAvatarUrl: nextNode.characterAvatarUrl,
          text: nextNode.narrativeText,
          pedagogicalNote: result?.feedback || choice.consequenceSummary,
          timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
        }
      ]);

      setLastDecisionOutcome({
        feedbackTitle: result?.feedbackTitle || 'Decisão Registrada',
        feedback: result?.feedback || choice.consequenceSummary,
        chosenPrompt: choice.spokenPrompt,
        chosenRegister: choice.targetRegister,
        targetChunk: choice.targetChunk,
        pragmaticScore: Math.round((result?.pragmaticMatchScore ?? 0.95) * 100),
        lieRecorded: Boolean(result?.lieEvidenceRecorded)
      });

      // Desbloqueia evento/pista da ramificação no Case Notebook
      setCollectedClues(prev => {
        const clueId = `${previousNode.nodeId}-${choice.choiceId}`;
        if (prev.some(c => c.id === clueId)) return prev;
        return [
          ...prev,
          {
            id: clueId,
            title: `${choice.label} (${getRegisterMeta(choice.targetRegister).label})`,
            description: choice.consequenceSummary,
            unlockedAt: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
          }
        ];
      });

      // Desbloqueia expressão-chave (chunk) para revisão no FSRS
      if (choice.targetChunk) {
        setDiscoveredVocabulary(prev => {
          if (prev.some(v => v.word.toLowerCase() === choice.targetChunk.toLowerCase())) return prev;
          return [...prev, { word: choice.targetChunk, saved: false }];
        });
      }

      // Se atingiu um desfecho final, marca no rastreador de finais da história e sincroniza com o banco
      if (nextNode.isTerminal) {
        registerUnlockedEnding(selectedStory.id, nextNode.nodeId);
      }
      fetchProgress();
    } catch {
      const fallbackNext = CANONICAL_NODES[selectedStory.id]?.[choice.nextNodeId];
      if (fallbackNext) {
        setNodeStack(prev => [...prev, previousNode]);
        setCurrentNode(fallbackNext);
        setSceneEnteredAt(Date.now());
        setNodeHistory(prev => [...prev, fallbackNext.sceneTitle]);
        setDialogueLog(prev => [
          ...prev,
          {
            id: 'char-' + Date.now(),
            speaker: 'CHARACTER',
            speakerName: fallbackNext.characterName,
            characterAvatarUrl: fallbackNext.characterAvatarUrl,
            text: fallbackNext.narrativeText,
            pedagogicalNote: choice.consequenceSummary,
            timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
          }
        ]);
        setLastDecisionOutcome({
          feedbackTitle: 'Consequência Narrativa',
          feedback: choice.consequenceSummary,
          chosenPrompt: choice.spokenPrompt,
          chosenRegister: choice.targetRegister,
          targetChunk: choice.targetChunk,
          pragmaticScore: 95,
          lieRecorded: false
        });
        if (fallbackNext.isTerminal) {
          registerUnlockedEnding(selectedStory.id, fallbackNext.nodeId);
        }
      }
    } finally {
      setSubmittingChoiceId(null);
    }
  };

  // Voltar 1 decisão para testar outro ramo da encruzilhada
  const handleStepBack = () => {
    if (nodeStack.length === 0) return;
    stopSpeech();
    const prevNode = nodeStack[nodeStack.length - 1];
    setNodeStack(prev => prev.slice(0, -1));
    setNodeHistory(prev => prev.slice(0, -1));
    setCurrentNode(prevNode);
    setLastDecisionOutcome(null);
    setSceneEnteredAt(Date.now());
  };

  // Salvar Termo no FSRS Flashcards com Sincronização Relacional
  const handleSaveToFsrs = async (vocabWord: string) => {
    try {
      // 1. Tenta endpoint relacional de aventura que sincroniza adventure_vocabulary_encounters
      try {
        await api.post('/adventures/vocabulary/send-to-srs', { word: vocabWord });
      } catch {
        // Fallback para persistência direta em SRS
        await api.post('/srs/cards', {
          expression: vocabWord,
          translationPt: 'Termo descoberto na aventura: ' + (selectedStory?.title || 'English Adventure'),
          contextSentence: `Context: Encountered during the investigation of "${currentNode?.sceneTitle || 'Scene'}".`,
          notes: 'Origem: English Adventures (Case Notebook)'
        });
      }

      setDiscoveredVocabulary(prev =>
        prev.map(v => (v.word === vocabWord ? { ...v, saved: true } : v))
      );

      setSavedSuccessMessage(`"${vocabWord}" foi salvo com sucesso no seu deck do FSRS v4!`);
      setTimeout(() => setSavedSuccessMessage(null), 3500);
    } catch (err: any) {
      setSavedSuccessMessage(err.message || 'Falha ao salvar no FSRS.');
      setTimeout(() => setSavedSuccessMessage(null), 3500);
    }
  };

  const playSceneAudio = (text: string) => {
    if (isSpeaking) {
      stopSpeech();
    } else {
      speak(text);
    }
  };

  const restartAdventure = async () => {
    if (!selectedStory) return;
    try {
      await api.post(`/adventures/${selectedStory.id}/reset`, {});
    } catch {
      // Continua reinício local caso offline
    }
    setActiveSessions(prev => {
      const next = { ...prev };
      delete next[selectedStory.id];
      return next;
    });
    selectStory(selectedStory, true);
  };

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] gap-3">
        <RefreshCw className="h-8 w-8 animate-spin text-[#245A46] dark:text-[#388A6B]" />
        <p className="text-sm font-medium text-[#566760] dark:text-[#9BA8A2]">
          Carregando narrativas interativas e dossiês de personagens...
        </p>
      </div>
    );
  }

  const filteredStories = stories.filter(story => {
    const genreMatch =
      selectedGenre === 'ALL' || normalizeStoryGenre(story.genre, story.id) === selectedGenre;
    const cefrMatch =
      selectedCefr === 'ALL' || (story.targetCefr || '').toUpperCase() === selectedCefr;
    const sequelMatch = !onlySequels || Boolean(SEQUEL_SERIES_META[story.id]);
    return genreMatch && cefrMatch && sequelMatch;
  });

  const genreCounts: Record<GenreKey, number> = GENRE_LIBRARY.reduce(
    (acc, g) => {
      acc[g.key] = stories.filter(s => normalizeStoryGenre(s.genre, s.id) === g.key).length;
      return acc;
    },
    {} as Record<GenreKey, number>
  );

  const activeGenreMeta = selectedGenre !== 'ALL' ? GENRE_META_MAP[selectedGenre] : null;

  return (
    <div className="mx-auto max-w-6xl px-4 sm:px-6 py-6 space-y-6 animate-fadeIn relative">
      {/* Topo / Header da Página */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 border-b border-[#E6E4DD] dark:border-[#273E36] pb-5">
        <div className="flex items-center gap-3.5">
          <div className="relative h-12 w-12 rounded-xl overflow-hidden border border-[#245A46]/60 shadow-xs shrink-0 bg-[#162420] ring-1 ring-[#D4AF37]/30">
            <img
              src="/english-adventures-logo.jpg"
              alt="English Adventures Official Logo"
              className="h-full w-full object-cover"
            />
          </div>
          <div>
            <div className="flex items-center gap-2 flex-wrap">
              <h1 className="text-2xl font-bold tracking-tight text-[#1B3029] dark:text-[#F3F4F1] font-serif">
                English Adventures
              </h1>
              <span className="px-2 py-0.5 rounded-md bg-[#245A46] text-white text-[11px] font-mono font-bold">
                10 Gêneros • {stories.length} Histórias
              </span>
            </div>
            <p className="text-xs text-[#566760] dark:text-[#9BA8A2]">
              Biblioteca interativa completa do A1 ao C2 — narrativas envolventes, personagens recorrentes e finais múltiplos
            </p>
          </div>
        </div>

        {/* Contador Global de Finais Desbloqueados */}
        <div className="flex items-center gap-3">
          <div className="flex items-center gap-2 px-3.5 py-2 rounded-xl bg-[#ECEAE4]/80 dark:bg-[#162420] text-[#1B3029] dark:text-[#F3F4F1] border border-[#E6E4DD] dark:border-[#273E36]">
            <GitBranch className="h-4 w-4 text-[#245A46] dark:text-[#388A6B]" />
            <span className="text-xs font-mono font-semibold">
              {Object.values(unlockedEndings).reduce((acc, arr) => acc + arr.length, 0)} finais desbloqueados
            </span>
          </div>
        </div>
      </div>

      {/* Biblioteca de 10 Gêneros + Filtro CEFR (A1 a C1) */}
      <section className="rounded-2xl border border-[#DFD9CC] dark:border-[#243B32] bg-[#F7F5EF]/80 dark:bg-[#0E1A15]/90 p-4 sm:p-5 space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="flex items-center gap-2 text-xs font-mono uppercase tracking-wider text-[#245A46] dark:text-[#E5A93C] font-bold">
            <Library className="h-4 w-4" />
            <span>Biblioteca de Gêneros</span>
            <span className="text-[#566760] dark:text-[#9BA8A2] font-normal normal-case tracking-normal">
              • Exibindo {filteredStories.length} de {stories.length}
            </span>
          </div>

          {/* Filtro de Nível CEFR */}
          <div className="flex items-center gap-1.5 flex-wrap">
            <span className="text-[11px] font-mono text-[#566760] dark:text-[#9BA8A2] mr-1">
              Nível CEFR:
            </span>
            {CEFR_FILTERS.map(level => {
              const isActive = selectedCefr === level;
              return (
                <button
                  key={level}
                  type="button"
                  onClick={() => setSelectedCefr(level)}
                  className={`px-2.5 py-1 rounded-lg text-[11px] font-mono font-bold transition-all cursor-pointer border ${
                    isActive
                      ? 'bg-[#1C4F3C] dark:bg-[#E5A93C] text-white dark:text-[#070E0B] border-transparent shadow-xs'
                      : 'bg-white/70 dark:bg-[#13221C] text-[#44524C] dark:text-[#9FB0A8] border-[#DFD9CC] dark:border-[#243B32] hover:border-[#245A46] dark:hover:border-[#E5A93C]/50'
                  }`}
                >
                  {level === 'ALL' ? 'Todos' : level}
                </button>
              );
            })}
            <button
              type="button"
              onClick={() => setOnlySequels(prev => !prev)}
              className={`ml-1 inline-flex items-center gap-1 px-2.5 py-1 rounded-lg text-[11px] font-mono font-bold transition-all cursor-pointer border ${
                onlySequels
                  ? 'bg-[#E5A93C] text-[#070E0B] border-transparent shadow-xs'
                  : 'bg-white/70 dark:bg-[#13221C] text-[#44524C] dark:text-[#E5A93C] border-[#E5A93C]/40 hover:border-[#E5A93C]'
              }`}
            >
              <Sparkles className="h-3 w-3" />
              <span>Séries Ep. 2</span>
            </button>
          </div>
        </div>

        {/* Prateleira dos 10 Gêneros */}
        <div className="flex items-center gap-2 flex-wrap">
          <button
            type="button"
            onClick={() => setSelectedGenre('ALL')}
            className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold transition-all cursor-pointer border ${
              selectedGenre === 'ALL'
                ? 'bg-[#1C4F3C] dark:bg-[#E5A93C] text-white dark:text-[#070E0B] border-transparent shadow-xs'
                : 'bg-white/80 dark:bg-[#13221C] text-[#2C3E36] dark:text-[#C5D1CB] border-[#DFD9CC] dark:border-[#243B32] hover:border-[#245A46] dark:hover:border-[#E5A93C]/50'
            }`}
          >
            <Sparkles className="h-3.5 w-3.5" />
            <span>Todos os Gêneros</span>
            <span
              className={`px-1.5 py-0.2 rounded-md text-[10px] font-mono ${
                selectedGenre === 'ALL'
                  ? 'bg-black/15 text-current'
                  : 'bg-[#ECEAE4] dark:bg-[#1A2E26] text-[#566760] dark:text-[#9BA8A2]'
              }`}
            >
              {stories.length}
            </span>
          </button>

          {GENRE_LIBRARY.map(genre => {
            const Icon = genre.icon;
            const isActive = selectedGenre === genre.key;
            const count = genreCounts[genre.key] || 0;
            return (
              <button
                key={genre.key}
                type="button"
                onClick={() => setSelectedGenre(genre.key)}
                className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold transition-all cursor-pointer border ${
                  isActive
                    ? 'bg-[#1C4F3C] dark:bg-[#E5A93C] text-white dark:text-[#070E0B] border-transparent shadow-xs'
                    : 'bg-white/80 dark:bg-[#13221C] text-[#2C3E36] dark:text-[#C5D1CB] border-[#DFD9CC] dark:border-[#243B32] hover:border-[#245A46] dark:hover:border-[#E5A93C]/50'
                }`}
              >
                <Icon className="h-3.5 w-3.5" />
                <span>{genre.shortLabel}</span>
                <span
                  className={`px-1.5 py-0.2 rounded-md text-[10px] font-mono ${
                    isActive
                      ? 'bg-black/15 text-current'
                      : 'bg-[#ECEAE4] dark:bg-[#1A2E26] text-[#566760] dark:text-[#9BA8A2]'
                  }`}
                >
                  {count}
                </span>
              </button>
            );
          })}
        </div>

        {/* Faixa Editorial do Gênero Selecionado */}
        {activeGenreMeta && (
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 rounded-xl bg-[#E9EFEA]/70 dark:bg-[#13241D] border border-[#245A46]/25 dark:border-[#379472]/30 px-4 py-3 animate-fadeIn">
            <div className="flex items-start gap-3">
              <div className="p-2 rounded-lg bg-[#1C4F3C] dark:bg-[#E5A93C]/15 text-white dark:text-[#E5A93C] shrink-0 mt-0.5">
                <activeGenreMeta.icon className="h-4 w-4" />
              </div>
              <div className="space-y-0.5">
                <h2 className="text-sm font-bold font-serif text-[#14251E] dark:text-[#F4F5F0]">
                  {activeGenreMeta.label}
                </h2>
                <p className="text-xs text-[#44524C] dark:text-[#B8C6BF]">
                  {activeGenreMeta.tagline}
                </p>
                <p className="text-[11px] font-mono text-[#1C4F3C] dark:text-[#379472]">
                  Foco linguístico: {activeGenreMeta.linguisticFocus}
                </p>
              </div>
            </div>
            <button
              type="button"
              onClick={() => {
                setSelectedGenre('ALL');
                setSelectedCefr('ALL');
                setOnlySequels(false);
              }}
              className="self-start sm:self-center px-3 py-1.5 rounded-lg text-[11px] font-mono font-semibold text-[#1C4F3C] dark:text-[#E5A93C] hover:bg-black/5 dark:hover:bg-white/5 transition-colors cursor-pointer shrink-0"
            >
              Ver toda a biblioteca
            </button>
          </div>
        )}
      </section>

      {/* Galeria de Histórias Canônicas (Clique para abrir em Tela Cheia) */}
      {filteredStories.length === 0 ? (
        <div className="rounded-2xl border border-[#DFD9CC] dark:border-[#243B32] bg-[#F7F5EF]/60 dark:bg-[#0E1A15]/70 p-10 text-center space-y-3">
          <Compass className="h-8 w-8 mx-auto text-[#379472]" />
          <h3 className="text-base font-bold font-serif text-[#14251E] dark:text-[#F4F5F0]">
            Nenhuma história encontrada nesta combinação de gênero e nível CEFR
          </h3>
          <p className="text-xs text-[#566760] dark:text-[#9BA8A2] max-w-md mx-auto">
            Experimente explorar todos os níveis CEFR deste gênero ou voltar à biblioteca completa com as {stories.length} histórias interativas.
          </p>
          <div className="flex items-center justify-center gap-2 pt-1">
            {selectedCefr !== 'ALL' && (
              <button
                type="button"
                onClick={() => setSelectedCefr('ALL')}
                className="px-4 py-2 rounded-xl bg-[#1C4F3C] hover:bg-[#245A46] text-white text-xs font-semibold transition-colors cursor-pointer"
              >
                Mostrar todos os níveis
              </button>
            )}
            <button
              type="button"
              onClick={() => {
                setSelectedGenre('ALL');
                setSelectedCefr('ALL');
                setOnlySequels(false);
              }}
              className="px-4 py-2 rounded-xl border border-[#DFD9CC] dark:border-[#243B32] text-[#14251E] dark:text-[#F4F5F0] text-xs font-semibold hover:bg-black/5 dark:hover:bg-white/5 transition-colors cursor-pointer"
            >
              Limpar filtros
            </button>
          </div>
        </div>
      ) : (
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        {filteredStories.map((s, idx) => {
          const coverUrl = getStoryCoverUrl(s);
          const unlockedCount = unlockedEndings[s.id]?.length || 0;
          const totalEndings = STORY_TOTAL_ENDINGS[s.id] || 4;
          const genreKey = normalizeStoryGenre(s.genre, s.id);
          const genreInfo = GENRE_META_MAP[genreKey];
          const sequelInfo = SEQUEL_SERIES_META[s.id];
          const globalIndex = stories.findIndex(item => item.id === s.id);
          const epNumber = String((globalIndex >= 0 ? globalIndex : idx) + 1).padStart(2, '0');
          return (
            <CinemaReveal key={s.id} delay={Math.min(idx * 0.04, 0.32)}>
              <TiltSpotlightCard
                glowColor={sequelInfo || idx % 2 === 0 ? 'brass' : 'emerald'}
                onClick={() => selectStory(s)}
                className="text-left group cursor-pointer flex flex-col justify-between h-full"
              >
                <div>
                  {/* Cover Art Cinematográfica 16:9 em Alta Nitidez */}
                  <div className="relative aspect-[16/9] w-full overflow-hidden bg-[#08110D]">
                    <img
                      src={coverUrl}
                      alt={s.title}
                      className="h-full w-full object-cover group-hover:scale-105 transition-transform duration-700 ease-out"
                      loading="lazy"
                    />
                    <div className="absolute inset-x-0 bottom-0 h-20 bg-gradient-to-t from-black/90 via-black/40 to-transparent" />
                    <div className="absolute top-3 left-3 flex items-center gap-1.5 flex-wrap">
                      <span className="px-2 py-0.5 rounded-md bg-black/65 backdrop-blur-md border border-white/15 text-[10px] font-mono font-bold text-[#E5A93C]">
                        EP {epNumber}
                      </span>
                      {sequelInfo && (
                        <span className="px-2 py-0.5 rounded-md bg-[#E5A93C]/95 text-[#070E0B] text-[10px] font-mono font-bold shadow-xs">
                          {sequelInfo.seriesName}
                        </span>
                      )}
                      {activeSessions[s.id] && (
                        <span className="px-2 py-0.5 rounded-md bg-[#379472] text-white text-[10px] font-mono font-bold shadow-xs">
                          Em andamento
                        </span>
                      )}
                    </div>
                    <div className="absolute bottom-2.5 left-3 right-3 flex items-center justify-between text-[11px] font-mono text-white">
                      <span className="inline-flex items-center gap-1 font-semibold uppercase tracking-wider px-2 py-0.5 rounded bg-black/60 backdrop-blur-xs text-[10px] border border-white/15">
                        <genreInfo.icon className="h-3 w-3 text-[#E5A93C]" />
                        {genreInfo.shortLabel}
                      </span>
                      <span className="font-bold bg-[#1C4F3C] px-2 py-0.5 rounded text-[10px] text-white shadow-xs">
                        CEFR {s.targetCefr}
                      </span>
                    </div>
                  </div>

                  <div className="p-5 space-y-1.5">
                    <h3 className="text-lg font-bold text-[#14251E] dark:text-[#F4F5F0] font-serif line-clamp-1 group-hover:text-[#1C4F3C] dark:group-hover:text-[#E5A93C] transition-colors">
                      {s.title}
                    </h3>
                    {sequelInfo && (
                      <p className="text-[11px] font-mono text-[#B07A18] dark:text-[#E5A93C] line-clamp-1">
                        Elenco recorrente: {sequelInfo.recurringCast}
                      </p>
                    )}
                    <p className="text-xs text-[#4D5F57] dark:text-[#9FB0A8] line-clamp-2 leading-relaxed">
                      {s.synopsis}
                    </p>
                  </div>
                </div>

                <div className="px-5 pb-4 pt-3 flex items-center justify-between text-[11px] font-mono text-[#4D5F57] dark:text-[#9FB0A8] border-t border-[#DFD9CC]/70 dark:border-white/[0.07]">
                  <div className="flex items-center gap-2.5">
                    <span className="inline-flex items-center gap-1">
                      <GitBranch className="h-3 w-3 text-[#379472]" />
                      {unlockedCount}/{totalEndings} finais
                    </span>
                    <span className="inline-flex items-center gap-1 opacity-80">
                      <Clock className="h-3 w-3" />
                      5 atos • {s.estimatedMinutes}m
                    </span>
                  </div>
                  <span className="inline-flex items-center gap-1 font-sans font-bold text-[#1C4F3C] dark:text-[#E5A93C] group-hover:translate-x-0.5 transition-transform">
                    <Play className="h-3 w-3 fill-current" />
                    Jogar
                  </span>
                </div>
              </TiltSpotlightCard>
            </CinemaReveal>
          );
        })}
      </div>
      )}

      {/* ====================================================================
          TEATRO CINEMATOGRÁFICO EM TELA CHEIA (Portal direto no document.body)
      ==================================================================== */}
      {selectedStory && currentNode && createPortal(
        <div
          className="fixed inset-0 z-[100] h-[100dvh] w-screen bg-[#080F0C] text-[#F3F4F1] flex flex-col overflow-hidden animate-fadeIn"
          role="dialog"
          aria-modal="true"
          aria-label={`Aventura em tela cheia: ${selectedStory.title}`}
        >
          {/* Palco Visual Full-Bleed (equilibrado para nunca cortar os cards de decisão) */}
          <div className={`relative w-full overflow-hidden bg-[#080F0C] transition-all duration-300 ${isArtFocusMode ? 'flex-1 min-h-0' : 'flex-1 min-h-[30vh]'}`}>
            <img
              key={`${selectedStory.id}-${currentNode.nodeId}-${getSceneImageUrl(currentNode, selectedStory)}`}
              src={getSceneImageUrl(currentNode, selectedStory)}
              alt={`${currentNode.sceneTitle} — ${currentNode.locationName}`}
              className="h-full w-full object-cover object-center animate-fadeIn"
            />

            {/* Gradientes suaves apenas nas extremidades para manter a arte central 100% viva */}
            <div className="pointer-events-none absolute inset-x-0 top-0 h-24 bg-gradient-to-b from-black/80 via-black/35 to-transparent" />
            <div className="pointer-events-none absolute inset-x-0 bottom-0 h-40 bg-gradient-to-t from-[#0D1713] via-black/45 to-transparent" />

            {/* Barra Superior Flutuante de Controle */}
            <div className="absolute top-0 inset-x-0 px-4 sm:px-6 py-3.5 flex items-center justify-between gap-3 z-10">
              <div className="flex items-center gap-2.5 min-w-0">
                <button
                  type="button"
                  onClick={exitTheater}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-black/55 hover:bg-black/80 text-white border border-white/20 text-xs font-semibold backdrop-blur-md transition-colors cursor-pointer shrink-0"
                  title="Voltar à galeria de histórias (ESC)"
                >
                  <ArrowLeft className="h-3.5 w-3.5" />
                  <span>Histórias</span>
                </button>

                <div className="hidden sm:flex items-center gap-2.5 min-w-0 px-3 py-1.5 rounded-xl bg-black/50 backdrop-blur-md border border-white/15">
                  <span className="font-serif font-bold text-xs text-white truncate">
                    {selectedStory.title}
                  </span>
                  <span className="px-1.5 py-0.5 rounded bg-[#245A46] text-[10px] font-mono font-bold text-white shrink-0">
                    {selectedStory.targetCefr}
                  </span>
                  <div className="hidden md:flex items-center gap-1.5 shrink-0 pl-1 border-l border-white/15">
                    <span className="text-[10px] font-mono font-semibold text-[#E5A93C]">
                      {currentNode.isTerminal
                        ? 'Desfecho'
                        : `Ato ${['I', 'II', 'III', 'IV', 'V'][Math.min(Math.max(nodeHistory.length - 1, 0), 4)]} • Cena ${nodeHistory.length}`}
                    </span>
                    <div className="flex items-center gap-0.5" aria-hidden="true">
                      {[1, 2, 3, 4, 5].map(step => (
                        <span
                          key={step}
                          className={`h-1.5 w-3 rounded-full transition-all ${
                            currentNode.isTerminal || nodeHistory.length >= step
                              ? 'bg-[#E5A93C]'
                              : 'bg-white/20'
                          }`}
                        />
                      ))}
                    </div>
                  </div>
                </div>
              </div>

              <div className="flex items-center gap-1.5 sm:gap-2 shrink-0">
                <span className="hidden md:inline-flex items-center gap-1 px-2.5 py-1.5 rounded-xl bg-black/50 backdrop-blur-md border border-white/15 text-[11px] font-mono text-amber-200 font-semibold">
                  <GitBranch className="h-3.5 w-3.5 text-amber-400" />
                  {unlockedEndings[selectedStory.id]?.length || 0}/{STORY_TOTAL_ENDINGS[selectedStory.id] || 4} finais
                </span>

                {nodeStack.length > 0 && (
                  <button
                    type="button"
                    onClick={handleStepBack}
                    className="inline-flex items-center gap-1 px-2.5 py-1.5 rounded-xl bg-black/55 hover:bg-black/80 text-white border border-white/20 text-xs font-medium backdrop-blur-md transition-colors cursor-pointer"
                    title="Voltar 1 decisão para testar outro caminho"
                  >
                    <Undo2 className="h-3.5 w-3.5" />
                    <span className="hidden lg:inline">Voltar 1 decisão</span>
                  </button>
                )}

                {dialogueLog.length > 1 && (
                  <button
                    type="button"
                    onClick={() => setShowTranscript(true)}
                    className="inline-flex items-center gap-1.5 px-2.5 py-1.5 rounded-xl bg-black/55 hover:bg-black/80 text-white border border-white/20 text-xs font-medium backdrop-blur-md transition-colors cursor-pointer"
                    title="Ver roteiro percorrido"
                  >
                    <History className="h-3.5 w-3.5" />
                    <span className="hidden sm:inline">Roteiro</span>
                  </button>
                )}

                <button
                  type="button"
                  onClick={() => setIsNotebookOpen(true)}
                  className="inline-flex items-center gap-1.5 px-2.5 py-1.5 rounded-xl bg-[#162420]/90 hover:bg-[#245A46] text-white border border-[#388A6B]/50 text-xs font-semibold backdrop-blur-md transition-colors cursor-pointer"
                  title="Abrir Case Notebook (pistas e vocabulário FSRS)"
                >
                  <BookOpen className="h-3.5 w-3.5 text-emerald-300" />
                  <span className="hidden sm:inline">Notebook</span>
                  <span className="px-1.5 py-0.2 rounded-full bg-[#245A46] text-[10px] font-mono font-bold">
                    {collectedClues.length + discoveredVocabulary.length}
                  </span>
                </button>

                <button
                  type="button"
                  onClick={() => setIsArtFocusMode(!isArtFocusMode)}
                  className="p-2 rounded-xl bg-black/55 hover:bg-black/80 text-white border border-white/20 backdrop-blur-md transition-colors cursor-pointer"
                  title={isArtFocusMode ? 'Mostrar diálogo e escolhas' : 'Ocultar painel para apreciar a ilustração'}
                >
                  {isArtFocusMode ? <Eye className="h-4 w-4" /> : <EyeOff className="h-4 w-4" />}
                </button>
              </div>
            </div>

            {/* Metadados da Cena + Botão Ouvir Cena ancorados na base da imagem */}
            <div className="absolute bottom-0 inset-x-0 px-4 sm:px-6 pb-4 pt-6 z-10">
              <div className="mx-auto max-w-6xl flex flex-col sm:flex-row sm:items-end justify-between gap-3">
                <div className="space-y-1 max-w-3xl">
                  <div className="flex flex-wrap items-center gap-2 text-xs font-mono">
                    <span className="inline-flex items-center gap-1 text-emerald-300 font-semibold drop-shadow-xs">
                      <MapPin className="h-3.5 w-3.5 text-emerald-400" />
                      {currentNode.locationName}
                    </span>
                    <span className="text-white/40">•</span>
                    <span className="text-amber-300 font-semibold drop-shadow-xs">
                      {currentNode.characterName}
                    </span>
                  </div>
                  <h2 className="text-xl sm:text-2xl font-bold font-serif text-white tracking-wide drop-shadow-sm">
                    {currentNode.sceneTitle}
                  </h2>
                  <p className="text-xs sm:text-sm text-[#D6DFDB] leading-relaxed line-clamp-2 drop-shadow-xs">
                    {getSceneAtmosphere(selectedStory, currentNode)}
                  </p>
                </div>

                <div className="flex items-center gap-2 shrink-0">
                  <AudioSpeedControl variant="compact" darkSurface />
                  <button
                    type="button"
                    onClick={() => playSceneAudio(currentNode.narrativeText)}
                    className={`inline-flex items-center gap-2 px-4 py-2 rounded-xl text-xs font-semibold transition-all cursor-pointer shadow-md border ${
                      isSpeaking
                        ? 'bg-emerald-600 border-emerald-400 text-white'
                        : 'bg-[#245A46] hover:bg-[#2D7359] border-[#388A6B]/60 text-white'
                    }`}
                  >
                    {isSpeaking ? <VolumeX className="h-4 w-4" /> : <Volume2 className="h-4 w-4" />}
                    <span>{isSpeaking ? 'Pausar Fala' : 'Ouvir Cena'}</span>
                  </button>
                </div>
              </div>
            </div>
          </div>

          {/* ================================================================
              DECK INFERIOR INTEGRADO: FALA DO PERSONAGEM + ESCOLHAS COM TOM
          ================================================================ */}
          {!isArtFocusMode && (
            <div className="shrink-0 max-h-[62dvh] overflow-y-auto bg-[#0D1713] border-t border-[#243B32] shadow-2xl">
              {/* Toast discreto de confirmação FSRS */}
              {savedSuccessMessage && (
                <div className="px-4 sm:px-6 py-2 bg-[#245A46] text-white text-xs font-medium flex items-center justify-between animate-fadeIn">
                  <span className="mx-auto max-w-6xl w-full flex items-center justify-between">
                    <span>{savedSuccessMessage}</span>
                    <button
                      type="button"
                      onClick={() => setSavedSuccessMessage(null)}
                      className="p-0.5 hover:opacity-80 cursor-pointer"
                    >
                      <X className="h-3.5 w-3.5" />
                    </button>
                  </span>
                </div>
              )}

              <div className="mx-auto max-w-6xl px-4 sm:px-6 py-4 space-y-3.5">
                {/* Faixa Compacta de Consequência Recente (após uma escolha) */}
                {lastDecisionOutcome && (
                  <div className="px-4 py-2.5 rounded-xl bg-[#142620] border border-[#27463B] flex flex-wrap items-center justify-between gap-2 animate-fadeIn">
                    <div className="flex flex-wrap items-center gap-2 text-xs flex-1 min-w-[220px]">
                      <span className="font-mono font-bold text-emerald-300 flex items-center gap-1 shrink-0">
                        <Sparkles className="h-3.5 w-3.5" />
                        {lastDecisionOutcome.feedbackTitle}:
                      </span>
                      <span className="text-[#DDE6E2]">{lastDecisionOutcome.feedback}</span>
                      <span className={`px-2 py-0.5 rounded-full text-[10px] font-mono font-semibold border ${getRegisterMeta(lastDecisionOutcome.chosenRegister).badgeClass}`}>
                        Tom: {getRegisterMeta(lastDecisionOutcome.chosenRegister).label}
                      </span>
                      {lastDecisionOutcome.lieRecorded && (
                        <span className="px-2 py-0.5 rounded-full text-[10px] font-mono font-semibold bg-[#1D352B] text-emerald-300 border border-emerald-500/30">
                          LIE {lastDecisionOutcome.pragmaticScore}%
                        </span>
                      )}
                    </div>

                    {lastDecisionOutcome.targetChunk && (
                      <button
                        type="button"
                        onClick={() => handleSaveToFsrs(lastDecisionOutcome.targetChunk!)}
                        disabled={discoveredVocabulary.some(
                          v => v.word.toLowerCase() === lastDecisionOutcome.targetChunk?.toLowerCase() && v.saved
                        )}
                        className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg text-[11px] font-mono font-semibold border border-[#388A6B]/50 bg-[#0D1713] text-emerald-300 hover:bg-[#245A46] hover:text-white transition-colors disabled:opacity-60 cursor-pointer shrink-0"
                      >
                        {discoveredVocabulary.some(
                          v => v.word.toLowerCase() === lastDecisionOutcome.targetChunk?.toLowerCase() && v.saved
                        ) ? (
                          <>
                            <Check className="h-3 w-3" />
                            <span>Salvo no FSRS</span>
                          </>
                        ) : (
                          <>
                            <BookmarkPlus className="h-3 w-3" />
                            <span>Salvar &ldquo;{lastDecisionOutcome.targetChunk}&rdquo;</span>
                          </>
                        )}
                      </button>
                    )}
                  </div>
                )}

                {/* Fala Atual do Personagem */}
                <div className="flex items-start gap-3.5 p-3.5 sm:p-4 rounded-xl bg-[#13211C] border border-[#223830]">
                  <div className="relative h-12 w-12 sm:h-14 sm:w-14 rounded-xl overflow-hidden border-2 border-[#2D7359] shadow-sm shrink-0 bg-[#16221E] ring-1 ring-amber-500/25">
                    {currentNode.characterAvatarUrl ? (
                      <img
                        src={currentNode.characterAvatarUrl}
                        alt={currentNode.characterName}
                        className="h-full w-full object-cover"
                      />
                    ) : (
                      <div className="h-full w-full bg-gradient-to-br from-[#1B3029] via-[#245A46] to-[#143327] text-amber-200 flex flex-col items-center justify-center">
                        <span className="font-serif font-bold text-base tracking-wider">
                          {getCharacterInitials(currentNode.characterName)}
                        </span>
                      </div>
                    )}
                  </div>

                  <div className="space-y-1 flex-1 min-w-0">
                    <span className="text-[11px] font-mono font-bold uppercase tracking-wider text-amber-300 flex items-center gap-1.5">
                      <MessageSquareQuote className="h-3.5 w-3.5 text-emerald-400" />
                      {currentNode.characterName}
                    </span>
                    <p className="text-[15px] sm:text-base font-serif text-[#F3F4F1] leading-relaxed">
                      &ldquo;{currentNode.narrativeText}&rdquo;
                    </p>
                  </div>
                </div>

                {/* Escolhas Ramificadas lado a lado OU Painel de Desfecho */}
                {!currentNode.isTerminal ? (
                  <div className="space-y-2">
                    <div className="flex items-center justify-between text-[11px] font-mono text-[#9BA8A2]">
                      <span className="uppercase tracking-wider font-bold text-emerald-300/90 flex items-center gap-1.5">
                        <GitBranch className="h-3.5 w-3.5" />
                        Escolha como responder (cada tom muda o rumo da história)
                      </span>
                    </div>

                    <div
                      className={`grid grid-cols-1 gap-3 ${
                        currentNode.choices.length === 2 ? 'md:grid-cols-2' : 'md:grid-cols-3'
                      }`}
                    >
                      {currentNode.choices.map((choice, idx) => {
                        const tone = getRegisterMeta(choice.targetRegister);
                        const isSubmittingThis = submittingChoiceId === choice.choiceId;
                        return (
                          <div
                            key={choice.choiceId}
                            role="button"
                            tabIndex={submittingChoiceId ? -1 : 0}
                            onClick={() => !submittingChoiceId && handleSelectChoice(choice)}
                            onKeyDown={e => {
                              if ((e.key === 'Enter' || e.key === ' ') && !submittingChoiceId) {
                                e.preventDefault();
                                handleSelectChoice(choice);
                              }
                            }}
                            className={`group rounded-xl border border-[#243B32] bg-[#14231E] hover:bg-[#1A2E27] p-3.5 transition-all cursor-pointer flex flex-col justify-between gap-2.5 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-emerald-400 ${tone.hoverBorder} ${
                              submittingChoiceId && !isSubmittingThis ? 'opacity-45 pointer-events-none' : ''
                            }`}
                          >
                            <div className="space-y-2">
                              <div className="flex items-center justify-between gap-2">
                                <div className="flex items-center gap-1.5 flex-wrap">
                                  <span className="inline-flex h-5 w-5 items-center justify-center rounded-md bg-[#1F342C] text-[11px] font-mono font-bold text-emerald-200">
                                    {idx + 1}
                                  </span>
                                  <span
                                    className={`inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-mono font-bold uppercase tracking-wide border ${tone.badgeClass}`}
                                  >
                                    Tom: {tone.label}
                                  </span>
                                </div>

                                <button
                                  type="button"
                                  onClick={e => {
                                    e.stopPropagation();
                                    speak(choice.spokenPrompt);
                                  }}
                                  className="p-1.5 rounded-lg border border-[#274036] bg-[#0E1814] text-[#9BA8A2] hover:text-emerald-300 hover:border-emerald-500/60 transition-colors cursor-pointer shrink-0"
                                  title="Ouvir pronúncia desta opção"
                                >
                                  <Volume2 className="h-3.5 w-3.5" />
                                </button>
                              </div>

                              <p className="text-xs font-semibold text-white leading-snug">
                                {choice.label}
                              </p>

                              <p className="text-[13px] sm:text-sm font-serif text-[#D4DFDA] leading-relaxed">
                                &ldquo;{choice.spokenPrompt}&rdquo;
                              </p>
                            </div>

                            <div className="pt-2 border-t border-[#223830] flex items-center justify-between gap-2">
                              {choice.targetChunk ? (
                                <span className="text-[10px] font-mono text-emerald-300/90 truncate">
                                  Chunk: <strong className="text-emerald-200">{choice.targetChunk}</strong>
                                </span>
                              ) : (
                                <span className="text-[10px] font-mono text-[#7D8D86]">Selecionar</span>
                              )}

                              <span className="inline-flex items-center gap-0.5 text-[11px] font-semibold text-emerald-300 group-hover:translate-x-0.5 transition-transform shrink-0">
                                {isSubmittingThis ? (
                                  <RefreshCw className="h-3.5 w-3.5 animate-spin" />
                                ) : (
                                  <>
                                    <span>Escolher</span>
                                    <ChevronRight className="h-3.5 w-3.5" />
                                  </>
                                )}
                              </span>
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                ) : (
                  /* Painel de Desfecho Ramificado em Tela Cheia */
                  (() => {
                    const resMeta = getResolutionMeta(currentNode.resolutionType);
                    const storyEndingsCount = unlockedEndings[selectedStory.id]?.length || 1;
                    const totalPossible = STORY_TOTAL_ENDINGS[selectedStory.id] || 3;

                    return (
                      <div className="p-4 sm:p-5 rounded-xl bg-[#13221D] border border-[#274439] flex flex-col lg:flex-row items-start lg:items-center justify-between gap-4 animate-fadeIn">
                        <div className="flex items-start gap-3.5 flex-1">
                          <div className={`flex h-12 w-12 items-center justify-center rounded-xl shrink-0 shadow-sm ${resMeta.iconBg}`}>
                            {currentNode.resolutionType === 'VICTORY_DEAL' ? (
                              <Trophy className="h-6 w-6" />
                            ) : (
                              <Award className="h-6 w-6" />
                            )}
                          </div>

                          <div className="space-y-1.5">
                            <div className="flex items-center gap-2 flex-wrap">
                              <span className={`px-2.5 py-0.5 rounded-full text-[10px] font-mono font-bold ${resMeta.badgeClass}`}>
                                {resMeta.badge}
                              </span>
                              <span className="px-2.5 py-0.5 rounded-full text-[10px] font-mono font-bold bg-[#0D1713] border border-[#274439] text-amber-200">
                                {storyEndingsCount} de {totalPossible} finais desbloqueados
                              </span>
                            </div>
                            <h3 className="text-base sm:text-lg font-bold font-serif text-white">
                              {resMeta.title} — {currentNode.sceneTitle}
                            </h3>
                            {discoveredVocabulary.length > 0 && (
                              <div className="flex flex-wrap items-center gap-1.5 pt-1">
                                <span className="text-[10px] font-mono text-[#9BA8A2] mr-1">FSRS:</span>
                                {discoveredVocabulary.map(v => (
                                  <button
                                    key={v.word}
                                    type="button"
                                    onClick={() => !v.saved && handleSaveToFsrs(v.word)}
                                    disabled={v.saved}
                                    className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-md text-[11px] font-mono border transition-colors cursor-pointer ${
                                      v.saved
                                        ? 'bg-[#1D352B] border-emerald-500/40 text-emerald-300'
                                        : 'bg-[#0D1713] border-[#274439] text-[#D8E2DD] hover:border-emerald-400'
                                    }`}
                                  >
                                    {v.saved ? <Check className="h-3 w-3" /> : <BookmarkPlus className="h-3 w-3" />}
                                    <span>{v.word}</span>
                                  </button>
                                ))}
                              </div>
                            )}
                          </div>
                        </div>

                        <div className="flex flex-wrap items-center gap-2 shrink-0">
                          {nodeStack.length > 0 && (
                            <button
                              type="button"
                              onClick={handleStepBack}
                              className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border border-[#2D4D40] bg-[#0D1713] hover:bg-[#192C25] text-white text-xs font-semibold transition-colors cursor-pointer"
                            >
                              <Undo2 className="h-3.5 w-3.5" />
                              <span>Voltar 1 Decisão</span>
                            </button>
                          )}
                          <button
                            type="button"
                            onClick={restartAdventure}
                            className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl bg-[#245A46] hover:bg-[#2D7359] text-white text-xs font-bold transition-colors cursor-pointer"
                          >
                            <RotateCcw className="h-3.5 w-3.5" />
                            <span>Rejogar</span>
                          </button>
                          <button
                            type="button"
                            onClick={exitTheater}
                            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border border-white/15 bg-white/5 hover:bg-white/15 text-white text-xs font-semibold transition-colors cursor-pointer"
                          >
                            <span>Outras Histórias</span>
                          </button>
                        </div>
                      </div>
                    );
                  })()
                )}
              </div>
            </div>
          )}
        </div>,
        document.body
      )}

      {/* Modal de Roteiro Percorrido (Portal sobreposto ao teatro) */}
      {showTranscript && createPortal(
        <div
          className="fixed inset-0 z-[110] bg-black/75 backdrop-blur-xs flex items-center justify-center p-4 animate-fadeIn"
          onClick={() => setShowTranscript(false)}
        >
          <div
            className="w-full max-w-2xl max-h-[80vh] rounded-2xl border border-[#273E36] bg-[#101C18] text-[#F3F4F1] shadow-2xl flex flex-col overflow-hidden"
            onClick={e => e.stopPropagation()}
          >
            <div className="px-5 py-4 border-b border-[#243B32] flex items-center justify-between bg-[#0B1411]">
              <div className="flex items-center gap-2">
                <History className="h-4 w-4 text-emerald-400" />
                <h3 className="font-serif font-bold text-sm">
                  Roteiro da Jornada ({dialogueLog.length} falas)
                </h3>
              </div>
              <button
                type="button"
                onClick={() => setShowTranscript(false)}
                className="p-1.5 rounded-lg text-[#9BA8A2] hover:text-white cursor-pointer"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <div className="p-5 overflow-y-auto space-y-3">
              {dialogueLog.map(turn => (
                <div
                  key={turn.id}
                  className={`p-3.5 rounded-xl border text-xs leading-relaxed ${
                    turn.speaker === 'STUDENT'
                      ? 'bg-[#1A3128] border-[#2D5948] text-white'
                      : 'bg-[#14221D] border-[#223830] text-[#E6ECE9]'
                  }`}
                >
                  <div className="flex items-center justify-between text-[10px] font-mono text-[#9BA8A2] mb-1">
                    <span className="font-bold text-emerald-300">
                      {turn.speakerName}
                      {turn.communicativeIntent ? ` • Tom ${turn.communicativeIntent}` : ''}
                    </span>
                    <span>{turn.timestamp}</span>
                  </div>
                  <p className="font-serif text-sm">&ldquo;{turn.text}&rdquo;</p>
                </div>
              ))}
            </div>
          </div>
        </div>,
        document.body
      )}

      {/* Gaveta Retrátil do Case Notebook (Portal sobreposto ao teatro) */}
      {isNotebookOpen && createPortal(
        <div className="fixed inset-0 z-[110] overflow-hidden bg-black/55 backdrop-blur-xs flex justify-end animate-fadeIn">
          <div className="w-full max-w-md bg-white dark:bg-[#162420] h-full shadow-2xl border-l border-[#E6E4DD] dark:border-[#273E36] flex flex-col">
            {/* Header do Notebook */}
            <div className="p-4 border-b border-[#E6E4DD] dark:border-[#273E36] flex items-center justify-between bg-[#F7F6F2] dark:bg-[#101915]">
              <div className="flex items-center gap-2">
                <BookOpen className="h-5 w-5 text-[#245A46] dark:text-[#388A6B]" />
                <h3 className="font-bold text-sm text-[#1B3029] dark:text-[#F3F4F1] font-serif">
                  Case Notebook • Dossiê de Investigação
                </h3>
              </div>
              <button
                onClick={() => setIsNotebookOpen(false)}
                className="p-1.5 rounded-lg text-[#566760] hover:text-[#1B3029] dark:text-[#9BA8A2] dark:hover:text-white cursor-pointer"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            {/* Abas do Notebook */}
            <div className="flex border-b border-[#E6E4DD] dark:border-[#273E36] bg-[#ECEAE4]/50 dark:bg-[#1F312B]/50 px-2 pt-2 gap-1 overflow-x-auto text-xs font-mono">
              <button
                onClick={() => setNotebookTab('clues')}
                className={`px-2.5 py-2 rounded-t-lg font-bold flex items-center gap-1 cursor-pointer whitespace-nowrap ${
                  notebookTab === 'clues'
                    ? 'bg-white dark:bg-[#162420] text-[#245A46] dark:text-[#388A6B] border-t border-x border-[#E6E4DD] dark:border-[#273E36]'
                    : 'text-[#566760] dark:text-[#9BA8A2]'
                }`}
              >
                <Search className="h-3 w-3" />
                <span>Pistas ({collectedClues.length})</span>
              </button>

              <button
                onClick={() => setNotebookTab('characters')}
                className={`px-2.5 py-2 rounded-t-lg font-bold flex items-center gap-1 cursor-pointer whitespace-nowrap ${
                  notebookTab === 'characters'
                    ? 'bg-white dark:bg-[#162420] text-[#245A46] dark:text-[#388A6B] border-t border-x border-[#E6E4DD] dark:border-[#273E36]'
                    : 'text-[#566760] dark:text-[#9BA8A2]'
                }`}
              >
                <Users className="h-3 w-3" />
                <span>Dossiê</span>
              </button>

              <button
                onClick={() => setNotebookTab('objectives')}
                className={`px-2.5 py-2 rounded-t-lg font-bold flex items-center gap-1 cursor-pointer whitespace-nowrap ${
                  notebookTab === 'objectives'
                    ? 'bg-white dark:bg-[#162420] text-[#245A46] dark:text-[#388A6B] border-t border-x border-[#E6E4DD] dark:border-[#273E36]'
                    : 'text-[#566760] dark:text-[#9BA8A2]'
                }`}
              >
                <CheckSquare className="h-3 w-3" />
                <span>Metas</span>
              </button>

              <button
                onClick={() => setNotebookTab('vocabulary')}
                className={`px-2.5 py-2 rounded-t-lg font-bold flex items-center gap-1 cursor-pointer whitespace-nowrap ${
                  notebookTab === 'vocabulary'
                    ? 'bg-white dark:bg-[#162420] text-[#245A46] dark:text-[#388A6B] border-t border-x border-[#E6E4DD] dark:border-[#273E36]'
                    : 'text-[#566760] dark:text-[#9BA8A2]'
                }`}
              >
                <Sparkles className="h-3 w-3" />
                <span>Vocab ({discoveredVocabulary.length})</span>
              </button>

              <button
                onClick={() => setNotebookTab('journal')}
                className={`px-2.5 py-2 rounded-t-lg font-bold flex items-center gap-1 cursor-pointer whitespace-nowrap ${
                  notebookTab === 'journal'
                    ? 'bg-white dark:bg-[#162420] text-[#245A46] dark:text-[#388A6B] border-t border-x border-[#E6E4DD] dark:border-[#273E36]'
                    : 'text-[#566760] dark:text-[#9BA8A2]'
                }`}
              >
                <History className="h-3 w-3" />
                <span>Diário</span>
              </button>
            </div>

            {/* Mensagem de Feedback de Salvamento no FSRS */}
            {savedSuccessMessage && (
              <div className="p-3 mx-4 mt-3 rounded-xl bg-emerald-50 dark:bg-emerald-950/40 border border-emerald-200 dark:border-emerald-800 text-xs text-emerald-800 dark:text-emerald-300 font-medium flex items-center gap-2 animate-fadeIn">
                <Check className="h-4 w-4 shrink-0" />
                <span>{savedSuccessMessage}</span>
              </div>
            )}

            {/* Conteúdo da Aba */}
            <div className="flex-1 p-4 overflow-y-auto space-y-3">
              {notebookTab === 'clues' && (
                <div className="space-y-3">
                  {collectedClues.length === 0 ? (
                    <div className="text-center py-10 space-y-2 text-[#566760] dark:text-[#9BA8A2]">
                      <Search className="h-8 w-8 mx-auto opacity-40" />
                      <p className="text-xs">Nenhuma pista coletada ainda. Formule perguntas investigativas para descobrir evidências.</p>
                    </div>
                  ) : (
                    collectedClues.map(c => (
                      <div
                        key={c.id}
                        className="p-3.5 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex gap-3.5 items-start"
                      >
                        <div className="h-16 w-16 rounded-xl overflow-hidden border border-[#E6E4DD] dark:border-[#273E36] shrink-0 bg-slate-900 shadow-xs">
                          <img
                            src={c.imageUrl || (c.id.includes('ticket') || c.id.includes('stub') ? 'https://images.unsplash.com/photo-1500835556837-99ac94a94552?auto=format&fit=crop&w=300&q=80' : c.id.includes('flare') || c.id.includes('boat') || c.id.includes('compass') ? 'https://images.unsplash.com/photo-1508672019048-805b876b67e2?auto=format&fit=crop&w=300&q=80' : 'https://images.unsplash.com/photo-1586075010923-2dd4570fb338?auto=format&fit=crop&w=300&q=80')}
                            alt={c.title}
                            className="h-full w-full object-cover"
                            loading="lazy"
                          />
                        </div>
                        <div className="flex-1 space-y-1">
                          <div className="flex items-center justify-between text-[11px] font-mono text-[#245A46] dark:text-[#388A6B]">
                            <span className="font-bold flex items-center gap-1">
                              <Search className="h-3 w-3" /> {c.title}
                            </span>
                            <span>{c.unlockedAt}</span>
                          </div>
                          <p className="text-xs text-[#566760] dark:text-[#9BA8A2] leading-relaxed">
                            {c.description}
                          </p>
                        </div>
                      </div>
                    ))
                  )}
                </div>
              )}

              {notebookTab === 'vocabulary' && (
                <div className="space-y-3">
                  <p className="text-xs text-[#566760] dark:text-[#9BA8A2] leading-relaxed">
                    Termos autênticos descobertos nesta aventura. Clique em <strong>"Salvar no FSRS"</strong> para incluí-los no seu deck diário de repetição espaçada.
                  </p>

                  {discoveredVocabulary.length === 0 ? (
                    <div className="text-center py-10 space-y-2 text-[#566760] dark:text-[#9BA8A2]">
                      <Sparkles className="h-8 w-8 mx-auto opacity-40" />
                      <p className="text-xs">Nenhum vocabulário novo registrado ainda.</p>
                    </div>
                  ) : (
                    discoveredVocabulary.map((v, idx) => (
                      <div
                        key={idx}
                        className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex items-center justify-between gap-3"
                      >
                        <div>
                          <strong className="text-sm font-serif text-[#1B3029] dark:text-[#F3F4F1]">
                            {v.word}
                          </strong>
                          <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2]">
                            {selectedStory?.title}
                          </p>
                        </div>

                        <button
                          onClick={() => handleSaveToFsrs(v.word)}
                          disabled={v.saved}
                          className={`px-3 py-1.5 rounded-lg text-xs font-mono font-bold flex items-center gap-1.5 transition-all cursor-pointer ${
                            v.saved
                              ? 'bg-emerald-100 dark:bg-emerald-950/60 text-emerald-800 dark:text-emerald-300'
                              : 'bg-[#245A46] text-white hover:bg-[#1B3029]'
                          }`}
                        >
                          {v.saved ? (
                            <>
                              <Check className="h-3 w-3" />
                              <span>Salvo no FSRS</span>
                            </>
                          ) : (
                            <>
                              <BookmarkPlus className="h-3 w-3" />
                              <span>Salvar no FSRS</span>
                            </>
                          )}
                        </button>
                      </div>
                    ))
                  )}
                </div>
              )}

              {notebookTab === 'characters' && (
                <div className="space-y-3">
                  <p className="text-xs text-[#566760] dark:text-[#9BA8A2]">
                    Dossiê de personagens interrogados ou avistados durante a investigação:
                  </p>
                  {selectedStory?.id === 'adv-missing-witness' && (
                    <div className="space-y-2.5">
                      <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex gap-3 items-center">
                        <img
                          src="https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=200&q=80"
                          alt="Sarah Lin"
                          className="h-12 w-12 rounded-xl object-cover border border-[#245A46]/30 shrink-0"
                          loading="lazy"
                        />
                        <div className="flex-1 space-y-0.5">
                          <div className="flex items-center justify-between text-xs font-bold text-[#1B3029] dark:text-[#F3F4F1]">
                            <span>Sarah Lin</span>
                            <span className="text-[10px] font-mono text-[#245A46] dark:text-[#388A6B]">Vizinha • Soho</span>
                          </div>
                          <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2] leading-tight">
                            Viu Julian saindo à meia-noite com capa de chuva e pasta carvão. Revelou o aviso sobre auditoria no Vault 14 e o contato com Finch.
                          </p>
                        </div>
                      </div>

                      <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex gap-3 items-center">
                        <img
                          src="https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=200&q=80"
                          alt="Officer Davies"
                          className="h-12 w-12 rounded-xl object-cover border border-[#245A46]/30 shrink-0"
                          loading="lazy"
                        />
                        <div className="flex-1 space-y-0.5">
                          <div className="flex items-center justify-between text-xs font-bold text-[#1B3029] dark:text-[#F3F4F1]">
                            <span>Officer Davies</span>
                            <span className="text-[10px] font-mono text-[#245A46] dark:text-[#388A6B]">Met Police • Bloomsbury</span>
                          </div>
                          <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2] leading-tight">
                            Isolou o perímetro do apartamento revirado. Encontrou o bilhete de trem rasgado para Viena e a caixa de fósforos do pub.
                          </p>
                        </div>
                      </div>

                      <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex gap-3 items-center">
                        <img
                          src="https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=200&q=80"
                          alt="Arthur Finch"
                          className="h-12 w-12 rounded-xl object-cover border border-[#245A46]/30 shrink-0"
                          loading="lazy"
                        />
                        <div className="flex-1 space-y-0.5">
                          <div className="flex items-center justify-between text-xs font-bold text-[#1B3029] dark:text-[#F3F4F1]">
                            <span>Arthur Finch</span>
                            <span className="text-[10px] font-mono text-[#245A46] dark:text-[#388A6B]">Informante • Canary Wharf</span>
                          </div>
                          <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2] leading-tight">
                            Ex-auditor veterano no The Rusty Anchor Pub. Confirmou que Julian possui o pendrive criptografado com as contas offshore na estação.
                          </p>
                        </div>
                      </div>

                      <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex gap-3 items-center">
                        <img
                          src="https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?auto=format&fit=crop&w=200&q=80"
                          alt="Julian Vance"
                          className="h-12 w-12 rounded-xl object-cover border border-[#245A46]/30 shrink-0"
                          loading="lazy"
                        />
                        <div className="flex-1 space-y-0.5">
                          <div className="flex items-center justify-between text-xs font-bold text-[#1B3029] dark:text-[#F3F4F1]">
                            <span>Julian Vance</span>
                            <span className="text-[10px] font-mono text-[#245A46] dark:text-[#388A6B]">Informante Chave • Whistleblower</span>
                          </div>
                          <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2] leading-tight">
                            Portador do pendrive de titânio contendo as transações financeiras fraudulentas. Exige proteção federal antes do julgamento internacional.
                          </p>
                        </div>
                      </div>
                    </div>
                  )}

                  {selectedStory?.id === 'adv-north-sea-survival' && (
                    <div className="space-y-2.5">
                      <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex gap-3 items-center">
                        <img
                          src="https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=200&q=80"
                          alt="Captain Murdoch"
                          className="h-12 w-12 rounded-xl object-cover border border-[#245A46]/30 shrink-0"
                          loading="lazy"
                        />
                        <div className="flex-1 space-y-0.5">
                          <div className="flex items-center justify-between text-xs font-bold text-[#1B3029] dark:text-[#F3F4F1]">
                            <span>Captain Murdoch</span>
                            <span className="text-[10px] font-mono text-[#245A46] dark:text-[#388A6B]">Sobrevivente • Black Rock</span>
                          </div>
                          <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2] leading-tight">
                            Pescador escocês veterano. Orientou a busca pelo farol de granito e a operação do rádio VHF Canal 16 para envio do sinal Mayday.
                          </p>
                        </div>
                      </div>

                      <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex gap-3 items-center">
                        <img
                          src="https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?auto=format&fit=crop&w=200&q=80"
                          alt="Flight Paramedic Ross"
                          className="h-12 w-12 rounded-xl object-cover border border-[#245A46]/30 shrink-0"
                          loading="lazy"
                        />
                        <div className="flex-1 space-y-0.5">
                          <div className="flex items-center justify-between text-xs font-bold text-[#1B3029] dark:text-[#F3F4F1]">
                            <span>Flight Paramedic Ross</span>
                            <span className="text-[10px] font-mono text-[#245A46] dark:text-[#388A6B]">Guarda Costeira • Aberdeen</span>
                          </div>
                          <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2] leading-tight">
                            Operador de resgate aéreo do helicóptero SAR 193. Efetuou a evacuação médica das falésias.
                          </p>
                        </div>
                      </div>
                    </div>
                  )}

                  {selectedStory?.id === 'adv-alpine-connection' && (
                    <div className="space-y-2.5">
                      <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex gap-3 items-center">
                        <img
                          src="https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=200&q=80"
                          alt="Herr Weber"
                          className="h-12 w-12 rounded-xl object-cover border border-[#245A46]/30 shrink-0"
                          loading="lazy"
                        />
                        <div className="flex-1 space-y-0.5">
                          <div className="flex items-center justify-between text-xs font-bold text-[#1B3029] dark:text-[#F3F4F1]">
                            <span>Herr Weber</span>
                            <span className="text-[10px] font-mono text-[#245A46] dark:text-[#388A6B]">Passageiro • Munique/Viena</span>
                          </div>
                          <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2] leading-tight">
                            Empresário austríaco com bilhete duplicado para o leito 42. Cooperou com a chamada do condutor após abordagem polida.
                          </p>
                        </div>
                      </div>

                      <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex gap-3 items-center">
                        <img
                          src="https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?auto=format&fit=crop&w=200&q=80"
                          alt="Conductor Franz"
                          className="h-12 w-12 rounded-xl object-cover border border-[#245A46]/30 shrink-0"
                          loading="lazy"
                        />
                        <div className="flex-1 space-y-0.5">
                          <div className="flex items-center justify-between text-xs font-bold text-[#1B3029] dark:text-[#F3F4F1]">
                            <span>Conductor Franz</span>
                            <span className="text-[10px] font-mono text-[#245A46] dark:text-[#388A6B]">Chefe de Trem • ÖBB Nightjet</span>
                          </div>
                          <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2] leading-tight">
                            Concedeu upgrade de cortesia para a cabine Deluxe Sleeper na primeira classe após diálogo cortês.
                          </p>
                        </div>
                      </div>

                      <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex gap-3 items-center">
                        <img
                          src="https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?auto=format&fit=crop&w=200&q=80"
                          alt="Officer Schmidt"
                          className="h-12 w-12 rounded-xl object-cover border border-[#245A46]/30 shrink-0"
                          loading="lazy"
                        />
                        <div className="flex-1 space-y-0.5">
                          <div className="flex items-center justify-between text-xs font-bold text-[#1B3029] dark:text-[#F3F4F1]">
                            <span>Officer Schmidt</span>
                            <span className="text-[10px] font-mono text-[#245A46] dark:text-[#388A6B]">Polícia de Fronteira • Salzburg</span>
                          </div>
                          <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2] leading-tight">
                            Oficial de alfândega austríaco. Validou o propósito executivo da viagem e liberou o ingresso sem restrições.
                          </p>
                        </div>
                      </div>
                    </div>
                  )}
                </div>
              )}

              {notebookTab === 'objectives' && (
                <div className="space-y-3">
                  <p className="text-xs text-[#566760] dark:text-[#9BA8A2]">
                    Metas táticas e pedagógicas da aventura:
                  </p>

                  <div className="space-y-2">
                    {selectedStory?.id === 'adv-missing-witness' && (
                      <>
                        <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex items-start gap-2 text-xs">
                          <CheckSquare className="h-4 w-4 text-[#245A46] dark:text-[#388A6B] shrink-0 mt-0.5" />
                          <div>
                            <strong className="text-[#1B3029] dark:text-[#F3F4F1]">Interrogar Sarah Lin com diplomacia</strong>
                            <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2]">Descobrir por que Julian fugiu com a pasta escura.</p>
                          </div>
                        </div>
                        <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex items-start gap-2 text-xs">
                          <CheckSquare className="h-4 w-4 text-[#245A46] dark:text-[#388A6B] shrink-0 mt-0.5" />
                          <div>
                            <strong className="text-[#1B3029] dark:text-[#F3F4F1]">Periciar o apartamento revirado</strong>
                            <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2]">Inspecionar o bilhete de trem Nightjet ou o fósforo do pub em Canary Wharf.</p>
                          </div>
                        </div>
                        <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex items-start gap-2 text-xs">
                          <CheckSquare className="h-4 w-4 text-[#245A46] dark:text-[#388A6B] shrink-0 mt-0.5" />
                          <div>
                            <strong className="text-[#1B3029] dark:text-[#F3F4F1]">Interceptar Julian na Plataforma 3</strong>
                            <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2]">Oferecer custódia e proteção federal da Scotland Yard antes da partida.</p>
                          </div>
                        </div>
                      </>
                    )}

                    {selectedStory?.id === 'adv-north-sea-survival' && (
                      <>
                        <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex items-start gap-2 text-xs">
                          <CheckSquare className="h-4 w-4 text-[#245A46] dark:text-[#388A6B] shrink-0 mt-0.5" />
                          <div>
                            <strong className="text-[#1B3029] dark:text-[#F3F4F1]">Encontrar abrigo contra o vento gélido</strong>
                            <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2]">Alcançar o farol de granito antes da hipotermia severa.</p>
                          </div>
                        </div>
                        <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex items-start gap-2 text-xs">
                          <CheckSquare className="h-4 w-4 text-[#245A46] dark:text-[#388A6B] shrink-0 mt-0.5" />
                          <div>
                            <strong className="text-[#1B3029] dark:text-[#F3F4F1]">Transmitir pedido de socorro Mayday</strong>
                            <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2]">Sintonizar rádio VHF no canal 16 e emitir coordenadas claras.</p>
                          </div>
                        </div>
                      </>
                    )}

                    {selectedStory?.id === 'adv-alpine-connection' && (
                      <>
                        <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex items-start gap-2 text-xs">
                          <CheckSquare className="h-4 w-4 text-[#245A46] dark:text-[#388A6B] shrink-0 mt-0.5" />
                          <div>
                            <strong className="text-[#1B3029] dark:text-[#F3F4F1]">Mediação diplomática de leito reservado</strong>
                            <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2]">Evitar conflito verbal e convocar o condutor da ÖBB com cortesia.</p>
                          </div>
                        </div>
                        <div className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex items-start gap-2 text-xs">
                          <CheckSquare className="h-4 w-4 text-[#245A46] dark:text-[#388A6B] shrink-0 mt-0.5" />
                          <div>
                            <strong className="text-[#1B3029] dark:text-[#F3F4F1]">Apresentação de documentos na fronteira</strong>
                            <p className="text-[11px] text-[#566760] dark:text-[#9BA8A2]">Declarar propósito de viagem à polícia de fronteira austríaca.</p>
                          </div>
                        </div>
                      </>
                    )}
                  </div>
                </div>
              )}

              {notebookTab === 'journal' && (
                <div className="space-y-2.5">
                  {nodeHistory.map((h, idx) => (
                    <div
                      key={idx}
                      className="p-3 rounded-xl border border-[#E6E4DD] dark:border-[#273E36] bg-[#F7F6F2] dark:bg-[#121D19] flex items-center gap-2.5 text-xs"
                    >
                      <span className="flex h-5 w-5 items-center justify-center rounded-full bg-[#245A46] text-white font-mono font-bold text-[10px]">
                        {idx + 1}
                      </span>
                      <span className="font-medium text-[#1B3029] dark:text-[#F3F4F1]">{h}</span>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>,
        document.body
      )}
    </div>
  );
};
