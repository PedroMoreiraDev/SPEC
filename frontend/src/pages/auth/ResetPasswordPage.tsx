import React, { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { motion } from 'motion/react';
import { api } from '../../api/client';
import { ArrowLeft, Lock, KeyRound, CheckCircle2, AlertCircle, ArrowRight } from 'lucide-react';
import { SpecLogo } from '../../components/brand/SpecLogo';

export const ResetPasswordPage: React.FC = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  const [token, setToken] = useState(searchParams.get('token') || '');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [done, setDone] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (newPassword.length < 8) {
      setError('A nova senha precisa ter no mínimo 8 caracteres.');
      return;
    }
    if (newPassword !== confirmPassword) {
      setError('As senhas digitadas não conferem.');
      return;
    }

    setIsLoading(true);
    try {
      await api.post('/auth/reset-password', { token: token.trim(), newPassword });
      setDone(true);
    } catch (err: any) {
      setError(err.message || 'Token inválido ou expirado. Solicite um novo link de recuperação.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-[100dvh] flex flex-col items-center justify-center p-6 bg-[#F6F3EC] dark:bg-[#070E0B] text-[#14251E] dark:text-[#F4F5F0]">
      <div className="w-full max-w-md space-y-6">
        <div className="flex items-center justify-between">
          <Link
            to="/login"
            className="inline-flex items-center gap-2 px-3 py-1.5 rounded-xl noir-glass text-xs font-semibold text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-[#F4F5F0]"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            Voltar ao Login
          </Link>
          <SpecLogo size={32} showText={true} />
        </div>

        <motion.div
          initial={{ opacity: 0, y: 14 }}
          animate={{ opacity: 1, y: 0 }}
          className="noir-glass rounded-3xl p-8 space-y-6"
        >
          <div className="space-y-2">
            <span className="inline-flex items-center gap-1.5 text-[11px] font-mono font-bold uppercase tracking-widest text-[#B87F1E] dark:text-[#E5A93C]">
              <KeyRound className="h-3.5 w-3.5" />
              Nova Credencial
            </span>
            <h1 className="text-2xl sm:text-3xl font-serif font-bold">Definir nova senha</h1>
            <p className="text-sm text-[#4D5F57] dark:text-[#9FB0A8]">
              Todas as sessões anteriores serão encerradas automaticamente por segurança.
            </p>
          </div>

          {error && (
            <div className="flex items-center gap-2.5 p-3.5 rounded-xl bg-[#E05252]/12 border border-[#E05252]/35 text-xs text-[#E05252]">
              <AlertCircle className="h-4 w-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          {done ? (
            <div className="space-y-4">
              <div className="flex items-start gap-2.5 p-4 rounded-2xl bg-[#379472]/15 border border-[#379472]/35 text-xs text-[#1C4F3C] dark:text-[#49B58C]">
                <CheckCircle2 className="h-4 w-4 shrink-0 mt-0.5" />
                <span>Sua senha foi redefinida com sucesso!</span>
              </div>
              <button
                type="button"
                onClick={() => navigate('/login')}
                className="w-full flex items-center justify-center gap-2 py-3 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-sm font-bold cursor-pointer"
              >
                <span>Ir para o Login</span>
                <ArrowRight className="h-4 w-4" />
              </button>
            </div>
          ) : (
            <form onSubmit={handleSubmit} className="space-y-4">
              <div>
                <label className="block text-[11px] font-mono font-semibold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] mb-1.5">
                  Token de Recuperação
                </label>
                <input
                  type="text"
                  required
                  value={token}
                  onChange={(e) => setToken(e.target.value)}
                  placeholder="Cole o token recebido"
                  className="w-full px-3.5 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/70 dark:bg-[#09120E]/80 text-xs font-mono focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none"
                />
              </div>

              <div>
                <label className="block text-[11px] font-mono font-semibold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] mb-1.5">
                  Nova Senha (mín. 8 caracteres)
                </label>
                <div className="relative">
                  <Lock className="absolute left-3.5 top-3.5 h-4 w-4 text-[#778880]" />
                  <input
                    type="password"
                    required
                    minLength={8}
                    value={newPassword}
                    onChange={(e) => setNewPassword(e.target.value)}
                    placeholder="••••••••"
                    className="w-full pl-10 pr-4 py-3 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/70 dark:bg-[#09120E]/80 text-sm focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none"
                  />
                </div>
              </div>

              <div>
                <label className="block text-[11px] font-mono font-semibold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] mb-1.5">
                  Confirmar Nova Senha
                </label>
                <div className="relative">
                  <Lock className="absolute left-3.5 top-3.5 h-4 w-4 text-[#778880]" />
                  <input
                    type="password"
                    required
                    minLength={8}
                    value={confirmPassword}
                    onChange={(e) => setConfirmPassword(e.target.value)}
                    placeholder="••••••••"
                    className="w-full pl-10 pr-4 py-3 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/70 dark:bg-[#09120E]/80 text-sm focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none"
                  />
                </div>
              </div>

              <button
                type="submit"
                disabled={isLoading}
                className="w-full flex items-center justify-center gap-2 py-3 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-sm font-bold disabled:opacity-50 transition-colors cursor-pointer"
              >
                <span>{isLoading ? 'Salvando...' : 'Atualizar Senha'}</span>
                <ArrowRight className="h-4 w-4" />
              </button>
            </form>
          )}
        </motion.div>
      </div>
    </div>
  );
};
