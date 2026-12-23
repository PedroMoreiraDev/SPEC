# Guia de Deploy Gratuito e Seguro em Produção — Plataforma SPEC
## Arquitetura: Neon (PostgreSQL 16) + Render (Backend Java 21) + Vercel (Frontend React 19)

> **Custo total:** R\$ 0,00 / mês (sem cartão de crédito obrigatório).  
> **Segurança:** Zero segredos versionados no Git, fail-fast de `JWT_SECRET_KEY`, cookie `HttpOnly` no mesmo domínio via proxy Vercel, Swagger/Actuator blindados e endpoints de IA protegidos por autenticação JWT.

---

## Passo 0 — Conferir Segurança Antes de Enviar ao GitHub

1. Crie um repositório **Privado** no GitHub (ex.: `spec-platform`).
2. Antes do primeiro commit, confira que nenhum arquivo `.env`, banco local (`data/`, `*.mv.db`) ou chave de API está incluído:
   ```powershell
   git init
   git status
   ```
   O arquivo `.gitignore` já bloqueia automaticamente `.env`, `.env.*`, `data/`, `backend/data/`, `*.mv.db`, `*.key`, `*.pem` e `tts-cache/`.
3. Faça o push inicial:
   ```powershell
   git add .
   git commit -m "chore: prepare hardened free-tier production deployment"
   git branch -M main
   git remote add origin https://github.com/SEU-USUARIO/spec-platform.git
   git push -u origin main
   ```

---

## Passo 1 — Criar o Banco PostgreSQL 16 Gratuito no Neon.tech

1. Acesse [neon.tech](https://neon.tech) e crie uma conta gratuita.
2. Clique em **New Project**:
   - Nome: `spec-prod`
   - PostgreSQL Version: **16**
   - Region: escolha a mais próxima (ex.: `US East` ou `São Paulo` se disponível).
3. Na tela **Connection Details**, copie:
   - **Host** (ex.: `ep-xxxx-pooler.us-east-2.aws.neon.tech`)
   - **Database name** (ex.: `neondb`)
   - **Role / Username** (ex.: `neondb_owner`)
   - **Password**
4. Monte a URL JDBC que será colada no Render:
   ```text
   jdbc:postgresql://SEU-HOST-NEON/neondb?sslmode=require
   ```
   > As migrations Flyway (`V1` a `V13`) e o currículo oficial (20 lições A1–B2 + 20 histórias em 5 atos) serão criados automaticamente na primeira inicialização do backend!

---

## Passo 2 — Gerar uma Chave `JWT_SECRET_KEY` Forte (256+ bits)

**Nunca reutilize a chave de desenvolvimento.** O `JwtService` recusa iniciar em `prod` se detectar a chave padrão de desenvolvimento ou uma chave menor que 32 bytes.

Execute no PowerShell local para gerar uma chave criptográfica aleatória de 64 bytes (512 bits):
```powershell
[Convert]::ToBase64String((1..64 | ForEach-Object { Get-Random -Maximum 256 }))
```
Guarde essa string apenas no painel de variáveis do Render (nunca salve no repositório).

---

## Passo 3 — Subir o Backend Java 21 no Render (Free Web Service)

1. Acesse [render.com](https://render.com) e conecte sua conta GitHub.
2. Clique em **New +** → **Blueprint** (ou **Web Service**) e selecione o repositório `spec-platform`.
   - Se usar **Blueprint**, o Render lê automaticamente o arquivo `render.yaml` da raiz.
   - Se criar manualmente como **Web Service**:
     - **Runtime:** `Docker`
     - **Root Directory:** `backend`
     - **Instance Type:** `Free`
     - **Health Check Path:** `/actuator/health`
3. Preencha as **Environment Variables** secretas no painel do Render:

| Variável | Valor |
| :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://SEU-HOST-NEON/neondb?sslmode=require` |
| `SPRING_DATASOURCE_USERNAME` | seu usuário do Neon |
| `SPRING_DATASOURCE_PASSWORD` | sua senha do Neon |
| `JWT_SECRET_KEY` | a chave de 64 bytes gerada no Passo 2 |
| `GEMINI_API_KEY` | sua chave do Google AI Studio (nunca vai para o frontend!) |
| `CORS_ALLOWED_ORIGINS` | `https://SEU-APP.vercel.app` (atualize após o Passo 4) |

4. Aguarde o build Docker finalizar (primeira compilação leva ~3–5 min) e valide:
   - Acesse `https://SEU-BACKEND.onrender.com/actuator/health` → deve responder apenas `{"status":"UP"}` (sem vazar detalhes internos).

---

## Passo 4 — Subir o Frontend React 19 na Vercel (Free Hobby)

1. Abra [frontend/vercel.json](frontend/vercel.json) e substitua:
   ```text
   https://SUBSTITUA-PELA-URL-DO-RENDER.onrender.com/api/:path*
   ```
   pela URL real do seu serviço no Render (ex.: `https://spec-backend-api.onrender.com/api/:path*`), faça commit e push.
   > **Por que usar esse proxy na Vercel?** Ele faz o frontend chamar `/api/v1/...` no **mesmo domínio** `https://seu-app.vercel.app`. Isso garante que o cookie `HttpOnly` do Refresh Token (`SameSite=Lax; Secure`) funcione em todos os navegadores (incluindo Safari) sem abrir brechas de CORS!
2. Acesse [vercel.com](https://vercel.com), clique em **Add New → Project** e importe `spec-platform`.
3. Configure:
   - **Root Directory:** `frontend`
   - **Framework Preset:** `Vite`
   - **Build Command:** `npm run build`
   - **Output Directory:** `dist`
   - **Environment Variables:** *não precisa definir `VITE_API_BASE_URL`* (o padrão `/api/v1` usa automaticamente o proxy seguro do `vercel.json`).
4. Clique em **Deploy**.
5. Assim que a Vercel gerar sua URL (ex.: `https://spec-platform.vercel.app`), volte ao painel do **Render** e atualize `CORS_ALLOWED_ORIGINS` para essa URL exata (sem barra no final).

---

## Passo 5 — Checklist de Verificação de Segurança Pós-Deploy

- [ ] `GET https://SEU-BACKEND.onrender.com/actuator/health` retorna apenas `{"status":"UP"}` (zero exposição de banco/disco).
- [ ] `GET https://SEU-BACKEND.onrender.com/swagger-ui/index.html` retorna `404` / `403` (documentação bloqueada em produção).
- [ ] `GET https://SEU-APP.vercel.app/api/v1/ai/status` **sem login** retorna `401/403` (endpoints de IA protegidos contra bots).
- [ ] `POST https://SEU-APP.vercel.app/api/v1/immersion/explore` **sem login** retorna `401/403`.
- [ ] Cadastro + Login + Recarregar página (`F5`) mantém sessão ativa via cookie `HttpOnly` + `Secure`.
- [ ] A chave `GEMINI_API_KEY` **não aparece** em nenhum arquivo JavaScript do bundle (`dist/`) nem nas respostas da API.
