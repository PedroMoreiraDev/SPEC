package com.englishplatform.shared.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

class NeonDatabaseEnvironmentPostProcessorTest {

    @Test
    @DisplayName("Deve converter DATABASE_URL (pooled) e DATABASE_URL_UNPOOLED (direct) do Neon em propriedades JDBC e Flyway")
    void shouldMapNeonPooledAndDirectUrlsForJdbcAndFlyway() {
        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("prod");
        env.setProperty("DATABASE_URL", "postgresql://neondb_owner:my%20pass@ep-cool-pooler.us-east-2.aws.neon.tech/neondb?sslmode=require&channel_binding=require");
        env.setProperty("DATABASE_URL_UNPOOLED", "postgresql://neondb_owner:my%20pass@ep-cool.us-east-2.aws.neon.tech/neondb?sslmode=require&channel_binding=require");

        new NeonDatabaseEnvironmentPostProcessor().postProcessEnvironment(env, null);

        assertThat(env.getProperty("spring.datasource.url"))
                .isEqualTo("jdbc:postgresql://ep-cool-pooler.us-east-2.aws.neon.tech/neondb?sslmode=require&connectTimeout=30");
        assertThat(env.getProperty("spring.datasource.username")).isEqualTo("neondb_owner");
        assertThat(env.getProperty("spring.datasource.password")).isEqualTo("my pass");

        assertThat(env.getProperty("spring.flyway.url"))
                .isEqualTo("jdbc:postgresql://ep-cool.us-east-2.aws.neon.tech/neondb?sslmode=require&connectTimeout=30");
        assertThat(env.getProperty("spring.flyway.user")).isEqualTo("neondb_owner");
        assertThat(env.getProperty("spring.flyway.password")).isEqualTo("my pass");
    }

    @Test
    @DisplayName("Deve ignorar DATABASE_URL nos perfis locais dev e test para preservar H2 isolado")
    void shouldSkipMappingOnDevAndTestProfiles() {
        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("test");
        env.setProperty("DATABASE_URL", "postgresql://user:pass@ep-cool-pooler.us-east-2.aws.neon.tech/neondb?sslmode=require");

        new NeonDatabaseEnvironmentPostProcessor().postProcessEnvironment(env, null);

        assertThat(env.getProperty("spring.datasource.url")).isNull();
        assertThat(env.getProperty("spring.flyway.url")).isNull();
    }
}
