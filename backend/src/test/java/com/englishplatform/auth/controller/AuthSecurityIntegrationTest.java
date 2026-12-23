package com.englishplatform.auth.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "application.security.expose-dev-reset-token=true",
        "application.security.rate-limit.enabled=false"
})
@Transactional
class AuthSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Deve aplicar headers HTTP de segurança, rotacionar refresh token, detectar reuso e revogar no logout")
    void shouldEnforceSecurityHeadersRefreshRotationAndLogoutRevocation() throws Exception {
        String email = "sec_rotation_" + UUID.randomUUID() + "@example.com";
        String registerJson = """
                {
                  "fullName": "Security Tester",
                  "email": "%s",
                  "password": "InitialPassword123!",
                  "initialCefrLevel": "B1",
                  "dailyGoalMinutes": 30
                }
                """.formatted(email);

        MvcResult regResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().exists("Content-Security-Policy"))
                .andExpect(header().exists("Referrer-Policy"))
                .andReturn();

        Cookie refreshCookie1 = extractRefreshCookie(regResult);
        assertThat(refreshCookie1).isNotNull();

        // 1. Rotação normal do refresh token
        MvcResult refreshResult = mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(refreshCookie1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", not(emptyString())))
                .andReturn();

        Cookie refreshCookie2 = extractRefreshCookie(refreshResult);
        assertThat(refreshCookie2).isNotNull();
        assertThat(refreshCookie2.getValue()).isNotEqualTo(refreshCookie1.getValue());

        // 2. Reuso malicioso do token já rotacionado deve falhar e revogar a sessão inteira
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(refreshCookie1))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(refreshCookie2))
                .andExpect(status().isUnauthorized());

        // 3. Novo login + logout revoga o refresh token no banco
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"InitialPassword123!\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Cookie loginRefreshCookie = extractRefreshCookie(loginResult);
        assertThat(loginRefreshCookie).isNotNull();

        mockMvc.perform(post("/api/v1/auth/logout").cookie(loginRefreshCookie))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/refresh").cookie(loginRefreshCookie))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Deve executar fluxo completo de recuperação de senha, perfil, exportação LGPD e exclusão de conta")
    void shouldExecutePasswordResetProfileExportAndLgpdDeletion() throws Exception {
        String email = "lgpd_user_" + UUID.randomUUID() + "@example.com";
        String registerJson = """
                {
                  "fullName": "Maria LGPD",
                  "email": "%s",
                  "password": "OldPassword123!",
                  "initialCefrLevel": "A2",
                  "dailyGoalMinutes": 20
                }
                """.formatted(email);

        MvcResult regResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andReturn();

        String accessToken = objectMapper.readTree(regResult.getResponse().getContentAsString())
                .path("accessToken").asText();

        // 1. Atualizar perfil
        mockMvc.perform(patch("/api/v1/account/profile")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Maria Silva LGPD\",\"dailyGoalMinutes\":45}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", is("Maria Silva LGPD")))
                .andExpect(jsonPath("$.dailyGoalMinutes", is(45)));

        // 2. Exportar dados pessoais (LGPD Art. 18)
        mockMvc.perform(get("/api/v1/account/export")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("spec-lgpd-dados-pessoais.json")))
                .andExpect(jsonPath("$.account.email", is(email)))
                .andExpect(jsonPath("$.account.passwordHash").doesNotExist());

        // 3. Solicitar e aplicar recuperação de senha
        MvcResult forgotRes = mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode forgotJson = objectMapper.readTree(forgotRes.getResponse().getContentAsString());
        String devToken = forgotJson.path("devResetToken").asText();
        assertThat(devToken).isNotBlank();

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + devToken + "\",\"newPassword\":\"BrandNewPass456!\"}"))
                .andExpect(status().isOk());

        // Senha antiga falha, senha nova funciona
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"OldPassword123!\"}"))
                .andExpect(status().isUnauthorized());

        MvcResult newLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"BrandNewPass456!\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String freshToken = objectMapper.readTree(newLogin.getResponse().getContentAsString())
                .path("accessToken").asText();

        // 4. Excluir conta permanentemente (LGPD Art. 18, VI)
        mockMvc.perform(delete("/api/v1/account")
                        .header("Authorization", "Bearer " + freshToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"BrandNewPass456!\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"BrandNewPass456!\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Deve expor /actuator/health publicamente com status UP para probes de produção")
    void shouldExposeActuatorHealthEndpoint() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));
    }

    @Test
    @DisplayName("Deve bloquear acesso anônimo a endpoints de IA/Currículo e rejeitar chave JWT default em prod")
    void shouldProtectAiEndpointsAndRejectDefaultJwtKeyInProd() throws Exception {
        mockMvc.perform(get("/api/v1/ai/status"))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(post("/api/v1/immersion/explore")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"topic\":\"Space\",\"cefrLevel\":\"B1\"}"))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(get("/api/v1/curriculum/courses"))
                .andExpect(status().is4xxClientError());

        org.springframework.mock.env.MockEnvironment prodEnv = new org.springframework.mock.env.MockEnvironment();
        prodEnv.setActiveProfiles("prod");

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new com.englishplatform.auth.security.JwtService(
                "dGhpcy1pcy1hLXZlcnktc2VjdXJlLWJhc2U2NC1zZWNyZXQta2V5LWZvci10aGUtZW5nbGlzaC1wbGF0Zm9ybS1hcHAtMjAyNg==",
                900000L,
                604800000L,
                prodEnv
        )).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("default development JWT_SECRET_KEY");

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new com.englishplatform.auth.security.JwtService(
                "too-short",
                900000L,
                604800000L,
                prodEnv
        )).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 bytes");
    }

    private Cookie extractRefreshCookie(MvcResult result) {
        for (String header : result.getResponse().getHeaders("Set-Cookie")) {
            if (header.startsWith("english_platform_refresh_token=")) {
                String val = header.substring("english_platform_refresh_token=".length()).split(";", 2)[0];
                return new Cookie("english_platform_refresh_token", val);
            }
        }
        return null;
    }
}
