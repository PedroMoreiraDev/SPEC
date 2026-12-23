import React, { Suspense, lazy, useEffect } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuthStore } from './store/authStore';
import { AppLayout } from './components/layout/AppLayout';
import { GlobalTextSelectionTranslator } from './components/common/GlobalTextSelectionTranslator';
import { CinemaBackdrop } from './components/cinema/MotionPrimitives';

// Lazy-loading por rota (Code-Splitting para carregamento ultrarrápido)
const LandingPage = lazy(() => import('./pages/landing/LandingPage').then(m => ({ default: m.LandingPage })));
const LoginPage = lazy(() => import('./pages/auth/LoginPage').then(m => ({ default: m.LoginPage })));
const RegisterPage = lazy(() => import('./pages/auth/RegisterPage').then(m => ({ default: m.RegisterPage })));
const ForgotPasswordPage = lazy(() => import('./pages/auth/ForgotPasswordPage').then(m => ({ default: m.ForgotPasswordPage })));
const ResetPasswordPage = lazy(() => import('./pages/auth/ResetPasswordPage').then(m => ({ default: m.ResetPasswordPage })));
const DiagnosticPage = lazy(() => import('./pages/diagnostic/DiagnosticPage').then(m => ({ default: m.DiagnosticPage })));
const DashboardPage = lazy(() => import('./pages/dashboard/DashboardPage').then(m => ({ default: m.DashboardPage })));
const ExplorePage = lazy(() => import('./pages/explore/ExplorePage').then(m => ({ default: m.ExplorePage })));
const LessonCatalogPage = lazy(() => import('./pages/lessons/LessonCatalogPage').then(m => ({ default: m.LessonCatalogPage })));
const LessonPlayerPage = lazy(() => import('./pages/lessons/LessonPlayerPage').then(m => ({ default: m.LessonPlayerPage })));
const SrsReviewPage = lazy(() => import('./pages/vocabulary/SrsReviewPage').then(m => ({ default: m.SrsReviewPage })));
const AiTutorRoomPage = lazy(() => import('./pages/tutor/AiTutorRoomPage').then(m => ({ default: m.AiTutorRoomPage })));
const MyMistakesPage = lazy(() => import('./pages/mistakes/MyMistakesPage').then(m => ({ default: m.MyMistakesPage })));
const MyProgressPage = lazy(() => import('./pages/progress/MyProgressPage').then(m => ({ default: m.MyProgressPage })));
const ListeningLabPage = lazy(() => import('./pages/listening/ListeningLabPage').then(m => ({ default: m.ListeningLabPage })));
const SpeakingStudioPage = lazy(() => import('./pages/speaking/SpeakingStudioPage').then(m => ({ default: m.SpeakingStudioPage })));
const ThinkInEnglishPage = lazy(() => import('./pages/thinking/ThinkInEnglishPage').then(m => ({ default: m.ThinkInEnglishPage })));
const AdventurePage = lazy(() => import('./pages/adventure/AdventurePage').then(m => ({ default: m.AdventurePage })));
const WritingStudioPage = lazy(() => import('./pages/writing/WritingStudioPage').then(m => ({ default: m.WritingStudioPage })));
const MilestoneAssessmentsPage = lazy(() => import('./pages/assessments/MilestoneAssessmentsPage').then(m => ({ default: m.MilestoneAssessmentsPage })));
const ProfileSettingsPage = lazy(() => import('./pages/settings/ProfileSettingsPage').then(m => ({ default: m.ProfileSettingsPage })));
const LegalPage = lazy(() => import('./pages/legal/LegalPage').then(m => ({ default: m.LegalPage })));
const NotFoundPage = lazy(() => import('./pages/error/NotFoundPage').then(m => ({ default: m.NotFoundPage })));

const RouteFallback: React.FC = () => (
  <div className="min-h-[60dvh] flex flex-col items-center justify-center gap-3">
    <div className="h-7 w-7 rounded-full border-2 border-[#E5A93C] border-t-transparent animate-spin" />
    <span className="text-[11px] font-mono uppercase tracking-widest text-[#4D5F57] dark:text-[#9FB0A8]">
      Carregando módulo...
    </span>
  </div>
);

const ProtectedRoute: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { isAuthenticated, sessionChecked } = useAuthStore();

  if (!sessionChecked) {
    return (
      <div className="min-h-[100dvh] flex flex-col items-center justify-center gap-3 bg-[#F6F3EC] dark:bg-[#070E0B]">
        <div className="h-7 w-7 rounded-full border-2 border-[#E5A93C] border-t-transparent animate-spin" />
        <span className="text-[11px] font-mono uppercase tracking-widest text-[#4D5F57] dark:text-[#9FB0A8]">
          Restaurando sessão segura...
        </span>
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }
  return <>{children}</>;
};

export const App: React.FC = () => {
  const { bootstrapSession } = useAuthStore();

  // Restaura o access token em memória silenciosamente a partir do cookie HttpOnly
  useEffect(() => {
    bootstrapSession();
  }, [bootstrapSession]);

  return (
    <>
      <CinemaBackdrop />
      <GlobalTextSelectionTranslator />
      <Suspense fallback={<RouteFallback />}>
        <Routes>
          {/* Rota Pública Principal: Landing Page Canônica */}
          <Route path="/" element={<LandingPage />} />

          {/* Rotas Públicas de Autenticação e Conformidade Legal */}
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/forgot-password" element={<ForgotPasswordPage />} />
          <Route path="/reset-password" element={<ResetPasswordPage />} />
          <Route path="/privacidade" element={<LegalPage mode="privacy" />} />
          <Route path="/termos" element={<LegalPage mode="terms" />} />

          {/* Rotas Protegidas dentro do AppLayout */}
          <Route
            element={
              <ProtectedRoute>
                <AppLayout />
              </ProtectedRoute>
            }
          >
            <Route path="/dashboard" element={<DashboardPage />} />
            <Route path="/explore" element={<ExplorePage />} />
            <Route path="/progress" element={<MyProgressPage />} />
            <Route path="/listening" element={<ListeningLabPage />} />
            <Route path="/speaking" element={<SpeakingStudioPage />} />
            <Route path="/think-in-english" element={<ThinkInEnglishPage />} />
            <Route path="/adventures" element={<AdventurePage />} />
            <Route path="/writing" element={<WritingStudioPage />} />
            <Route path="/assessments" element={<MilestoneAssessmentsPage />} />
            <Route path="/lessons" element={<LessonCatalogPage />} />
            <Route path="/mistakes" element={<MyMistakesPage />} />
            <Route path="/settings" element={<ProfileSettingsPage />} />
          </Route>

          {/* Telas em Zen Mode (sem layout global para foco total) */}
          <Route
            path="/diagnostic"
            element={
              <ProtectedRoute>
                <DiagnosticPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/lessons/:id"
            element={
              <ProtectedRoute>
                <LessonPlayerPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/vocabulary"
            element={
              <ProtectedRoute>
                <SrsReviewPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/tutor"
            element={
              <ProtectedRoute>
                <AiTutorRoomPage />
              </ProtectedRoute>
            }
          />

          {/* Página 404 Editorial Noir */}
          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </Suspense>
    </>
  );
};
