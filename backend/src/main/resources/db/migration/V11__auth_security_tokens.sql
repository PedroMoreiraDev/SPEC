-- ============================================================================
-- SPEC PLATFORM — MIGRATION V11: AUTH HARDENING (REFRESH ROTATION & RESET)
-- Compatibilidade: PostgreSQL 16 (produção) & H2 2.2+ MODE=PostgreSQL (dev/test)
-- ============================================================================

-- 1. Registro persistente de Refresh Tokens (permite revogação no logout e rotação segura)
CREATE TABLE IF NOT EXISTS auth_refresh_tokens (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    revoked_at TIMESTAMP WITH TIME ZONE,
    replaced_by_hash VARCHAR(64),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_auth_refresh_user ON auth_refresh_tokens (user_id, revoked);
CREATE INDEX IF NOT EXISTS idx_auth_refresh_expires ON auth_refresh_tokens (expires_at);

-- 2. Tokens temporários de recuperação de senha (armazenados exclusivamente como hash SHA-256)
CREATE TABLE IF NOT EXISTS auth_password_reset_tokens (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    used_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_auth_reset_user ON auth_password_reset_tokens (user_id, used);
