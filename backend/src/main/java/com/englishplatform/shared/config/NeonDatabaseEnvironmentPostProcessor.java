package com.englishplatform.shared.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Automatically maps Neon PostgreSQL connection strings (DATABASE_URL / DATABASE_URL_UNPOOLED)
 * into Spring DataSource (HikariCP pooled) and Flyway (direct non-pooled) JDBC properties.
 *
 * Follows Neon best practices:
 * - Runtime web queries use the pooled endpoint (DATABASE_URL with -pooler).
 * - Schema migrations (Flyway) use the direct endpoint (DATABASE_URL_UNPOOLED without -pooler)
 *   so PostgreSQL advisory locks never collide with PgBouncer transaction pooling.
 *
 * Never overrides explicit SPRING_DATASOURCE_URL and stays inactive on H2 dev/test profiles.
 */
public class NeonDatabaseEnvironmentPostProcessor implements EnvironmentPostProcessor {

    private static final String PROPERTY_SOURCE_NAME = "neonDatabaseProperties";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        if (isLocalH2Profile(environment)) {
            return;
        }

        String explicitJdbcUrl = environment.getProperty("SPRING_DATASOURCE_URL");
        if (explicitJdbcUrl != null && !explicitJdbcUrl.isBlank()) {
            // If explicit JDBC URL is already configured, still wire Flyway direct URL if DATABASE_URL_UNPOOLED is present
            String unpooled = environment.getProperty("DATABASE_URL_UNPOOLED");
            if (unpooled != null && !unpooled.isBlank() && isBlank(environment.getProperty("SPRING_FLYWAY_URL"))) {
                JdbcConnectionParts direct = parsePostgresUri(unpooled);
                if (direct != null) {
                    Map<String, Object> flywayOnly = new LinkedHashMap<>();
                    flywayOnly.put("spring.flyway.url", direct.jdbcUrl());
                    flywayOnly.put("spring.flyway.user", direct.username());
                    flywayOnly.put("spring.flyway.password", direct.password());
                    environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, flywayOnly));
                }
            }
            return;
        }

        String databaseUrl = environment.getProperty("DATABASE_URL");
        if (databaseUrl == null || databaseUrl.isBlank()) {
            return;
        }

        JdbcConnectionParts pooled = parsePostgresUri(databaseUrl);
        if (pooled == null) {
            return;
        }

        Map<String, Object> props = new LinkedHashMap<>();
        props.put("spring.datasource.url", pooled.jdbcUrl());
        if (!isBlank(pooled.username())) {
            props.put("spring.datasource.username", pooled.username());
        }
        if (!isBlank(pooled.password())) {
            props.put("spring.datasource.password", pooled.password());
        }

        // Neon best practice: run Flyway migrations over the direct (non-pooled) endpoint
        String unpooledUrl = environment.getProperty("DATABASE_URL_UNPOOLED");
        JdbcConnectionParts direct = !isBlank(unpooledUrl)
                ? parsePostgresUri(unpooledUrl)
                : deriveDirectFromPooled(pooled);

        if (direct != null) {
            props.put("spring.flyway.url", direct.jdbcUrl());
            if (!isBlank(direct.username())) {
                props.put("spring.flyway.user", direct.username());
            }
            if (!isBlank(direct.password())) {
                props.put("spring.flyway.password", direct.password());
            }
        }

        environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, props));
    }

    private boolean isLocalH2Profile(ConfigurableEnvironment environment) {
        for (String profile : environment.getActiveProfiles()) {
            if ("dev".equalsIgnoreCase(profile) || "test".equalsIgnoreCase(profile)) {
                return true;
            }
        }
        return false;
    }

    public static JdbcConnectionParts parsePostgresUri(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return null;
        }
        String trimmed = rawUrl.trim();
        if (trimmed.startsWith("jdbc:postgresql://")) {
            return new JdbcConnectionParts(trimmed, "", "");
        }
        if (!trimmed.startsWith("postgres://") && !trimmed.startsWith("postgresql://")) {
            return null;
        }
        try {
            URI uri = URI.create(trimmed);
            String host = uri.getHost();
            if (isBlank(host)) {
                return null;
            }
            int port = uri.getPort();
            String path = uri.getPath();
            String dbName = (path != null && path.startsWith("/")) ? path.substring(1) : (path != null ? path : "");

            String username = "";
            String password = "";
            String userInfo = uri.getRawUserInfo();
            if (!isBlank(userInfo)) {
                int colon = userInfo.indexOf(':');
                if (colon >= 0) {
                    username = URLDecoder.decode(userInfo.substring(0, colon), StandardCharsets.UTF_8);
                    password = URLDecoder.decode(userInfo.substring(colon + 1), StandardCharsets.UTF_8);
                } else {
                    username = URLDecoder.decode(userInfo, StandardCharsets.UTF_8);
                }
            }

            // Normalize libpq query params for PostgreSQL JDBC driver
            Map<String, String> queryParams = new LinkedHashMap<>();
            if (!isBlank(uri.getRawQuery())) {
                for (String pair : uri.getRawQuery().split("&")) {
                    if (pair.isBlank()) continue;
                    int eq = pair.indexOf('=');
                    String k = eq >= 0 ? pair.substring(0, eq) : pair;
                    String v = eq >= 0 ? pair.substring(eq + 1) : "";
                    // PostgreSQL JDBC uses camelCase channelBinding rather than libpq snake_case channel_binding
                    if ("channel_binding".equalsIgnoreCase(k)) {
                        continue;
                    }
                    queryParams.put(k, v);
                }
            }
            queryParams.putIfAbsent("sslmode", "require");
            queryParams.putIfAbsent("connectTimeout", "30");

            StringBuilder jdbc = new StringBuilder("jdbc:postgresql://").append(host);
            if (port > 0) {
                jdbc.append(':').append(port);
            }
            jdbc.append('/').append(dbName);
            if (!queryParams.isEmpty()) {
                jdbc.append('?');
                List<String> pairs = new ArrayList<>();
                for (Map.Entry<String, String> entry : queryParams.entrySet()) {
                    pairs.add(entry.getKey() + "=" + entry.getValue());
                }
                jdbc.append(String.join("&", pairs));
            }

            return new JdbcConnectionParts(jdbc.toString(), username, password);
        } catch (Exception ex) {
            return null;
        }
    }

    private static JdbcConnectionParts deriveDirectFromPooled(JdbcConnectionParts pooled) {
        if (pooled == null || isBlank(pooled.jdbcUrl())) {
            return null;
        }
        String directUrl = pooled.jdbcUrl().replaceFirst("-pooler\\.", ".");
        return new JdbcConnectionParts(directUrl, pooled.username(), pooled.password());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public record JdbcConnectionParts(String jdbcUrl, String username, String password) {
    }
}
