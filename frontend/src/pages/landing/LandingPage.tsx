import React, { useState, useRef } from 'react';
import { Link } from 'react-router-dom';
import { motion, useScroll, useTransform, AnimatePresence } from 'motion/react';
import { useAuthStore } from '../../store/authStore';
import { SpecLogo } from '../../components/brand/SpecLogo';
import {
  CinemaReveal,
  TiltSpotlightCard,
  MagneticButton,
} from '../../components/cinema/MotionPrimitives';
import {
  BookOpen,
  Brain,
  Compass,
  ArrowRight,
  ChevronDown,
  Map,
  Mic,
  Award,
  ChevronRight,
  Play,
  Sparkles,
  Check,
  X,
  Headphones,
  Layers,
} from 'lucide-react';

export const LandingPage: React.FC = () => {
  const { isAuthenticated } = useAuthStore();
  const [openFaqIndex, setOpenFaqIndex] = useState<number | null>(0);

  // Parallax cinematográfico no Hero
  const heroRef = useRef<HTMLElement>(null);
  const { scrollYProgress } = useScroll({
    target: heroRef,
    offset: ['start start', 'end start'],
  });
  const heroBgY = useTransform(scrollYProgress, [0, 1], ['0%', '22%']);
  const heroBgScale = useTransform(scrollYProgress, [0, 1], [1.02, 1.12]);
  const heroContentOpacity = useTransform(scrollYProgress, [0, 0.75], [1, 0.25]);

  const adventures = [
    {
      id: 'missing-witness',
      episode: 'EP 01',
      title: 'The Missing Witness',
      location: 'Soho & Canary Wharf, Londres',
      level: 'B1 Threshold',
      category: 'Investigação Noir',
      coverImageUrl: '/images/adventures/covers/adv-missing-witness.jpg',
      description:
        'Uma testemunha desapareceu horas antes de um julgamento corporativo. Conduza interrogatórios sob chuva em Londres escolhendo o registro diplomático ou analítico certo para cada interlocutor.',
    },
    {
      id: 'stranded-north-sea',
      episode: 'EP 02',
      title: 'Stranded on the North Sea Coast',
      location: 'Black Rock Cove, Escócia',
      level: 'A2 Waystage',
      category: 'Sobrevivência & Resgate',
      coverImageUrl: '/images/adventures/covers/adv-north-sea-survival.jpg',
      description:
        'Após o motor falhar em uma tempestade no Mar do Norte, chegue ao farol de granito, estabilize o frio extremo e transmita um protocolo Mayday impecável pelo rádio VHF.',
    },
    {
      id: 'alpine-midnight',
      episode: 'EP 03',
      title: 'The Alpine Midnight Connection',
      location: 'Nightjet Munique – Viena',
      level: 'B1–B2 Vantage',
      category: 'Diplomacia & Viagem',
      coverImageUrl: '/images/adventures/covers/adv-alpine-connection.jpg',
      description:
        'A bordo de um expresso noturno cruzando os Alpes nevados, negocie uma reserva duplicada com elegância, consiga um upgrade e atravesse a fronteira austríaca com fluência.',
    },
  ];

  const slaPillars = [
    {
      icon: BookOpen,
      code: '01 / KRASHEN',
      title: 'Input Compreensível (i + 1)',
      description:
        'Cada cena, áudio e exercício é calibrado exatamente um degrau acima do seu domínio atual — permitindo aquisição subconsciente sem sobrecarga cognitiva.',
      span: 'lg:col-span-7',
      glow: 'brass' as const,
    },
    {
      icon: Mic,
      code: '02 / SWAIN',
      title: 'Produção Guiada',
      description:
        'Falar e decidir ativamente expõe lacunas reais de vocabulário e ativa a consolidação neural com feedback imediato.',
      span: 'lg:col-span-5',
      glow: 'emerald' as const,
    },
    {
      icon: Compass,
      code: '03 / SCHMIDT',
      title: 'Noticing & Recasting',
      description:
        'Sem punições vermelhas ou listas gramaticais mortas: reformulamos seus deslizes com naturalidade e desconstruímos erros fósseis.',
      span: 'lg:col-span-5',
      glow: 'ocean' as const,
    },
    {
      icon: Brain,
      code: '04 / FSRS v4 + LIE',
      title: 'Memória Determinística',
      description:
        'Nosso Learning Intelligence Engine calcula o decaimento de cada competência CEFR e agenda revisões FSRS v4 no segundo exato antes do esquecimento.',
      span: 'lg:col-span-7',
      glow: 'brass' as const,
    },
  ];

  const faqs = [
    {
      question: 'Como o SPEC substitui aplicativos gamificados tradicionais?',
      answer:
        'Em vez de mascotes infantis, frases soltas e tradução mecânica, o SPEC combina histórias cinematográficas ramificadas (English Adventures), lições estruturadas A1–B2 com validação estrita e um motor determinístico (LIE + FSRS v4) que mede sua evolução real em evidências observáveis.',
    },
    {
      question: 'Como funcionam os múltiplos finais nas English Adventures?',
      answer:
        'Cada cena apresenta opções autênticas em inglês com diferentes tons — Diplomático, Analítico, Empático, Direto ou Informal. A história reage em tela cheia à sua escolha, abre novas ramificações, registra evidência pragmática no LIE e libera até 4 desfechos distintos por episódio.',
    },
    {
      question: 'O Professor IA pode alterar meu nível CEFR arbitrariamente?',
      answer:
        'Não. A IA atua na conversação contextual e escuta ativa; o avanço de nível CEFR e a maestria por habilidade pertencem exclusivamente ao Learning Intelligence Engine determinístico.',
    },
    {
      question: 'Posso começar do zero (A1) ou já ir para níveis intermediários (B1–B2)?',
      answer:
        'Sim. Ao criar sua conta, você passa por um diagnóstico completo de 12 questões (Listening com áudio nativo, Reading e Léxico-Gramática) que calibra automaticamente sua trilha e seu plano diário.',
    },
  ];

  const primaryDestination = isAuthenticated ? '/dashboard' : '/register';
  const waveformHeights = [18, 34, 24, 48, 38, 60, 42, 26, 52, 64, 36, 22, 46, 58, 30, 20, 40, 28];

  return (
    <div className="dark relative min-h-[100dvh] bg-[#070E0B] text-[#F4F5F0] overflow-x-clip">
      {/* 1. Navbar Flutuante Noir Glass (sempre escura na Landing Page) */}
      <header className="fixed top-0 inset-x-0 z-50 px-4 sm:px-6 pt-4">
        <div className="mx-auto max-w-7xl noir-glass rounded-2xl px-4 sm:px-6 h-16 flex items-center justify-between">
          <Link to="/" className="flex items-center gap-2.5 group">
            <SpecLogo size={34} showText={true} />
          </Link>

          <nav className="hidden md:flex items-center gap-7 text-xs font-medium text-[#9FB0A8]">
            <a href="#adventures" className="hover:text-[#F4F5F0] transition-colors">
              Adventures
            </a>
            <a href="#methodology" className="hover:text-[#F4F5F0] transition-colors">
              Metodologia SLA
            </a>
            <a href="#comparison" className="hover:text-[#F4F5F0] transition-colors">
              Diferenciais
            </a>
            <a href="#faq" className="hover:text-[#F4F5F0] transition-colors">
              FAQ
            </a>
          </nav>

          <div className="flex items-center gap-2.5">
            {isAuthenticated ? (
              <Link
                to="/dashboard"
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-xs font-bold transition-all shadow-sm"
              >
                <span>Acessar Painel</span>
                <ArrowRight className="h-3.5 w-3.5" />
              </Link>
            ) : (
              <>
                <Link
                  to="/login"
                  className="hidden sm:inline-flex px-3.5 py-2 rounded-xl text-xs font-semibold text-[#F4F5F0] hover:bg-white/5 transition-colors"
                >
                  Entrar
                </Link>
                <Link
                  to="/register"
                  className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-xs font-bold transition-all shadow-sm"
                >
                  <span>Começar Grátis</span>
                  <ArrowRight className="h-3.5 w-3.5" />
                </Link>
              </>
            )}
          </div>
        </div>
      </header>

      {/* 2. HERO FULL-BLEED CINEMA VIVO (A24 Style + Scroll Parallax) */}
      <section
        ref={heroRef}
        className="relative min-h-[100dvh] flex flex-col justify-between pt-28 pb-10 sm:pb-14 overflow-hidden bg-[#070E0B] text-[#F4F5F0]"
      >
        {/* Fundo Cinematográfico Full-Bleed com Parallax */}
        <motion.div
          style={{ y: heroBgY, scale: heroBgScale }}
          className="pointer-events-none absolute inset-0 z-0"
        >
          <img
            src="/images/adventures/covers/adv-missing-witness.jpg"
            alt="Cena cinematográfica em Soho, Londres — English Adventures"
            className="h-full w-full object-cover object-center opacity-70"
          />
          {/* Vinheta A24 Esquerda -> Direita e Fundo -> Base */}
          <div className="absolute inset-0 bg-gradient-to-r from-[#070E0B] via-[#070E0B]/80 to-[#070E0B]/20" />
          <div className="absolute inset-0 bg-gradient-to-t from-[#070E0B] via-transparent to-[#070E0B]/60" />
          <div className="cinema-grain absolute inset-0 opacity-[0.06] mix-blend-overlay" />
        </motion.div>

        {/* Conteúdo Principal do Hero (Alinhado à Esquerda — Assimetria Cinematográfica) */}
        <motion.div
          style={{ opacity: heroContentOpacity }}
          className="relative z-10 mx-auto w-full max-w-7xl px-4 sm:px-6 lg:px-8 pt-8 sm:pt-14 pb-10"
        >
          <div className="max-w-2xl space-y-6">
            <motion.div
              initial={{ opacity: 0, y: 14 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.6, ease: [0.22, 1, 0.36, 1] }}
              className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-[#2B200B]/85 border border-[#E5A93C]/40 text-[#E5A93C] text-[11px] font-mono font-semibold tracking-wider uppercase backdrop-blur-md"
            >
              <span className="h-1.5 w-1.5 rounded-full bg-[#E5A93C] animate-pulse" />
              <span>CEFR A1 → B2 • Imersão Cinematográfica &amp; FSRS v4</span>
            </motion.div>

            <motion.h1
              initial={{ opacity: 0, y: 24, filter: 'blur(8px)' }}
              animate={{ opacity: 1, y: 0, filter: 'blur(0px)' }}
              transition={{ duration: 0.85, delay: 0.08, ease: [0.22, 1, 0.36, 1] }}
              className="text-4xl sm:text-6xl lg:text-[68px] font-serif font-bold tracking-tight leading-[1.08] text-[#F4F5F0]"
            >
              Domine o inglês através de{' '}
              <span className="italic text-[#E5A93C] inline-block pb-1">
                cinema vivo.
              </span>
            </motion.h1>

            <motion.p
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.75, delay: 0.18, ease: [0.22, 1, 0.36, 1] }}
              className="text-base sm:text-lg text-[#C4D1CB] leading-relaxed max-w-[54ch]"
            >
              Abandone traduções mecânicas e apps infantis. Entre em histórias interativas com múltiplos finais, estúdios reais de fala e um motor determinístico que conduz sua fluência até o nível executivo.
            </motion.p>

            <motion.div
              initial={{ opacity: 0, y: 18 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.7, delay: 0.28, ease: [0.22, 1, 0.36, 1] }}
              className="flex flex-wrap items-center gap-3.5 pt-2"
            >
              <Link to={primaryDestination}>
                <MagneticButton
                  type="button"
                  className="inline-flex items-center gap-2.5 px-6 py-3.5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] font-bold text-sm shadow-[0_14px_38px_-10px_rgba(229,169,60,0.6)] transition-colors cursor-pointer"
                >
                  <Play className="h-4 w-4 fill-current" />
                  <span>{isAuthenticated ? 'Entrar no Painel' : 'Iniciar Episódio 01 Grátis'}</span>
                </MagneticButton>
              </Link>

              <a
                href="#adventures"
                className="inline-flex items-center gap-2 px-5 py-3.5 rounded-xl border border-white/15 bg-white/[0.06] hover:bg-white/[0.12] text-[#F4F5F0] text-sm font-semibold backdrop-blur-md transition-all"
              >
                <span>Explorar os Estúdios</span>
                <ChevronRight className="h-4 w-4 text-[#E5A93C]" />
              </a>
            </motion.div>
          </div>
        </motion.div>

        {/* 3. Faixa Inferior do Hero: 3 Cards Cinematográficos com Rim-Light (Assinatura Mockup #3) */}
        <div className="relative z-10 mx-auto w-full max-w-7xl px-4 sm:px-6 lg:px-8 pt-4">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
            {/* Card 1: English Adventures */}
            <motion.div
              initial={{ opacity: 0, y: 28 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.75, delay: 0.36, ease: [0.22, 1, 0.36, 1] }}
            >
              <TiltSpotlightCard
                glowColor="brass"
                className="!bg-[#0E1A15]/88 !border-[#E5A93C]/35 brass-rim p-4 h-full"
              >
                <Link to={isAuthenticated ? '/adventures' : '/register'} className="block space-y-3 group">
                  <div className="flex items-center justify-between">
                    <h3 className="font-serif text-base font-bold text-[#F4F5F0]">English Adventures</h3>
                    <span className="text-[10px] font-mono uppercase tracking-wider text-[#E5A93C]">
                      Tela Cheia
                    </span>
                  </div>
                  <div className="relative aspect-[16/9] rounded-xl overflow-hidden border border-white/10">
                    <img
                      src="/images/adventures/scenes/adv-missing-witness/soho-interview.jpg"
                      alt="Cena 1 — The Missing Witness"
                      className="h-full w-full object-cover group-hover:scale-105 transition-transform duration-700"
                    />
                    <div className="absolute inset-x-0 bottom-0 h-12 bg-gradient-to-t from-black/85 to-transparent" />
                    <span className="absolute bottom-2 left-2.5 text-[10px] font-mono text-[#E5A93C] tracking-wider">
                      EP 01 • THE SOHO CORRIDOR
                    </span>
                  </div>
                  <div className="h-1 w-full rounded-full bg-white/10 overflow-hidden">
                    <div className="h-full w-2/3 rounded-full bg-[#E5A93C]" />
                  </div>
                </Link>
              </TiltSpotlightCard>
            </motion.div>

            {/* Card 2: AI Speaking Studio */}
            <motion.div
              initial={{ opacity: 0, y: 28 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.75, delay: 0.46, ease: [0.22, 1, 0.36, 1] }}
            >
              <TiltSpotlightCard
                glowColor="emerald"
                className="!bg-[#0E1A15]/88 !border-white/10 p-4 h-full"
              >
                <Link to={isAuthenticated ? '/speaking' : '/register'} className="flex flex-col justify-between h-full space-y-3">
                  <div className="flex items-center justify-between">
                    <h3 className="font-serif text-base font-bold text-[#F4F5F0]">AI Speaking Studio</h3>
                    <span className="text-[10px] font-mono uppercase tracking-wider text-[#49B58C]">
                      Voz Real
                    </span>
                  </div>

                  {/* Waveform Acústica Viva */}
                  <div className="flex items-center justify-center gap-1.5 h-24 rounded-xl bg-[#08110D] border border-white/[0.06] px-4">
                    {waveformHeights.map((h, i) => (
                      <motion.span
                        key={i}
                        animate={{ height: [h * 0.45, h, h * 0.55] }}
                        transition={{
                          duration: 1.4 + (i % 4) * 0.3,
                          repeat: Infinity,
                          ease: 'easeInOut',
                          delay: i * 0.06,
                        }}
                        className={`w-1 rounded-full ${i % 3 === 0 ? 'bg-[#E5A93C]' : 'bg-[#379472]'}`}
                        style={{ height: h }}
                      />
                    ))}
                  </div>

                  <div className="flex items-center justify-between text-[10px] font-mono text-[#9FB0A8]">
                    <span>DIÁLOGO INTERATIVO • WPM</span>
                    <span className="text-[#E5A93C] font-bold">RECASTING ORGÂNICO</span>
                  </div>
                </Link>
              </TiltSpotlightCard>
            </motion.div>

            {/* Card 3: FSRS Mastery Vault */}
            <motion.div
              initial={{ opacity: 0, y: 28 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.75, delay: 0.56, ease: [0.22, 1, 0.36, 1] }}
            >
              <TiltSpotlightCard
                glowColor="brass"
                className="!bg-[#0E1A15]/88 !border-white/10 p-4 h-full"
              >
                <Link to={isAuthenticated ? '/vocabulary' : '/register'} className="flex flex-col justify-between h-full space-y-3">
                  <div className="flex items-center justify-between">
                    <h3 className="font-serif text-base font-bold text-[#F4F5F0]">FSRS Mastery Vault</h3>
                    <span className="text-[10px] font-mono uppercase tracking-wider text-[#E5A93C]">
                      FSRS v4
                    </span>
                  </div>

                  <div className="grid grid-cols-2 gap-2.5 h-24">
                    <div className="rounded-xl bg-[#08110D] border border-white/[0.06] p-2.5 flex flex-col justify-between">
                      <span className="text-[10px] font-mono text-[#9FB0A8]">ESTABILIDADE</span>
                      <span className="text-xl font-mono font-bold text-[#49B58C] tabular-nums">94.6%</span>
                      <div className="h-1 w-full rounded-full bg-white/10">
                        <div className="h-full w-[94%] rounded-full bg-[#379472]" />
                      </div>
                    </div>
                    <div className="rounded-xl bg-[#08110D] border border-white/[0.06] p-2.5 flex flex-col justify-between">
                      <span className="text-[10px] font-mono text-[#9FB0A8]">CHUNKS ATIVOS</span>
                      <span className="text-xl font-mono font-bold text-[#E5A93C] tabular-nums">A1 → B2</span>
                      <div className="h-1 w-full rounded-full bg-white/10">
                        <div className="h-full w-[78%] rounded-full bg-[#E5A93C]" />
                      </div>
                    </div>
                  </div>

                  <div className="flex items-center justify-between text-[10px] font-mono text-[#9FB0A8]">
                    <span>MOTOR DETERMINÍSTICO LIE</span>
                    <span className="text-[#49B58C] font-bold">ZERO DECAIMENTO</span>
                  </div>
                </Link>
              </TiltSpotlightCard>
            </motion.div>
          </div>
        </div>
      </section>

      {/* 4. VITRINE DE EPISÓDIOS: ENGLISH ADVENTURES */}
      <section id="adventures" className="py-24 border-t border-[#DFD9CC] dark:border-white/[0.06]">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 space-y-12">
          <CinemaReveal className="flex flex-col md:flex-row md:items-end justify-between gap-6">
            <div className="space-y-3 max-w-2xl">
              <span className="inline-flex items-center gap-2 text-xs font-mono font-bold uppercase tracking-widest text-[#B87F1E] dark:text-[#E5A93C]">
                <Map className="h-3.5 w-3.5" />
                Temporada 01 • 6 Episódios Ramificados
              </span>
              <h2 className="text-3xl sm:text-5xl font-serif font-bold tracking-tight leading-[1.1]">
                Você no centro da cena,{' '}
                <span className="italic text-[#1C4F3C] dark:text-[#E5A93C]">decidindo o final.</span>
              </h2>
              <p className="text-sm sm:text-base text-[#4D5F57] dark:text-[#9FB0A8] leading-relaxed">
                Cada episódio acontece em tela cheia com ilustrações exclusivas, áudio nativo e escolhas classificadas por tom pragmático. Suas decisões desbloqueiam pistas, vocabulário FSRS e múltiplos finais.
              </p>
            </div>

            <Link
              to={isAuthenticated ? '/adventures' : '/register'}
              className="inline-flex items-center gap-2 text-xs font-mono font-bold uppercase tracking-wider text-[#1C4F3C] dark:text-[#E5A93C] hover:translate-x-1 transition-transform shrink-0"
            >
              <span>Ver todos os 6 episódios</span>
              <ArrowRight className="h-4 w-4" />
            </Link>
          </CinemaReveal>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            {adventures.map((adv, idx) => (
              <CinemaReveal key={adv.id} delay={idx * 0.1}>
                <TiltSpotlightCard glowColor={idx === 1 ? 'emerald' : 'brass'} className="h-full flex flex-col justify-between">
                  <div>
                    <div className="relative aspect-[16/9] w-full overflow-hidden bg-[#08110D]">
                      <img
                        src={adv.coverImageUrl}
                        alt={adv.title}
                        className="h-full w-full object-cover hover:scale-105 transition-transform duration-700 ease-out"
                        loading="lazy"
                      />
                      <div className="absolute inset-x-0 bottom-0 h-20 bg-gradient-to-t from-black/90 via-black/40 to-transparent" />
                      <div className="absolute top-3 left-3 px-2.5 py-0.5 rounded-md bg-black/65 backdrop-blur-md border border-white/15 text-[10px] font-mono font-bold text-[#E5A93C]">
                        {adv.episode}
                      </div>
                      <div className="absolute bottom-2.5 left-3 right-3 flex items-center justify-between">
                        <span className="text-[10px] font-mono uppercase tracking-wider text-white/90 font-semibold">
                          {adv.category}
                        </span>
                        <span className="px-2 py-0.5 rounded bg-[#1C4F3C] text-white text-[10px] font-mono font-bold">
                          {adv.level}
                        </span>
                      </div>
                    </div>

                    <div className="p-6 space-y-2.5">
                      <h3 className="text-xl font-serif font-bold text-[#14251E] dark:text-[#F4F5F0]">
                        {adv.title}
                      </h3>
                      <p className="text-xs font-mono text-[#B87F1E] dark:text-[#E5A93C]">{adv.location}</p>
                      <p className="text-sm text-[#4D5F57] dark:text-[#9FB0A8] leading-relaxed">
                        {adv.description}
                      </p>
                    </div>
                  </div>

                  <div className="px-6 pb-5 pt-4 border-t border-[#DFD9CC]/60 dark:border-white/[0.06] flex items-center justify-between">
                    <span className="text-[11px] font-mono text-[#4D5F57] dark:text-[#9FB0A8]">
                      3–4 finais possíveis
                    </span>
                    <Link
                      to={isAuthenticated ? '/adventures' : '/register'}
                      className="inline-flex items-center gap-1 text-xs font-bold text-[#1C4F3C] dark:text-[#E5A93C] hover:translate-x-1 transition-transform"
                    >
                      <span>Jogar episódio</span>
                      <ChevronRight className="h-3.5 w-3.5" />
                    </Link>
                  </div>
                </TiltSpotlightCard>
              </CinemaReveal>
            ))}
          </div>
        </div>
      </section>

      {/* 5. BENTO ASSIMÉTRICO: OS 4 PILARES CIENTÍFICOS (SLA + LIE) */}
      <section id="methodology" className="py-24 border-t border-[#DFD9CC] dark:border-white/[0.06]">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 space-y-12">
          <CinemaReveal className="max-w-2xl space-y-3">
            <span className="inline-flex items-center gap-2 text-xs font-mono font-bold uppercase tracking-widest text-[#1C4F3C] dark:text-[#49B58C]">
              <Layers className="h-3.5 w-3.5" />
              Ciência Aplicada à Fluência
            </span>
            <h2 className="text-3xl sm:text-5xl font-serif font-bold tracking-tight leading-[1.1]">
              Arquitetura pedagógica,{' '}
              <span className="italic text-[#1C4F3C] dark:text-[#E5A93C]">não gamificação vazia.</span>
            </h2>
          </CinemaReveal>

          <div className="grid grid-cols-1 lg:grid-cols-12 gap-5">
            {slaPillars.map((pillar, idx) => {
              const Icon = pillar.icon;
              return (
                <CinemaReveal key={pillar.code} delay={idx * 0.08} className={pillar.span}>
                  <TiltSpotlightCard glowColor={pillar.glow} className="p-7 h-full flex flex-col justify-between gap-6">
                    <div className="flex items-center justify-between">
                      <span className="text-[11px] font-mono font-bold tracking-widest text-[#B87F1E] dark:text-[#E5A93C]">
                        {pillar.code}
                      </span>
                      <div className="p-2.5 rounded-xl bg-[#ECE7DC] dark:bg-[#14261F] text-[#1C4F3C] dark:text-[#E5A93C] border border-[#DFD9CC] dark:border-white/10">
                        <Icon className="h-5 w-5" />
                      </div>
                    </div>

                    <div className="space-y-2.5">
                      <h3 className="text-2xl font-serif font-bold text-[#14251E] dark:text-[#F4F5F0]">
                        {pillar.title}
                      </h3>
                      <p className="text-sm text-[#4D5F57] dark:text-[#9FB0A8] leading-relaxed max-w-[58ch]">
                        {pillar.description}
                      </p>
                    </div>
                  </TiltSpotlightCard>
                </CinemaReveal>
              );
            })}
          </div>
        </div>
      </section>

      {/* 6. COMPARATIVO EDITORIAL */}
      <section id="comparison" className="py-24 border-t border-[#DFD9CC] dark:border-white/[0.06]">
        <div className="mx-auto max-w-6xl px-4 sm:px-6 lg:px-8 space-y-12">
          <CinemaReveal className="max-w-2xl space-y-3">
            <span className="text-xs font-mono font-bold uppercase tracking-widest text-[#B87F1E] dark:text-[#E5A93C]">
              Comparativo Direto
            </span>
            <h2 className="text-3xl sm:text-4xl font-serif font-bold tracking-tight">
              Por que o SPEC forma falantes reais
            </h2>
          </CinemaReveal>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <CinemaReveal delay={0.05}>
              <div className="rounded-2xl border border-[#DFD9CC] dark:border-white/[0.07] bg-white/60 dark:bg-[#0B1410]/80 p-7 space-y-5 h-full">
                <div className="flex items-center justify-between border-b border-[#DFD9CC] dark:border-white/[0.07] pb-4">
                  <h3 className="text-lg font-serif font-bold text-[#4D5F57] dark:text-[#9FB0A8]">
                    Apps Tradicionais Gamificados
                  </h3>
                  <span className="text-[10px] font-mono uppercase text-[#778880]">Modelo Antigo</span>
                </div>
                <ul className="space-y-3.5 text-sm text-[#4D5F57] dark:text-[#9FB0A8]">
                  {[
                    'Frases artificiais e descontextualizadas para traduzir palavra por palavra',
                    'Avanço baseado em XP artificial sem comprovar competência comunicativa',
                    'Zero atenção a tom pragmático (formal, diplomático ou assertivo)',
                    'Excesso de confetes e notificações que elevam a ansiedade sem gerar fluência',
                  ].map((item, i) => (
                    <li key={i} className="flex items-start gap-3">
                      <X className="h-4 w-4 text-[#E05252] shrink-0 mt-1" />
                      <span>{item}</span>
                    </li>
                  ))}
                </ul>
              </div>
            </CinemaReveal>

            <CinemaReveal delay={0.12}>
              <TiltSpotlightCard glowColor="brass" className="p-7 space-y-5 h-full !border-[#E5A93C]/35 brass-rim">
                <div className="flex items-center justify-between border-b border-[#DFD9CC] dark:border-white/[0.08] pb-4">
                  <h3 className="text-lg font-serif font-bold text-[#14251E] dark:text-[#F4F5F0]">
                    Plataforma SPEC
                  </h3>
                  <span className="px-2.5 py-0.5 rounded-md bg-[#E5A93C]/15 text-[#B87F1E] dark:text-[#E5A93C] text-[10px] font-mono font-bold uppercase">
                    SLA + LIE v2
                  </span>
                </div>
                <ul className="space-y-3.5 text-sm text-[#14251E] dark:text-[#E4EAE7]">
                  {[
                    'English Adventures em tela cheia com escolhas de tom e múltiplos finais reais',
                    'Lições densas de 8 ciclos com bloqueio pedagógico até o domínio comprovado',
                    'FSRS v4 calculando o ponto exato de revisão dos seus chunks reais',
                    'Estúdios dedicados de Listening Multi-Pass, Speaking, Writing e Tutor IA',
                  ].map((item, i) => (
                    <li key={i} className="flex items-start gap-3">
                      <Check className="h-4 w-4 text-[#379472] dark:text-[#49B58C] shrink-0 mt-1" />
                      <span>{item}</span>
                    </li>
                  ))}
                </ul>
              </TiltSpotlightCard>
            </CinemaReveal>
          </div>
        </div>
      </section>

      {/* 7. FAQ EDITORIAL */}
      <section id="faq" className="py-24 border-t border-[#DFD9CC] dark:border-white/[0.06]">
        <div className="mx-auto max-w-4xl px-4 sm:px-6 lg:px-8 space-y-10">
          <CinemaReveal className="space-y-2">
            <span className="text-xs font-mono font-bold uppercase tracking-widest text-[#B87F1E] dark:text-[#E5A93C]">
              Perguntas Frequentes
            </span>
            <h2 className="text-3xl sm:text-4xl font-serif font-bold tracking-tight">
              Tudo o que você precisa saber
            </h2>
          </CinemaReveal>

          <div className="divide-y divide-[#DFD9CC] dark:divide-white/[0.08] border-y border-[#DFD9CC] dark:border-white/[0.08]">
            {faqs.map((faq, idx) => {
              const isOpen = openFaqIndex === idx;
              return (
                <div key={idx} className="py-5">
                  <button
                    type="button"
                    onClick={() => setOpenFaqIndex(isOpen ? null : idx)}
                    className="w-full flex items-center justify-between gap-4 text-left cursor-pointer group"
                  >
                    <span className="text-base sm:text-lg font-serif font-semibold text-[#14251E] dark:text-[#F4F5F0] group-hover:text-[#1C4F3C] dark:group-hover:text-[#E5A93C] transition-colors">
                      {faq.question}
                    </span>
                    <ChevronDown
                      className={`h-5 w-5 text-[#E5A93C] shrink-0 transition-transform duration-300 ${
                        isOpen ? 'rotate-180' : ''
                      }`}
                    />
                  </button>
                  <AnimatePresence initial={false}>
                    {isOpen && (
                      <motion.div
                        initial={{ height: 0, opacity: 0 }}
                        animate={{ height: 'auto', opacity: 1 }}
                        exit={{ height: 0, opacity: 0 }}
                        transition={{ duration: 0.28, ease: [0.22, 1, 0.36, 1] }}
                        className="overflow-hidden"
                      >
                        <p className="pt-3 text-sm text-[#4D5F57] dark:text-[#9FB0A8] leading-relaxed max-w-[68ch]">
                          {faq.answer}
                        </p>
                      </motion.div>
                    )}
                  </AnimatePresence>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* 8. FINALE CINEMATOGRÁFICO CTA */}
      <section className="py-20 px-4 sm:px-6 lg:px-8">
        <CinemaReveal className="mx-auto max-w-7xl">
          <div className="relative rounded-3xl overflow-hidden border border-[#E5A93C]/30 bg-[#070E0B] text-[#F4F5F0] p-10 sm:p-16">
            <img
              src="/images/adventures/covers/adv-alpine-connection.jpg"
              alt="Expresso noturno alpino"
              className="pointer-events-none absolute inset-0 h-full w-full object-cover opacity-40"
              loading="lazy"
            />
            <div className="pointer-events-none absolute inset-0 bg-gradient-to-r from-[#070E0B] via-[#070E0B]/85 to-[#070E0B]/40" />

            <div className="relative z-10 max-w-xl space-y-6">
              <div className="inline-flex items-center gap-2 text-xs font-mono font-bold uppercase tracking-widest text-[#E5A93C]">
                <Award className="h-4 w-4" />
                <span>Sua próxima cena começa agora</span>
              </div>
              <h2 className="text-3xl sm:text-5xl font-serif font-bold leading-[1.1]">
                Pronto para pensar e agir em{' '}
                <span className="italic text-[#E5A93C]">inglês autêntico?</span>
              </h2>
              <p className="text-sm sm:text-base text-[#C4D1CB] leading-relaxed">
                Faça seu diagnóstico gratuito de 12 questões e destrave sua trilha personalizada A1–B2 com English Adventures em tela cheia.
              </p>
              <div className="flex flex-wrap items-center gap-3 pt-2">
                <Link to={primaryDestination}>
                  <MagneticButton
                    type="button"
                    className="inline-flex items-center gap-2 px-6 py-3.5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] font-bold text-sm shadow-lg transition-colors cursor-pointer"
                  >
                    <Sparkles className="h-4 w-4" />
                    <span>{isAuthenticated ? 'Voltar ao Painel' : 'Criar Conta Gratuita'}</span>
                    <ArrowRight className="h-4 w-4" />
                  </MagneticButton>
                </Link>
                <Link
                  to="/login"
                  className="inline-flex items-center gap-2 px-5 py-3.5 rounded-xl border border-white/15 bg-white/5 hover:bg-white/10 text-white text-sm font-semibold backdrop-blur-md transition-colors"
                >
                  <Headphones className="h-4 w-4 text-[#49B58C]" />
                  <span>Já tenho conta</span>
                </Link>
              </div>
            </div>
          </div>
        </CinemaReveal>
      </section>

      {/* 9. Rodapé Minimalista */}
      <footer className="border-t border-[#DFD9CC] dark:border-white/[0.06] py-10">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 flex flex-col sm:flex-row items-center justify-between gap-4 text-xs text-[#4D5F57] dark:text-[#9FB0A8]">
          <SpecLogo size={28} showText={true} />
          <div className="flex flex-wrap items-center justify-center gap-5 font-mono">
            <a href="#adventures" className="hover:text-[#E5A93C] transition-colors">Adventures</a>
            <a href="#methodology" className="hover:text-[#E5A93C] transition-colors">SLA &amp; LIE</a>
            <Link to="/privacidade" className="hover:text-[#E5A93C] transition-colors">Privacidade (LGPD)</Link>
            <Link to="/termos" className="hover:text-[#E5A93C] transition-colors">Termos</Link>
            <Link to="/login" className="hover:text-[#E5A93C] transition-colors">Entrar</Link>
            <Link to="/register" className="hover:text-[#E5A93C] transition-colors">Cadastro</Link>
          </div>
          <span className="font-mono text-[11px]">© 2026 SPEC • Learning Intelligence</span>
        </div>
      </footer>
    </div>
  );
};
