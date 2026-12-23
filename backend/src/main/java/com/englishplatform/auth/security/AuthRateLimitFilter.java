package com.englishplatform.auth.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Proteção anti-brute-force por janela deslizante estritamente nos endpoints sensíveis de autenticação.
 * Não impõe qualquer limite de uso pedagógico ou de chamadas de IA ao estudante.
 */
@Slf4j
@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> PROTECTED_AUTH_PATHS = Set.of(
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/forgot-password",
            "/api/v1/auth/reset-password"
    );

    private static final int MAX_TRACKED_BUCKETS = 10_000;

    private final ConcurrentHashMap<String, Deque<Long>> requestTimestamps = new ConcurrentHashMap<>();

    @Value("${application.security.rate-limit.enabled:true}")
    private boolean enabled;

    @Value("${application.security.rate-limit.max-attempts:25}")
    private int maxAttempts;

    @Value("${application.security.rate-limit.window-seconds:300}")
    private long windowSeconds;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (!enabled || !"POST".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String path = request.getRequestURI();
        if (!PROTECTED_AUTH_PATHS.contains(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = extractClientIp(request);
        String bucketKey = clientIp + ":" + path;
        long nowMs = System.currentTimeMillis();
        long windowMs = windowSeconds * 1000L;

        // Prevent memory exhaustion under spoofed IP floods (important for 512MB containers)
        if (requestTimestamps.size() > MAX_TRACKED_BUCKETS) {
            requestTimestamps.entrySet().removeIf(entry -> {
                Deque<Long> q = entry.getValue();
                synchronized (q) {
                    while (!q.isEmpty() && nowMs - q.peekFirst() > windowMs) {
                        q.pollFirst();
                    }
                    return q.isEmpty();
                }
            });
        }

        Deque<Long> timestamps = requestTimestamps.computeIfAbsent(bucketKey, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && nowMs - timestamps.peekFirst() > windowMs) {
                timestamps.pollFirst();
            }

            if (timestamps.size() >= maxAttempts) {
                long retryAfterSec = Math.max(1L, (windowMs - (nowMs - timestamps.peekFirst())) / 1000L);
                log.warn("Rate limit atingido em {} para IP {}", path, clientIp);
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.setHeader("Retry-After", String.valueOf(retryAfterSec));
                response.getWriter().write(
                        "{\"status\":429,\"message\":\"Muitas tentativas em sequência. Aguarde " + retryAfterSec + "s e tente novamente.\"}"
                );
                return;
            }
            timestamps.addLast(nowMs);
        }

        filterChain.doFilter(request, response);
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }
}
