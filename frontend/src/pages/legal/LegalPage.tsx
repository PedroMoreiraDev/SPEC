import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, ShieldCheck, FileText } from 'lucide-react';
import { SpecLogo } from '../../components/brand/SpecLogo';

interface LegalPageProps {
  mode: 'privacy' | 'terms';
}

export const LegalPage: React.FC<LegalPageProps> = ({ mode }) => {
  const isPrivacy = mode === 'privacy';

  return (
    <div className="min-h-[100dvh] bg-[#F6F3EC] dark:bg-[#070E0B] text-[#14251E] dark:text-[#F4F5F0] py-10 px-4 sm:px-6">
      <div className="mx-auto max-w-3xl space-y-8">
        <div className="flex items-center justify-between border-b border-[#DFD9CC] dark:border-white/[0.08] pb-5">
          <Link
            to="/"
            className="inline-flex items-center gap-2 px-3 py-1.5 rounded-xl noir-glass text-xs font-semibold text-[#4D5F57] dark:text-[#9FB0A8] hover:text-[#14251E] dark:hover:text-[#F4F5F0]"
          >
            <ArrowLeft className="h-3.5 w-3.5" />
            Voltar ao Início
          </Link>
          <SpecLogo size={32} showText={true} />
        </div>

        <article className="noir-glass rounded-3xl p-7 sm:p-10 space-y-6 leading-relaxed">
          <div className="space-y-2 border-b border-[#DFD9CC]/70 dark:border-white/[0.08] pb-5">
            <span className="inline-flex items-center gap-1.5 text-[11px] font-mono font-bold uppercase tracking-widest text-[#B87F1E] dark:text-[#E5A93C]">
              {isPrivacy ? <ShieldCheck className="h-4 w-4" /> : <FileText className="h-4 w-4" />}
              {isPrivacy ? 'Conformidade LGPD (Lei nº 13.709/2018)' : 'Condições de Utilização'}
            </span>
            <h1 className="text-3xl font-serif font-bold">
              {isPrivacy ? 'Política de Privacidade — SPEC' : 'Termos de Uso — SPEC'}
            </h1>
            <p className="text-xs font-mono text-[#4D5F57] dark:text-[#9FB0A8]">
              Última atualização: Dezembro de 2026
            </p>
          </div>

          {isPrivacy ? (
            <div className="space-y-5 text-sm text-[#394A43] dark:text-[#C4D1CB]">
              <section className="space-y-2">
                <h2 className="text-base font-serif font-bold text-[#14251E] dark:text-[#F4F5F0]">
                  1. Dados Coletados e Finalidade Pedagógica
                </h2>
                <p>
                  A plataforma SPEC coleta exclusivamente os dados necessários para autenticar sua conta e conduzir seu plano adaptativo de aprendizagem: nome completo, e-mail, nível CEFR, respostas de exercícios, flashcards FSRS v4, progresso em histórias interativas e gravações de áudio enviadas voluntariamente nas sessões de conversação.
                </p>
              </section>

              <section className="space-y-2">
                <h2 className="text-base font-serif font-bold text-[#14251E] dark:text-[#F4F5F0]">
                  2. Segurança, Autenticação e Provedores de IA
                </h2>
                <p>
                  Senhas são armazenadas exclusivamente com hash criptográfico BCrypt (custo 12) e tokens de sessão utilizam cookies <code>HttpOnly</code> com rotação e revogação persistente. Interações de texto ou voz enviadas ao Professor IA são processadas pelo backend seguro utilizando a API Google Gemini, sem jamais expor credenciais no navegador.
                </p>
              </section>

              <section className="space-y-2">
                <h2 className="text-base font-serif font-bold text-[#14251E] dark:text-[#F4F5F0]">
                  3. Seus Direitos sob a LGPD (Art. 18)
                </h2>
                <p>
                  A qualquer momento você pode acessar, corrigir, exportar em formato JSON estruturado ou excluir definitivamente sua conta e todos os seus dados pessoais diretamente na tela de{' '}
                  <Link to="/settings" className="text-[#B87F1E] dark:text-[#E5A93C] underline font-semibold">
                    Perfil & Privacidade
                  </Link>.
                </p>
              </section>
            </div>
          ) : (
            <div className="space-y-5 text-sm text-[#394A43] dark:text-[#C4D1CB]">
              <section className="space-y-2">
                <h2 className="text-base font-serif font-bold text-[#14251E] dark:text-[#F4F5F0]">
                  1. Escopo da Plataforma
                </h2>
                <p>
                  A SPEC oferece lições estruturadas alinhadas ao quadro CEFR (A1–B2), repetição espaçada FSRS v4, narrativas interativas e conversação assistida por inteligência artificial para aquisição natural da língua inglesa.
                </p>
              </section>

              <section className="space-y-2">
                <h2 className="text-base font-serif font-bold text-[#14251E] dark:text-[#F4F5F0]">
                  2. Responsabilidades da Conta
                </h2>
                <p>
                  O estudante compromete-se a manter suas credenciais confidenciais e a utilizar os recursos de áudio e tutoria de forma lícita e pessoal, respeitando a integridade técnica da plataforma.
                </p>
              </section>

              <section className="space-y-2">
                <h2 className="text-base font-serif font-bold text-[#14251E] dark:text-[#F4F5F0]">
                  3. Propriedade Intelectual & Encerramento
                </h2>
                <p>
                  O conteúdo curricular, ilustrações originais e o motor pedagógico pertencem à plataforma SPEC. Você pode encerrar sua conta a qualquer momento em{' '}
                  <Link to="/settings" className="text-[#B87F1E] dark:text-[#E5A93C] underline font-semibold">
                    Perfil & Privacidade
                  </Link>.
                </p>
              </section>
            </div>
          )}
        </article>
      </div>
    </div>
  );
};
