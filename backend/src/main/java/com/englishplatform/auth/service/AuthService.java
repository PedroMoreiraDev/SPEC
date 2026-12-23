package com.englishplatform.auth.service;

import com.englishplatform.auth.domain.PasswordResetToken;
import com.englishplatform.auth.domain.RefreshToken;
import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.auth.dto.*;
import com.englishplatform.auth.repository.PasswordResetTokenRepository;
import com.englishplatform.auth.repository.RefreshTokenRepository;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.auth.security.JwtService;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Duration PASSWORD_RESET_TTL = Duration.ofMinutes(30);

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Value("${application.security.jwt.refresh-token-cookie-name:english_platform_refresh_token}")
    private String refreshTokenCookieName;

    @Value("${application.security.jwt.refresh-token-expiration-ms:604800000}")
    private long refreshTokenExpirationMs;

    @Value("${application.security.cookie.secure:false}")
    private boolean cookieSecure;

    @Value("${application.security.cookie.same-site:Lax}")
    private String cookieSameSite;

    @Value("${application.security.expose-dev-reset-token:false}")
    private boolean exposeDevResetToken;

    @Transactional
    public AuthResponse register(RegisterRequest request, HttpServletResponse response) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("O e-mail informado já está em uso.");
        }

        User user = User.builder()
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .role(UserRole.ROLE_STUDENT)
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        StudentProfile profile = StudentProfile.builder()
                .user(savedUser)
                .currentCefrLevel(request.getInitialCefrLevel())
                .dailyGoalMinutes(request.getDailyGoalMinutes() > 0 ? request.getDailyGoalMinutes() : 30)
                .build();

        StudentProfile savedProfile = studentProfileRepository.save(profile);

        return generateAuthResponseAndSetCookie(savedUser, savedProfile, response, null);
    }

    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletResponse response) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
            );
        } catch (Exception e) {
            throw new BadCredentialsException("E-mail ou senha inválidos.");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos."));

        if (!user.isActive()) {
            throw new BadCredentialsException("Esta conta está inativa.");
        }

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElse(null);

        return generateAuthResponseAndSetCookie(user, profile, response, null);
    }

    @Transactional(noRollbackFor = BadCredentialsException.class)
    public AuthResponse refreshToken(String refreshToken, HttpServletResponse response) {
        if (refreshToken == null || refreshToken.isBlank() || !jwtService.isRefreshToken(refreshToken)) {
            clearRefreshCookie(response);
            throw new BadCredentialsException("Refresh token inválido ou ausente.");
        }

        String email = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Usuário não encontrado."));

        if (!user.isActive() || !jwtService.isTokenValid(refreshToken, user.getEmail())) {
            clearRefreshCookie(response);
            throw new BadCredentialsException("Refresh token expirado ou inválido.");
        }

        String tokenHash = sha256Hex(refreshToken);
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash).orElse(null);

        if (storedToken == null) {
            clearRefreshCookie(response);
            throw new BadCredentialsException("Sessão não reconhecida. Faça login novamente.");
        }

        // Detecção de reutilização de refresh token já revogado (possível comprometimento de cookie)
        if (storedToken.isRevoked()) {
            log.warn("Reutilização detectada de refresh token já revogado para usuário {}. Revogando todas as sessões ativas.", user.getId());
            refreshTokenRepository.revokeAllActiveByUserId(user.getId(), Instant.now());
            clearRefreshCookie(response);
            throw new BadCredentialsException("Sessão invalidada por segurança. Faça login novamente.");
        }

        if (storedToken.getExpiresAt().isBefore(Instant.now())) {
            storedToken.setRevoked(true);
            storedToken.setRevokedAt(Instant.now());
            refreshTokenRepository.save(storedToken);
            clearRefreshCookie(response);
            throw new BadCredentialsException("Refresh token expirado. Faça login novamente.");
        }

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId()).orElse(null);
        return generateAuthResponseAndSetCookie(user, profile, response, storedToken);
    }

    @Transactional
    public void logout(String refreshToken, HttpServletResponse response) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            String tokenHash = sha256Hex(refreshToken);
            refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(stored -> {
                if (!stored.isRevoked()) {
                    stored.setRevoked(true);
                    stored.setRevokedAt(Instant.now());
                    refreshTokenRepository.save(stored);
                }
            });
        }
        clearRefreshCookie(response);
    }

    public void logout(HttpServletResponse response) {
        logout(null, response);
    }

    @Transactional
    public Map<String, Object> requestPasswordReset(String rawEmail) {
        String normalizedEmail = rawEmail != null ? rawEmail.toLowerCase().trim() : "";
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Se o e-mail estiver cadastrado, enviaremos as instruções para redefinir sua senha.");

        userRepository.findByEmail(normalizedEmail).ifPresent(user -> {
            if (!user.isActive()) return;

            Instant now = Instant.now();
            passwordResetTokenRepository.invalidateAllActiveByUserId(user.getId(), now);

            byte[] randomBytes = new byte[32];
            SECURE_RANDOM.nextBytes(randomBytes);
            String plainToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

            passwordResetTokenRepository.save(PasswordResetToken.builder()
                    .user(user)
                    .tokenHash(sha256Hex(plainToken))
                    .expiresAt(now.plus(PASSWORD_RESET_TTL))
                    .used(false)
                    .build());

            log.info("Token de recuperação de senha emitido para usuário {} (expira em {} min).",
                    user.getId(), PASSWORD_RESET_TTL.toMinutes());

            if (exposeDevResetToken) {
                // Exposto exclusivamente em ambiente local de desenvolvimento (nunca em prod)
                result.put("devResetToken", plainToken);
            }
        });

        return result;
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("Token de recuperação inválido.");
        }

        String tokenHash = sha256Hex(rawToken.trim());
        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Token de recuperação inválido ou expirado."));

        Instant now = Instant.now();
        if (resetToken.isUsed() || resetToken.getExpiresAt().isBefore(now)) {
            throw new IllegalArgumentException("Token de recuperação inválido ou expirado.");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        resetToken.setUsedAt(now);
        passwordResetTokenRepository.save(resetToken);

        // Revoga todas as sessões anteriores após troca de senha
        refreshTokenRepository.revokeAllActiveByUserId(user.getId(), now);
    }

    public void clearRefreshCookie(HttpServletResponse response) {
        ResponseCookie clearCookie = ResponseCookie.from(refreshTokenCookieName, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)
                .sameSite(cookieSameSite)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, clearCookie.toString());
    }

    private AuthResponse generateAuthResponseAndSetCookie(
            User user,
            StudentProfile profile,
            HttpServletResponse response,
            RefreshToken previousToken
    ) {
        Map<String, Object> extraClaims = Map.of(
                "role", user.getRole().name(),
                "fullName", user.getFullName(),
                "userId", user.getId().toString()
        );

        String accessToken = jwtService.generateAccessToken(user.getEmail(), extraClaims);
        String newRefreshToken = jwtService.generateRefreshToken(user.getEmail());
        String newRefreshHash = sha256Hex(newRefreshToken);
        Instant now = Instant.now();

        // Rotaciona token anterior (se houver) apontando para o substituto
        if (previousToken != null) {
            previousToken.setRevoked(true);
            previousToken.setRevokedAt(now);
            previousToken.setReplacedByHash(newRefreshHash);
            refreshTokenRepository.save(previousToken);
        }

        refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .tokenHash(newRefreshHash)
                .expiresAt(now.plusMillis(refreshTokenExpirationMs))
                .revoked(false)
                .build());

        ResponseCookie cookie = ResponseCookie.from(refreshTokenCookieName, newRefreshToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(refreshTokenExpirationMs / 1000)
                .sameSite(cookieSameSite)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        UserSummaryDto userSummary = UserSummaryDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .currentCefrLevel(profile != null ? profile.getCurrentCefrLevel() : null)
                .dailyGoalMinutes(profile != null ? profile.getDailyGoalMinutes() : 30)
                .currentStreakDays(profile != null ? profile.getCurrentStreakDays() : 0)
                .build();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresInMs(jwtService.getAccessTokenExpirationMs())
                .user(userSummary)
                .build();
    }

    public static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Erro ao calcular hash SHA-256.", ex);
        }
    }
}
