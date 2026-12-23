import React, { useState, useRef, useEffect } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { motion, AnimatePresence } from 'motion/react';
import { useAuthStore } from '../../store/authStore';
import { useThemeStore } from '../../store/themeStore';
import { AudioSpeedControl } from '../audio/AudioSpeedControl';
import {
  BookOpen,
  Brain,
  Flame,
  Sparkles,
  LogOut,
  MessageSquare,
  Sun,
  Moon,
  Compass,
  ShieldAlert,
  TrendingUp,
  Headphones,
  Mic,
  Zap,
  Map,
  PenTool,
  Award,
  ChevronDown,
  Layers,
  Settings,
  Menu,
  X,
} from 'lucide-react';
import { SpecLogo } from '../brand/SpecLogo';

export const Navbar: React.FC = () => {
  const { user, logout } = useAuthStore();
  const { theme, toggleTheme } = useThemeStore();
  const navigate = useNavigate();
  const location = useLocation();

  const [isLabsOpen, setIsLabsOpen] = useState(false);
  const [isResourcesOpen, setIsResourcesOpen] = useState(false);
  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false);

  const labsRef = useRef<HTMLDivElement>(null);
  const resourcesRef = useRef<HTMLDivElement>(null);
  const labsTimeoutRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const resourcesTimeoutRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const handleLabsMouseEnter = () => {
    if (labsTimeoutRef.current) clearTimeout(labsTimeoutRef.current);
    setIsLabsOpen(true);
    setIsResourcesOpen(false);
  };

  const handleLabsMouseLeave = () => {
    labsTimeoutRef.current = setTimeout(() => setIsLabsOpen(false), 160);
  };

  const handleResourcesMouseEnter = () => {
    if (resourcesTimeoutRef.current) clearTimeout(resourcesTimeoutRef.current);
    setIsResourcesOpen(true);
    setIsLabsOpen(false);
  };

  const handleResourcesMouseLeave = () => {
    resourcesTimeoutRef.current = setTimeout(() => setIsResourcesOpen(false), 160);
  };

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (labsRef.current && !labsRef.current.contains(event.target as Node)) {
        setIsLabsOpen(false);
      }
      if (resourcesRef.current && !resourcesRef.current.contains(event.target as Node)) {
        setIsResourcesOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  useEffect(() => {
    setIsMobileMenuOpen(false);
    setIsLabsOpen(false);
    setIsResourcesOpen(false);
  }, [location.pathname]);

  const practiceStudioItems = [
    { label: 'Listening Lab', path: '/listening', icon: Headphones, desc: 'Multi-Pass e Shadowing guiado' },
    { label: 'Speaking Studio', path: '/speaking', icon: Mic, desc: 'Fluência, hesitação e WPM em tempo real' },
    { label: 'Writing Studio', path: '/writing', icon: PenTool, desc: 'Produção textual com rubricas CEFR' },
    { label: 'Think in English', path: '/think-in-english', icon: Zap, desc: 'Associação direta e reflexo rápido' },
  ];

  const resourceItems = [
    { label: 'Vocabulário FSRS', path: '/vocabulary', icon: Brain, desc: 'Repetição espaçada com FSRS v4' },
    { label: 'Erros Fósseis', path: '/mistakes', icon: ShieldAlert, desc: 'Desconstrução com Noticing guiado' },
    { label: 'Explorar / Imersão', path: '/explore', icon: Compass, desc: 'Cenários e leitura contextual autêntica' },
    { label: 'Certificações de Nível', path: '/assessments', icon: Award, desc: 'Avaliações canônicas de proficiência' },
  ];

  const isDashboardActive = location.pathname === '/dashboard';
  const isLessonsActive = location.pathname.startsWith('/lessons');
  const isAdventuresActive = location.pathname.startsWith('/adventures');
  const isLabsActive = practiceStudioItems.some(i => location.pathname.startsWith(i.path));
  const isResourcesActive = resourceItems.some(i => location.pathname.startsWith(i.path));
  const isTutorActive = location.pathname.startsWith('/tutor');
  const isProgressActive = location.pathname.startsWith('/progress');

  const activePillClass =
    'absolute inset-0 rounded-xl bg-[#1C4F3C] dark:bg-[#1B3329] border border-[#2D7A5E]/40 dark:border-[#E5A93C]/30 shadow-xs -z-10';

  return (
    <header className="sticky top-0 z-40 w-full px-3 sm:px-6 pt-3 pb-1">
      <div className="mx-auto max-w-7xl noir-glass rounded-2xl px-3 sm:px-5 h-16 flex items-center justify-between gap-3">
        {/* Marca + Navegação Desktop */}
        <div className="flex items-center gap-3 lg:gap-5 min-w-0">
          <Link
            to="/dashboard"
            className="flex items-center gap-2 font-bold tracking-tight text-[#14251E] dark:text-[#F4F5F0] group shrink-0"
          >
            <SpecLogo size={34} showText={true} />
          </Link>

          <nav className="hidden lg:flex items-center gap-1" aria-label="Navegação principal">
            {/* 1. Painel */}
            <Link
              to="/dashboard"
              className={`relative flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold transition-colors ${
                isDashboardActive
                  ? 'text-white dark:text-[#F4F5F0]'
                  : 'text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-[#F4F5F0]'
              }`}
            >
              {isDashboardActive && (
                <motion.span
                  layoutId="specActiveNavPill"
                  className={activePillClass}
                  transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                />
              )}
              <Sparkles className="h-3.5 w-3.5 text-[#E5A93C]" />
              <span>Painel</span>
            </Link>

            {/* 2. Lições */}
            <Link
              to="/lessons"
              className={`relative flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold transition-colors ${
                isLessonsActive
                  ? 'text-white dark:text-[#F4F5F0]'
                  : 'text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-[#F4F5F0]'
              }`}
            >
              {isLessonsActive && (
                <motion.span
                  layoutId="specActiveNavPill"
                  className={activePillClass}
                  transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                />
              )}
              <BookOpen className="h-3.5 w-3.5 text-[#379472]" />
              <span>Lições</span>
              <span className="text-[10px] font-mono px-1.5 py-0.2 rounded-md bg-[#E5A93C]/15 text-[#B87F1E] dark:text-[#E5A93C] border border-[#E5A93C]/25">
                A1–B2
              </span>
            </Link>

            {/* 3. Adventures */}
            <Link
              to="/adventures"
              className={`relative flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold transition-colors ${
                isAdventuresActive
                  ? 'text-white dark:text-[#F4F5F0]'
                  : 'text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-[#F4F5F0]'
              }`}
            >
              {isAdventuresActive && (
                <motion.span
                  layoutId="specActiveNavPill"
                  className={activePillClass}
                  transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                />
              )}
              <Map className="h-3.5 w-3.5 text-[#E5A93C]" />
              <span>Adventures</span>
            </Link>

            {/* 4. Prática & Labs */}
            <div
              className="relative"
              ref={labsRef}
              onMouseEnter={handleLabsMouseEnter}
              onMouseLeave={handleLabsMouseLeave}
            >
              <button
                type="button"
                onClick={() => {
                  setIsLabsOpen(prev => !prev);
                  setIsResourcesOpen(false);
                }}
                className={`relative flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold transition-colors cursor-pointer ${
                  isLabsActive
                    ? 'text-white dark:text-[#F4F5F0]'
                    : 'text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-[#F4F5F0]'
                }`}
              >
                {isLabsActive && (
                  <motion.span
                    layoutId="specActiveNavPill"
                    className={activePillClass}
                    transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                  />
                )}
                <Layers className="h-3.5 w-3.5 text-[#379472]" />
                <span>Estúdios</span>
                <ChevronDown
                  className={`h-3 w-3 transition-transform duration-200 ${isLabsOpen ? 'rotate-180' : ''}`}
                />
              </button>

              <AnimatePresence>
                {isLabsOpen && (
                  <motion.div
                    initial={{ opacity: 0, y: 8, scale: 0.97 }}
                    animate={{ opacity: 1, y: 0, scale: 1 }}
                    exit={{ opacity: 0, y: 6, scale: 0.97 }}
                    transition={{ duration: 0.2, ease: [0.22, 1, 0.36, 1] }}
                    className="absolute left-0 mt-2 w-76 rounded-2xl border border-[#DFD9CC] dark:border-white/10 bg-white/95 dark:bg-[#0D1914]/95 backdrop-blur-xl p-2 shadow-2xl z-50"
                    onMouseEnter={handleLabsMouseEnter}
                    onMouseLeave={handleLabsMouseLeave}
                  >
                    <div className="px-3 py-1.5 text-[10px] font-mono font-bold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] border-b border-[#DFD9CC]/60 dark:border-white/[0.06] mb-1 flex items-center justify-between">
                      <span>Estúdios de Imersão</span>
                      <span className="text-[9px] text-[#E5A93C]">SLA Ativo</span>
                    </div>
                    {practiceStudioItems.map(item => {
                      const Icon = item.icon;
                      const isActive = location.pathname.startsWith(item.path);
                      return (
                        <Link
                          key={item.path}
                          to={item.path}
                          onClick={() => setIsLabsOpen(false)}
                          className={`flex items-start gap-3 p-2.5 rounded-xl transition-all ${
                            isActive
                              ? 'bg-[#E4EFE9] dark:bg-[#192F26] border border-[#2D7A5E]/30'
                              : 'hover:bg-[#F6F3EC] dark:hover:bg-white/[0.04]'
                          }`}
                        >
                          <div className="p-2 rounded-lg bg-[#ECE7DC] dark:bg-[#14261F] text-[#1C4F3C] dark:text-[#E5A93C] shrink-0 mt-0.5">
                            <Icon className="h-4 w-4" />
                          </div>
                          <div>
                            <div className="text-xs font-bold font-serif text-[#14251E] dark:text-[#F4F5F0]">
                              {item.label}
                            </div>
                            <div className="text-[11px] text-[#4D5F57] dark:text-[#9FB0A8]">{item.desc}</div>
                          </div>
                        </Link>
                      );
                    })}
                  </motion.div>
                )}
              </AnimatePresence>
            </div>

            {/* 5. Recursos */}
            <div
              className="relative"
              ref={resourcesRef}
              onMouseEnter={handleResourcesMouseEnter}
              onMouseLeave={handleResourcesMouseLeave}
            >
              <button
                type="button"
                onClick={() => {
                  setIsResourcesOpen(prev => !prev);
                  setIsLabsOpen(false);
                }}
                className={`relative flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold transition-colors cursor-pointer ${
                  isResourcesActive
                    ? 'text-white dark:text-[#F4F5F0]'
                    : 'text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-[#F4F5F0]'
                }`}
              >
                {isResourcesActive && (
                  <motion.span
                    layoutId="specActiveNavPill"
                    className={activePillClass}
                    transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                  />
                )}
                <Brain className="h-3.5 w-3.5 text-[#379472]" />
                <span>Recursos</span>
                <ChevronDown
                  className={`h-3 w-3 transition-transform duration-200 ${isResourcesOpen ? 'rotate-180' : ''}`}
                />
              </button>

              <AnimatePresence>
                {isResourcesOpen && (
                  <motion.div
                    initial={{ opacity: 0, y: 8, scale: 0.97 }}
                    animate={{ opacity: 1, y: 0, scale: 1 }}
                    exit={{ opacity: 0, y: 6, scale: 0.97 }}
                    transition={{ duration: 0.2, ease: [0.22, 1, 0.36, 1] }}
                    className="absolute left-0 mt-2 w-76 rounded-2xl border border-[#DFD9CC] dark:border-white/10 bg-white/95 dark:bg-[#0D1914]/95 backdrop-blur-xl p-2 shadow-2xl z-50"
                    onMouseEnter={handleResourcesMouseEnter}
                    onMouseLeave={handleResourcesMouseLeave}
                  >
                    <div className="px-3 py-1.5 text-[10px] font-mono font-bold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] border-b border-[#DFD9CC]/60 dark:border-white/[0.06] mb-1 flex items-center justify-between">
                      <span>Cofre &amp; Inteligência</span>
                      <span className="text-[9px] text-[#E5A93C]">FSRS v4</span>
                    </div>
                    {resourceItems.map(item => {
                      const Icon = item.icon;
                      const isActive = location.pathname.startsWith(item.path);
                      return (
                        <Link
                          key={item.path}
                          to={item.path}
                          onClick={() => setIsResourcesOpen(false)}
                          className={`flex items-start gap-3 p-2.5 rounded-xl transition-all ${
                            isActive
                              ? 'bg-[#E4EFE9] dark:bg-[#192F26] border border-[#2D7A5E]/30'
                              : 'hover:bg-[#F6F3EC] dark:hover:bg-white/[0.04]'
                          }`}
                        >
                          <div className="p-2 rounded-lg bg-[#ECE7DC] dark:bg-[#14261F] text-[#1C4F3C] dark:text-[#E5A93C] shrink-0 mt-0.5">
                            <Icon className="h-4 w-4" />
                          </div>
                          <div>
                            <div className="text-xs font-bold font-serif text-[#14251E] dark:text-[#F4F5F0]">
                              {item.label}
                            </div>
                            <div className="text-[11px] text-[#4D5F57] dark:text-[#9FB0A8]">{item.desc}</div>
                          </div>
                        </Link>
                      );
                    })}
                  </motion.div>
                )}
              </AnimatePresence>
            </div>

            {/* 6. Professor IA */}
            <Link
              to="/tutor"
              className={`relative flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold transition-colors ${
                isTutorActive
                  ? 'text-white dark:text-[#F4F5F0]'
                  : 'text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-[#F4F5F0]'
              }`}
            >
              {isTutorActive && (
                <motion.span
                  layoutId="specActiveNavPill"
                  className={activePillClass}
                  transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                />
              )}
              <MessageSquare className="h-3.5 w-3.5 text-[#379472]" />
              <span>Tutor IA</span>
            </Link>

            {/* 7. Progresso */}
            <Link
              to="/progress"
              className={`relative flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-semibold transition-colors ${
                isProgressActive
                  ? 'text-white dark:text-[#F4F5F0]'
                  : 'text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-[#F4F5F0]'
              }`}
            >
              {isProgressActive && (
                <motion.span
                  layoutId="specActiveNavPill"
                  className={activePillClass}
                  transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                />
              )}
              <TrendingUp className="h-3.5 w-3.5 text-[#E5A93C]" />
              <span>Progresso</span>
            </Link>
          </nav>
        </div>

        {/* Status do Aluno + Controles */}
        <div className="flex items-center gap-2 shrink-0">
          <AudioSpeedControl variant="compact" className="hidden md:inline-flex" />
          {user && (
            <div className="hidden sm:flex items-center gap-2">
              <div className="flex items-center gap-1.5 px-2.5 py-1 rounded-xl bg-[#E5A93C]/12 border border-[#E5A93C]/30 text-[11px] font-mono font-bold text-[#B87F1E] dark:text-[#E5A93C] tabular-nums">
                <Flame className="h-3.5 w-3.5 fill-current" />
                <span>{user.currentStreakDays || 0}d</span>
              </div>
              <div className="px-2.5 py-1 rounded-xl bg-[#1C4F3C]/12 dark:bg-[#193027] border border-[#2D7A5E]/30 text-[11px] font-mono font-bold text-[#1C4F3C] dark:text-[#49B58C]">
                CEFR {user.currentCefrLevel || 'A1'}
              </div>
            </div>
          )}

          <Link
            to="/settings"
            className="p-2 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/60 dark:bg-white/[0.04] text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-[#E5A93C] hover:border-[#E5A93C]/50 transition-all"
            title="Perfil, Segurança & LGPD"
            aria-label="Configurações da conta"
          >
            <Settings className="h-4 w-4" />
          </Link>

          <button
            type="button"
            onClick={toggleTheme}
            className="p-2 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/60 dark:bg-white/[0.04] text-[#4D5F57] dark:text-[#E5A93C] hover:border-[#E5A93C]/50 transition-all cursor-pointer"
            title={theme === 'dark' ? 'Alternar para Modo Claro Editorial' : 'Alternar para Noir Cinematográfico'}
            aria-label="Alternar tema"
          >
            {theme === 'dark' ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
          </button>

          <button
            type="button"
            onClick={handleLogout}
            className="hidden sm:inline-flex items-center gap-1.5 px-2.5 py-2 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/60 dark:bg-white/[0.04] text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#E05252] hover:border-[#E05252]/40 transition-all text-xs font-medium cursor-pointer"
            title="Sair da conta"
          >
            <LogOut className="h-3.5 w-3.5" />
          </button>

          <button
            type="button"
            onClick={() => setIsMobileMenuOpen(prev => !prev)}
            className="lg:hidden p-2 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/60 dark:bg-white/[0.04] text-[#14251E] dark:text-[#F4F5F0] cursor-pointer"
            aria-label="Abrir menu"
          >
            {isMobileMenuOpen ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
          </button>
        </div>
      </div>

      {/* Menu Mobile com Física Spring */}
      <AnimatePresence>
        {isMobileMenuOpen && (
          <motion.div
            initial={{ opacity: 0, y: -10, scale: 0.98 }}
            animate={{ opacity: 1, y: 0, scale: 1 }}
            exit={{ opacity: 0, y: -10, scale: 0.98 }}
            transition={{ duration: 0.25, ease: [0.22, 1, 0.36, 1] }}
            className="lg:hidden mx-auto max-w-7xl mt-2 noir-glass rounded-2xl p-4 space-y-4"
          >
            <div className="grid grid-cols-2 gap-2">
              <Link to="/dashboard" className="flex items-center gap-2 p-2.5 rounded-xl bg-white/50 dark:bg-white/[0.04] text-xs font-semibold">
                <Sparkles className="h-4 w-4 text-[#E5A93C]" /> Painel
              </Link>
              <Link to="/lessons" className="flex items-center gap-2 p-2.5 rounded-xl bg-white/50 dark:bg-white/[0.04] text-xs font-semibold">
                <BookOpen className="h-4 w-4 text-[#379472]" /> Lições A1–B2
              </Link>
              <Link to="/adventures" className="flex items-center gap-2 p-2.5 rounded-xl bg-white/50 dark:bg-white/[0.04] text-xs font-semibold">
                <Map className="h-4 w-4 text-[#E5A93C]" /> Adventures
              </Link>
              <Link to="/tutor" className="flex items-center gap-2 p-2.5 rounded-xl bg-white/50 dark:bg-white/[0.04] text-xs font-semibold">
                <MessageSquare className="h-4 w-4 text-[#379472]" /> Tutor IA
              </Link>
              <Link to="/progress" className="flex items-center gap-2 p-2.5 rounded-xl bg-white/50 dark:bg-white/[0.04] text-xs font-semibold">
                <TrendingUp className="h-4 w-4 text-[#E5A93C]" /> Progresso
              </Link>
              <Link to="/vocabulary" className="flex items-center gap-2 p-2.5 rounded-xl bg-white/50 dark:bg-white/[0.04] text-xs font-semibold">
                <Brain className="h-4 w-4 text-[#379472]" /> Vocabulário
              </Link>
            </div>

            <div className="border-t border-[#DFD9CC]/60 dark:border-white/10 pt-3 grid grid-cols-2 gap-2">
              {practiceStudioItems.map(item => {
                const Icon = item.icon;
                return (
                  <Link
                    key={item.path}
                    to={item.path}
                    className="flex items-center gap-2 p-2 rounded-xl text-xs text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-white"
                  >
                    <Icon className="h-3.5 w-3.5 text-[#E5A93C]" />
                    <span>{item.label}</span>
                  </Link>
                );
              })}
              {resourceItems.slice(1).map(item => {
                const Icon = item.icon;
                return (
                  <Link
                    key={item.path}
                    to={item.path}
                    className="flex items-center gap-2 p-2 rounded-xl text-xs text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-white"
                  >
                    <Icon className="h-3.5 w-3.5 text-[#379472]" />
                    <span>{item.label}</span>
                  </Link>
                );
              })}
            </div>

            <div className="border-t border-[#DFD9CC]/60 dark:border-white/10 pt-3 flex items-center justify-between">
              <span className="text-xs font-mono text-[#9FB0A8]">
                {user?.fullName} • CEFR {user?.currentCefrLevel || 'A1'}
              </span>
              <button
                type="button"
                onClick={handleLogout}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#E05252]/15 text-[#E05252] text-xs font-semibold cursor-pointer"
              >
                <LogOut className="h-3.5 w-3.5" /> Sair
              </button>
            </div>
          </motion.div>
        )}
      </AnimatePresence>
    </header>
  );
};
