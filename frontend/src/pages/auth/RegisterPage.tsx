import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { motion } from 'motion/react';
import { api } from '../../api/client';
import { useAuthStore } from '../../store/authStore';
import { useThemeStore } from '../../store/themeStore';
import { AuthResponse } from '../../types';
import { ArrowRight, Lock, Mail, User, AlertCircle, Clock, Sun, Moon, ArrowLeft, Compass } from 'lucide-react';
import { SpecLogo } from '../../components/brand/SpecLogo';
import { MagneticButton } from '../../components/cinema/MotionPrimitives';

export const RegisterPage: React.FC = () => {
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [dailyGoalMinutes, setDailyGoalMinutes] = useState(30);
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  const { setAuth } = useAuthStore();
  const { theme, toggleTheme } = useThemeStore();
  const navigate = useNavigate();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setIsLoading(true);

    try {
      const data = await api.post<AuthResponse>('/auth/register', {
        fullName,
        email,
        password,
        dailyGoalMinutes,
        initialCefrLevel: 'A1',
      });
      setAuth(data.accessToken, data.user);
      navigate('/diagnostic');
    } catch (err: any) {
      setError(err.message || 'Falha ao criar conta. Tente novamente.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="relative min-h-[100dvh] grid grid-cols-1 lg:grid-cols-12 bg-[#F6F3EC] dark:bg-[#070E0B] text-[#14251E] dark:text-[#F4F5F0] overflow-hidden">
      {/* Coluna Esquerda Cinematográfica */}
      <div className="relative hidden lg:flex lg:col-span-6 xl:col-span-7 flex-col justify-between p-12 bg-[#070E0B] text-[#F4F5F0] overflow-hidden">
        <img
          src="/images/adventures/covers/adv-alpine-connection.jpg"
          alt="Expresso noturno nos Alpes — SPEC"
          className="absolute inset-0 h-full w-full object-cover opacity-75"
        />
        <div className="absolute inset-0 bg-gradient-to-t from-[#070E0B] via-[#070E0B]/45 to-[#070E0B]/55" />
        <div className="cinema-grain absolute inset-0 opacity-[0.06] mix-blend-overlay" />

        <div className="relative z-10 flex items-center justify-between">
          <Link to="/" className="group">
            <SpecLogo size={38} showText={true} />
          </Link>
          <span className="px-3 py-1 rounded-full bg-black/50 backdrop-blur-md border border-[#E5A93C]/35 text-[11px] font-mono font-semibold text-[#E5A93C]">
            DIAGNÓSTICO CEFR INCLUSO
          </span>
        </div>

        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.75, ease: [0.22, 1, 0.36, 1] }}
          className="relative z-10 max-w-lg space-y-4"
        >
          <span className="inline-flex items-center gap-1.5 text-xs font-mono uppercase tracking-widest text-[#E5A93C]">
            <Compass className="h-3.5 w-3.5" />
            Episódio 03 • Travessia Alpina
          </span>
          <h1 className="text-4xl xl:text-5xl font-serif font-bold leading-[1.1]">
            Comece sua jornada de{' '}
            <span className="italic text-[#E5A93C]">imersão real.</span>
          </h1>
          <p className="text-sm text-[#C4D1CB] leading-relaxed">
            Em 3 minutos avaliamos seu nível CEFR em Listening, Reading e Léxico-Gramática para montar sua trilha diária sob medida.
          </p>
        </motion.div>
      </div>

      {/* Coluna Direita: Formulário de Cadastro */}
      <div className="relative lg:col-span-6 xl:col-span-5 flex flex-col items-center justify-center p-6 sm:p-10">
        <div className="absolute top-5 left-5 right-5 flex items-center justify-between">
          <Link
            to="/"
            className="inline-flex items-center gap-2 px-3 py-1.5 rounded-xl noir-glass text-xs font-semibold text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-[#F4F5F0] transition-all"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            <span>Início</span>
          </Link>

          <button
            onClick={toggleTheme}
            type="button"
            title="Alternar tema"
            className="p-2 rounded-xl noir-glass text-[#4D5F57] dark:text-[#E5A93C] hover:border-[#E5A93C]/50 transition-all cursor-pointer"
          >
            {theme === 'dark' ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
          </button>
        </div>

        <motion.div
          initial={{ opacity: 0, y: 18, filter: 'blur(6px)' }}
          animate={{ opacity: 1, y: 0, filter: 'blur(0px)' }}
          transition={{ duration: 0.65, ease: [0.22, 1, 0.36, 1] }}
          className="w-full max-w-md noir-glass rounded-3xl p-8 sm:p-9 space-y-6 mt-10 lg:mt-0"
        >
          <div className="space-y-1.5">
            <div className="lg:hidden mb-3">
              <SpecLogo size={40} showText={true} />
            </div>
            <span className="text-[11px] font-mono font-bold uppercase tracking-widest text-[#B87F1E] dark:text-[#E5A93C]">
              Nova Conta
            </span>
            <h2 className="text-3xl font-serif font-bold tracking-tight text-[#14251E] dark:text-[#F4F5F0]">
              Crie seu acesso
            </h2>
            <p className="text-xs sm:text-sm text-[#4D5F57] dark:text-[#9FB0A8]">
              Defina sua meta diária e desbloqueie o catálogo completo.
            </p>
          </div>

          {error && (
            <div className="flex items-center gap-2.5 p-3 rounded-xl bg-[#E05252]/12 border border-[#E05252]/35 text-xs text-[#E05252]">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          <form className="space-y-4" onSubmit={handleSubmit}>
            <div>
              <label className="block text-[11px] font-mono font-semibold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] mb-1">
                Nome Completo
              </label>
              <div className="relative">
                <User className="absolute left-3.5 top-3 h-4 w-4 text-[#778880]" />
                <input
                  type="text"
                  required
                  value={fullName}
                  onChange={e => setFullName(e.target.value)}
                  placeholder="Carlos Oliveira"
                  className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/70 dark:bg-[#09120E]/80 text-[#14251E] dark:text-[#F4F5F0] text-sm focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none transition-all"
                />
              </div>
            </div>

            <div>
              <label className="block text-[11px] font-mono font-semibold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] mb-1">
                E-mail
              </label>
              <div className="relative">
                <Mail className="absolute left-3.5 top-3 h-4 w-4 text-[#778880]" />
                <input
                  type="email"
                  required
                  value={email}
                  onChange={e => setEmail(e.target.value)}
                  placeholder="seu.email@exemplo.com"
                  className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/70 dark:bg-[#09120E]/80 text-[#14251E] dark:text-[#F4F5F0] text-sm focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none transition-all"
                />
              </div>
            </div>

            <div>
              <label className="block text-[11px] font-mono font-semibold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] mb-1">
                Senha (mínimo 8 caracteres)
              </label>
              <div className="relative">
                <Lock className="absolute left-3.5 top-3 h-4 w-4 text-[#778880]" />
                <input
                  type="password"
                  required
                  minLength={8}
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                  placeholder="••••••••"
                  className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/70 dark:bg-[#09120E]/80 text-[#14251E] dark:text-[#F4F5F0] text-sm focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none transition-all"
                />
              </div>
            </div>

            <div>
              <label className="block text-[11px] font-mono font-semibold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] mb-1.5">
                Meta Diária de Imersão
              </label>
              <div className="grid grid-cols-3 gap-2">
                {[15, 30, 45].map(mins => (
                  <button
                    type="button"
                    key={mins}
                    onClick={() => setDailyGoalMinutes(mins)}
                    className={`flex items-center justify-center gap-1.5 py-2.5 px-3 rounded-xl border text-xs font-mono font-bold transition-all cursor-pointer ${
                      dailyGoalMinutes === mins
                        ? 'border-[#E5A93C] bg-[#E5A93C]/15 text-[#14251E] dark:text-[#E5A93C]'
                        : 'border-[#DFD9CC] dark:border-white/10 text-[#4D5F57] dark:text-[#9FB0A8] hover:border-[#E5A93C]/40'
                    }`}
                  >
                    <Clock className="h-3.5 w-3.5" />
                    <span>{mins}m</span>
                  </button>
                ))}
              </div>
            </div>

            <MagneticButton
              type="submit"
              disabled={isLoading}
              className="w-full mt-2 flex items-center justify-center gap-2 py-3 px-5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] font-bold text-sm disabled:opacity-50 transition-colors shadow-[0_12px_30px_-10px_rgba(229,169,60,0.5)] cursor-pointer"
            >
              <span>{isLoading ? 'Criando conta...' : 'Criar Conta e Iniciar Diagnóstico'}</span>
              <ArrowRight className="h-4 w-4" />
            </MagneticButton>
          </form>

          <div className="text-center pt-4 border-t border-[#DFD9CC]/70 dark:border-white/[0.08]">
            <p className="text-xs text-[#4D5F57] dark:text-[#9FB0A8]">
              Já possui conta?{' '}
              <Link
                to="/login"
                className="font-bold text-[#1C4F3C] dark:text-[#E5A93C] hover:underline underline-offset-2"
              >
                Faça login
              </Link>
            </p>
          </div>
        </motion.div>
      </div>
    </div>
  );
};
