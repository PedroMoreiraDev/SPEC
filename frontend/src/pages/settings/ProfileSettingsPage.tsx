import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../../api/client';
import { useAuthStore } from '../../store/authStore';
import { CinemaReveal } from '../../components/cinema/MotionPrimitives';
import {
  User,
  Shield,
  Download,
  Trash2,
  CheckCircle2,
  AlertCircle,
  KeyRound,
  BookOpen,
  Flame,
  GitBranch,
  FileText,
  Loader2,
} from 'lucide-react';

interface AccountProfile {
  id: string;
  email: string;
  fullName: string;
  role: string;
  currentCefrLevel: string | null;
  dailyGoalMinutes: number;
  todayStudiedMinutes: number;
  currentStreakDays: number;
  longestStreakDays: number;
  completedLessonsCount: number;
  srsCardsCount: number;
  unlockedEndingsCount: number;
  createdAt?: string;
}

export const ProfileSettingsPage: React.FC = () => {
  const { updateUserProfile, clearSession } = useAuthStore();
  const navigate = useNavigate();

  const [profile, setProfile] = useState<AccountProfile | null>(null);
  const [loading, setLoading] = useState(true);

  // Formulário de perfil
  const [fullName, setFullName] = useState('');
  const [dailyGoalMinutes, setDailyGoalMinutes] = useState(30);
  const [savingProfile, setSavingProfile] = useState(false);
  const [profileMsg, setProfileMsg] = useState<{ type: 'ok' | 'err'; text: string } | null>(null);

  // Formulário de senha
  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmNewPassword, setConfirmNewPassword] = useState('');
  const [savingPassword, setSavingPassword] = useState(false);
  const [passwordMsg, setPasswordMsg] = useState<{ type: 'ok' | 'err'; text: string } | null>(null);

  // LGPD Export & Exclusão
  const [exportingData, setExportingData] = useState(false);
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
  const [deletePassword, setDeletePassword] = useState('');
  const [deletingAccount, setDeletingAccount] = useState(false);
  const [deleteError, setDeleteError] = useState<string | null>(null);

  useEffect(() => {
    api.get<AccountProfile>('/account/profile')
      .then((data) => {
        setProfile(data);
        setFullName(data.fullName || '');
        setDailyGoalMinutes(data.dailyGoalMinutes || 30);
      })
      .catch((err) => {
        setProfileMsg({ type: 'err', text: err?.message || 'Erro ao carregar dados do perfil.' });
      })
      .finally(() => setLoading(false));
  }, []);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setProfileMsg(null);
    setSavingProfile(true);
    try {
      const updated = await api.patch<AccountProfile>('/account/profile', {
        fullName: fullName.trim(),
        dailyGoalMinutes: Number(dailyGoalMinutes),
      });
      setProfile(updated);
      updateUserProfile({ fullName: updated.fullName, dailyGoalMinutes: updated.dailyGoalMinutes });
      setProfileMsg({ type: 'ok', text: 'Dados do perfil salvos com sucesso.' });
    } catch (err: any) {
      setProfileMsg({ type: 'err', text: err?.message || 'Não foi possível salvar o perfil.' });
    } finally {
      setSavingProfile(false);
    }
  };

  const handleChangePassword = async (e: React.FormEvent) => {
    e.preventDefault();
    setPasswordMsg(null);

    if (newPassword.length < 8) {
      setPasswordMsg({ type: 'err', text: 'A nova senha deve ter pelo menos 8 caracteres.' });
      return;
    }
    if (newPassword !== confirmNewPassword) {
      setPasswordMsg({ type: 'err', text: 'A confirmação da nova senha não confere.' });
      return;
    }

    setSavingPassword(true);
    try {
      const res = await api.post<{ message: string }>('/account/change-password', {
        currentPassword,
        newPassword,
      });
      setCurrentPassword('');
      setNewPassword('');
      setConfirmNewPassword('');
      setPasswordMsg({ type: 'ok', text: res.message || 'Senha atualizada com sucesso.' });
    } catch (err: any) {
      setPasswordMsg({ type: 'err', text: err?.message || 'Erro ao alterar a senha.' });
    } finally {
      setSavingPassword(false);
    }
  };

  const handleExportLgpdData = async () => {
    setExportingData(true);
    try {
      const data = await api.get<Record<string, any>>('/account/export');
      const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = 'spec-lgpd-dados-pessoais.json';
      document.body.appendChild(link);
      link.click();
      link.remove();
      URL.revokeObjectURL(url);
    } catch (err: any) {
      setProfileMsg({ type: 'err', text: err?.message || 'Falha ao exportar seus dados.' });
    } finally {
      setExportingData(false);
    }
  };

  const handleDeleteAccount = async (e: React.FormEvent) => {
    e.preventDefault();
    setDeleteError(null);
    setDeletingAccount(true);
    try {
      await api.delete('/account', { currentPassword: deletePassword });
      clearSession();
      navigate('/');
    } catch (err: any) {
      setDeleteError(err?.message || 'Senha incorreta ou falha ao excluir a conta.');
    } finally {
      setDeletingAccount(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-[60vh] flex flex-col items-center justify-center gap-3">
        <Loader2 className="h-7 w-7 animate-spin text-[#E5A93C]" />
        <p className="text-xs font-mono text-[#4D5F57] dark:text-[#9FB0A8]">Carregando configurações da conta...</p>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-5xl px-4 py-7 sm:px-6 lg:px-8 space-y-8">
      {/* Header */}
      <div className="border-b border-[#DFD9CC] dark:border-white/[0.08] pb-6 flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div className="space-y-2">
          <div className="inline-flex items-center gap-2 text-[11px] font-mono font-bold uppercase tracking-widest text-[#B87F1E] dark:text-[#E5A93C]">
            <Shield className="h-4 w-4" />
            <span>Conta, Segurança & Conformidade LGPD</span>
          </div>
          <h1 className="text-3xl font-serif font-bold tracking-tight">
            Perfil & <span className="italic text-[#1C4F3C] dark:text-[#E5A93C]">Privacidade</span>
          </h1>
          <p className="text-sm text-[#4D5F57] dark:text-[#9FB0A8]">
            Gerencie seus dados pessoais, meta diária de imersão, credenciais de acesso e direitos previstos na LGPD.
          </p>
        </div>

        {profile && (
          <div className="noir-glass px-4 py-2.5 rounded-2xl text-xs font-mono flex items-center gap-3">
            <span className="text-[#4D5F57] dark:text-[#9FB0A8]">{profile.email}</span>
            <span className="px-2 py-0.5 rounded-md bg-[#E5A93C]/15 text-[#B87F1E] dark:text-[#E5A93C] font-bold">
              CEFR {profile.currentCefrLevel || 'A1'}
            </span>
          </div>
        )}
      </div>

      {/* Métricas Reais da Conta */}
      {profile && (
        <CinemaReveal>
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3.5">
            <div className="noir-glass rounded-2xl p-4 space-y-1">
              <span className="text-[11px] font-mono text-[#4D5F57] dark:text-[#9FB0A8] flex items-center gap-1.5">
                <Flame className="h-3.5 w-3.5 text-[#E5A93C]" /> Sequência Atual
              </span>
              <strong className="text-2xl font-mono block">{profile.currentStreakDays}d</strong>
              <span className="text-[11px] text-[#4D5F57] dark:text-[#9FB0A8]">Recorde: {profile.longestStreakDays}d</span>
            </div>
            <div className="noir-glass rounded-2xl p-4 space-y-1">
              <span className="text-[11px] font-mono text-[#4D5F57] dark:text-[#9FB0A8] flex items-center gap-1.5">
                <BookOpen className="h-3.5 w-3.5 text-[#49B58C]" /> Lições Concluídas
              </span>
              <strong className="text-2xl font-mono block">{profile.completedLessonsCount}</strong>
              <span className="text-[11px] text-[#4D5F57] dark:text-[#9FB0A8]">Auditadas no LIE</span>
            </div>
            <div className="noir-glass rounded-2xl p-4 space-y-1">
              <span className="text-[11px] font-mono text-[#4D5F57] dark:text-[#9FB0A8] flex items-center gap-1.5">
                <FileText className="h-3.5 w-3.5 text-[#E5A93C]" /> Deck FSRS v4
              </span>
              <strong className="text-2xl font-mono block">{profile.srsCardsCount}</strong>
              <span className="text-[11px] text-[#4D5F57] dark:text-[#9FB0A8]">Chunks salvos</span>
            </div>
            <div className="noir-glass rounded-2xl p-4 space-y-1">
              <span className="text-[11px] font-mono text-[#4D5F57] dark:text-[#9FB0A8] flex items-center gap-1.5">
                <GitBranch className="h-3.5 w-3.5 text-[#49B58C]" /> Finais Adventures
              </span>
              <strong className="text-2xl font-mono block">{profile.unlockedEndingsCount}</strong>
              <span className="text-[11px] text-[#4D5F57] dark:text-[#9FB0A8]">Desbloqueados</span>
            </div>
          </div>
        </CinemaReveal>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Card 1: Dados do Perfil */}
        <CinemaReveal delay={0.05}>
          <form onSubmit={handleSaveProfile} className="noir-glass rounded-3xl p-6 sm:p-7 space-y-5 h-full flex flex-col justify-between">
            <div className="space-y-4">
              <div className="flex items-center gap-2.5 border-b border-[#DFD9CC]/70 dark:border-white/[0.08] pb-3">
                <User className="h-5 w-5 text-[#E5A93C]" />
                <h2 className="text-lg font-serif font-bold">Dados Pessoais & Meta</h2>
              </div>

              {profileMsg && (
                <div
                  className={`flex items-center gap-2 p-3 rounded-xl text-xs border ${
                    profileMsg.type === 'ok'
                      ? 'bg-[#379472]/15 border-[#379472]/35 text-[#1C4F3C] dark:text-[#49B58C]'
                      : 'bg-[#E05252]/12 border-[#E05252]/35 text-[#E05252]'
                  }`}
                >
                  {profileMsg.type === 'ok' ? <CheckCircle2 className="h-4 w-4 shrink-0" /> : <AlertCircle className="h-4 w-4 shrink-0" />}
                  <span>{profileMsg.text}</span>
                </div>
              )}

              <div>
                <label className="block text-[11px] font-mono font-semibold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] mb-1.5">
                  Nome Completo
                </label>
                <input
                  type="text"
                  required
                  minLength={2}
                  maxLength={150}
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  className="w-full px-3.5 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/70 dark:bg-[#09120E]/80 text-sm focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none"
                />
              </div>

              <div>
                <label className="block text-[11px] font-mono font-semibold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] mb-1.5">
                  Meta Diária de Imersão (minutos)
                </label>
                <input
                  type="number"
                  required
                  min={5}
                  max={240}
                  value={dailyGoalMinutes}
                  onChange={(e) => setDailyGoalMinutes(Number(e.target.value))}
                  className="w-full px-3.5 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/70 dark:bg-[#09120E]/80 text-sm font-mono focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none"
                />
                <p className="text-[11px] text-[#4D5F57] dark:text-[#9FB0A8] mt-1">
                  Recomendado: entre 15 e 45 minutos por dia para retenção sustentável.
                </p>
              </div>
            </div>

            <button
              type="submit"
              disabled={savingProfile}
              className="w-full py-2.5 rounded-xl bg-[#E5A93C] hover:bg-[#F0BA54] text-[#070E0B] text-xs font-bold disabled:opacity-50 transition-colors cursor-pointer"
            >
              {savingProfile ? 'Salvando...' : 'Salvar Alterações do Perfil'}
            </button>
          </form>
        </CinemaReveal>

        {/* Card 2: Alteração de Senha */}
        <CinemaReveal delay={0.1}>
          <form onSubmit={handleChangePassword} className="noir-glass rounded-3xl p-6 sm:p-7 space-y-5 h-full flex flex-col justify-between">
            <div className="space-y-4">
              <div className="flex items-center gap-2.5 border-b border-[#DFD9CC]/70 dark:border-white/[0.08] pb-3">
                <KeyRound className="h-5 w-5 text-[#49B58C]" />
                <h2 className="text-lg font-serif font-bold">Alterar Senha</h2>
              </div>

              {passwordMsg && (
                <div
                  className={`flex items-center gap-2 p-3 rounded-xl text-xs border ${
                    passwordMsg.type === 'ok'
                      ? 'bg-[#379472]/15 border-[#379472]/35 text-[#1C4F3C] dark:text-[#49B58C]'
                      : 'bg-[#E05252]/12 border-[#E05252]/35 text-[#E05252]'
                  }`}
                >
                  {passwordMsg.type === 'ok' ? <CheckCircle2 className="h-4 w-4 shrink-0" /> : <AlertCircle className="h-4 w-4 shrink-0" />}
                  <span>{passwordMsg.text}</span>
                </div>
              )}

              <div>
                <label className="block text-[11px] font-mono font-semibold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] mb-1.5">
                  Senha Atual
                </label>
                <input
                  type="password"
                  required
                  value={currentPassword}
                  onChange={(e) => setCurrentPassword(e.target.value)}
                  placeholder="••••••••"
                  className="w-full px-3.5 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/70 dark:bg-[#09120E]/80 text-sm focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none"
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label className="block text-[11px] font-mono font-semibold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] mb-1.5">
                    Nova Senha
                  </label>
                  <input
                    type="password"
                    required
                    minLength={8}
                    value={newPassword}
                    onChange={(e) => setNewPassword(e.target.value)}
                    placeholder="mín. 8 caracteres"
                    className="w-full px-3.5 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/70 dark:bg-[#09120E]/80 text-sm focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none"
                  />
                </div>
                <div>
                  <label className="block text-[11px] font-mono font-semibold uppercase tracking-wider text-[#4D5F57] dark:text-[#9FB0A8] mb-1.5">
                    Confirmar Nova Senha
                  </label>
                  <input
                    type="password"
                    required
                    minLength={8}
                    value={confirmNewPassword}
                    onChange={(e) => setConfirmNewPassword(e.target.value)}
                    placeholder="repita a nova senha"
                    className="w-full px-3.5 py-2.5 rounded-xl border border-[#DFD9CC] dark:border-white/10 bg-white/70 dark:bg-[#09120E]/80 text-sm focus:border-[#E5A93C] focus:ring-1 focus:ring-[#E5A93C] outline-none"
                  />
                </div>
              </div>
            </div>

            <button
              type="submit"
              disabled={savingPassword}
              className="w-full py-2.5 rounded-xl bg-[#1C4F3C] hover:bg-[#245A46] text-white text-xs font-bold disabled:opacity-50 transition-colors cursor-pointer"
            >
              {savingPassword ? 'Atualizando...' : 'Atualizar Senha de Acesso'}
            </button>
          </form>
        </CinemaReveal>
      </div>

      {/* Seção LGPD: Portabilidade e Eliminação de Dados */}
      <CinemaReveal delay={0.15}>
        <div className="noir-glass rounded-3xl p-6 sm:p-8 space-y-6">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 border-b border-[#DFD9CC]/70 dark:border-white/[0.08] pb-4">
            <div>
              <h2 className="text-lg font-serif font-bold">Privacidade & Direitos do Titular (LGPD)</h2>
              <p className="text-xs text-[#4D5F57] dark:text-[#9FB0A8] mt-0.5">
                Lei Geral de Proteção de Dados (Lei nº 13.709/2018) — seus dados acadêmicos pertencem a você.
              </p>
            </div>
            <div className="flex items-center gap-3 text-xs font-mono">
              <Link to="/privacidade" className="text-[#B87F1E] dark:text-[#E5A93C] hover:underline">
                Política de Privacidade
              </Link>
              <span className="opacity-40">•</span>
              <Link to="/termos" className="text-[#B87F1E] dark:text-[#E5A93C] hover:underline">
                Termos de Uso
              </Link>
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="p-5 rounded-2xl bg-[#F6F3EC] dark:bg-[#0B1612] border border-[#DFD9CC] dark:border-white/[0.08] flex flex-col justify-between gap-4">
              <div className="space-y-1">
                <h3 className="text-sm font-bold">Exportar Meus Dados (Portabilidade)</h3>
                <p className="text-xs text-[#4D5F57] dark:text-[#9FB0A8] leading-relaxed">
                  Baixe uma cópia estruturada em JSON contendo seu perfil, lições concluídas, deck FSRS v4 e finais desbloqueados.
                </p>
              </div>
              <button
                type="button"
                onClick={handleExportLgpdData}
                disabled={exportingData}
                className="self-start inline-flex items-center gap-2 px-4 py-2 rounded-xl border border-[#E5A93C]/40 bg-[#E5A93C]/10 hover:bg-[#E5A93C]/20 text-[#B87F1E] dark:text-[#E5A93C] text-xs font-bold transition-colors cursor-pointer"
              >
                <Download className="h-3.5 w-3.5" />
                <span>{exportingData ? 'Gerando JSON...' : 'Baixar Meus Dados (JSON)'}</span>
              </button>
            </div>

            <div className="p-5 rounded-2xl bg-[#E05252]/5 border border-[#E05252]/30 flex flex-col justify-between gap-4">
              <div className="space-y-1">
                <h3 className="text-sm font-bold text-[#E05252]">Excluir Conta Permanentemente</h3>
                <p className="text-xs text-[#4D5F57] dark:text-[#9FB0A8] leading-relaxed">
                  Remove definitivamente sua conta, histórico de lições, deck FSRS e sessões. Esta ação não pode ser desfeita.
                </p>
              </div>

              {!showDeleteConfirm ? (
                <button
                  type="button"
                  onClick={() => setShowDeleteConfirm(true)}
                  className="self-start inline-flex items-center gap-2 px-4 py-2 rounded-xl border border-[#E05252]/40 text-[#E05252] hover:bg-[#E05252]/10 text-xs font-bold transition-colors cursor-pointer"
                >
                  <Trash2 className="h-3.5 w-3.5" />
                  <span>Solicitar Exclusão da Conta</span>
                </button>
              ) : (
                <form onSubmit={handleDeleteAccount} className="space-y-3 pt-1">
                  {deleteError && (
                    <p className="text-xs text-[#E05252] font-medium">{deleteError}</p>
                  )}
                  <input
                    type="password"
                    required
                    value={deletePassword}
                    onChange={(e) => setDeletePassword(e.target.value)}
                    placeholder="Digite sua senha atual para confirmar"
                    className="w-full px-3 py-2 rounded-xl border border-[#E05252]/40 bg-white dark:bg-[#09120E] text-xs outline-none"
                  />
                  <div className="flex items-center gap-2">
                    <button
                      type="submit"
                      disabled={deletingAccount}
                      className="px-4 py-2 rounded-xl bg-[#E05252] hover:bg-red-600 text-white text-xs font-bold disabled:opacity-50 cursor-pointer"
                    >
                      {deletingAccount ? 'Excluindo...' : 'Confirmar Exclusão Definitiva'}
                    </button>
                    <button
                      type="button"
                      onClick={() => {
                        setShowDeleteConfirm(false);
                        setDeletePassword('');
                        setDeleteError(null);
                      }}
                      className="px-3 py-2 rounded-xl text-xs text-[#4D5F57] dark:text-[#9FB0A8] hover:underline cursor-pointer"
                    >
                      Cancelar
                    </button>
                  </div>
                </form>
              )}
            </div>
          </div>
        </div>
      </CinemaReveal>
    </div>
  );
};
