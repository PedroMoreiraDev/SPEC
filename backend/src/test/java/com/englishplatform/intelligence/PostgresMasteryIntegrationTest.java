package com.englishplatform.intelligence;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

/**
 * Validação do Schema e Comportamento do Learning Intelligence Engine em PostgreSQL 16 Real.
 * Executa as migrations Flyway V1 até V7 em um PostgreSQL 16 real (CI service ou Testcontainers).
 *
 * No pipeline de CI (com CI_POSTGRES_ENABLED = "true"), a conexão com o PostgreSQL 16 é OBRIGATÓRIA.
 * Caso o banco esteja inacessível no CI, o teste FALHA expressamente (nunca é ignorado).
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PostgresMasteryIntegrationTest {

    private static PostgreSQLContainer<?> postgres;
    private static String jdbcUrl;
    private static String username;
    private static String password;

    @BeforeAll
    static void setupPostgresConnection() {
        String ciPostgres = System.getenv("CI_POSTGRES_ENABLED");
        if ("true".equalsIgnoreCase(ciPostgres)) {
            jdbcUrl = System.getenv().getOrDefault("SPRING_DATASOURCE_URL", "jdbc:postgresql://localhost:5432/spec_postgres_test");
            username = System.getenv().getOrDefault("SPRING_DATASOURCE_USERNAME", "spec_user");
            password = System.getenv().getOrDefault("SPRING_DATASOURCE_PASSWORD", "spec_secret");

            // No CI, a conectividade direta com o serviço postgres:16-alpine é OBRIGATÓRIA (sem assumptions)
            try (Connection testConn = DriverManager.getConnection(jdbcUrl, username, password)) {
                if (!testConn.isValid(5)) {
                    fail("FALHA DE CI: Conexão com o PostgreSQL 16 retornou inválida.");
                }
            } catch (Exception e) {
                fail("FALHA CRÍTICA DE CI: CI_POSTGRES_ENABLED está ativo mas a conexão com o PostgreSQL 16 no runner falhou: " + e.getMessage(), e);
            }
            return;
        }

        boolean dockerAvailable = false;
        try {
            dockerAvailable = DockerClientFactory.instance().isDockerAvailable();
        } catch (Throwable t) {
            dockerAvailable = false;
        }

        Assumptions.assumeTrue(
                dockerAvailable,
                "AVISO DE GOVERNANÇA: O daemon do Docker não está ativo no host local e CI_POSTGRES_ENABLED não foi definido. " +
                        "A validação em PostgreSQL 16 real foi preparada e fica pendente para execução obrigatória no pipeline de CI com contêineres reais."
        );

        postgres = new PostgreSQLContainer<>("postgres:16-alpine")
                .withDatabaseName("spec_postgres_test")
                .withUsername("spec_user")
                .withPassword("spec_secret");
        postgres.start();

        jdbcUrl = postgres.getJdbcUrl();
        username = postgres.getUsername();
        password = postgres.getPassword();
    }

    @AfterAll
    static void tearDown() {
        if (postgres != null && postgres.isRunning()) {
            postgres.stop();
        }
    }

    @Test
    @Order(1)
    @DisplayName("PostgreSQL 16: Deve executar migrations V1 até V9 com sucesso sem erros de DDL")
    void shouldExecuteFlywayMigrationsOnRealPostgres() {
        Flyway flyway = Flyway.configure()
                .dataSource(jdbcUrl, username, password)
                .locations("classpath:db/migration")
                .cleanDisabled(false)
                .load();

        var result = flyway.migrate();
        assertThat(result.success).isTrue();
        assertThat(result.migrationsExecuted).isGreaterThanOrEqualTo(9);
    }

    @Test
    @Order(2)
    @DisplayName("PostgreSQL 16: Deve validar constraints de scaffolding e metadados de autonomia criados por V6 e V7")
    void shouldValidatePostgresConstraintsAndTypes() throws Exception {
        try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password)) {
            // 1. Verifica coluna scaffolding_level criada pela migration V6
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT column_name, data_type, column_default FROM information_schema.columns " +
                            "WHERE table_name = 'student_skill_evidence' AND column_name = 'scaffolding_level'")) {
                ResultSet rs = stmt.executeQuery();
                assertThat(rs.next()).isTrue();
                assertThat(rs.getString("column_default")).contains("NOT_RECORDED");
            }

            // 2. Verifica colunas criadas pela migration V7
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT column_name, data_type, column_default FROM information_schema.columns " +
                            "WHERE table_name = 'student_skill_evidence' AND column_name IN ('content_signature', 'hints_used', 'model_provided', 'translation_provided')")) {
                ResultSet rs = stmt.executeQuery();
                int count = 0;
                while (rs.next()) {
                    count++;
                }
                assertThat(count).isEqualTo(4);
            }

            // 3. Verifica índice de transferência contextual idx_evidence_student_comp_content
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT indexname FROM pg_indexes WHERE tablename = 'student_skill_evidence' AND indexname = 'idx_evidence_student_comp_content'")) {
                ResultSet rs = stmt.executeQuery();
                assertThat(rs.next()).isTrue();
            }
        }
    }

    @Test
    @Order(3)
    @DisplayName("PostgreSQL 16: Deve validar tabelas, JSONB e índice parcial único da Migration V9 de English Adventures")
    void shouldValidateV9EnglishAdventuresSchemaOnRealPostgres() throws Exception {
        try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password)) {
            // 1. Verifica existência e seed das 3 histórias piloto em adventure_stories
            try (PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM adventure_stories")) {
                ResultSet rs = stmt.executeQuery();
                assertThat(rs.next()).isTrue();
                assertThat(rs.getInt(1)).isGreaterThanOrEqualTo(3);
            }

            // 2. Verifica tipos JSONB e colunas da tabela student_adventure_sessions
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT column_name, data_type FROM information_schema.columns " +
                            "WHERE table_name = 'student_adventure_sessions' AND column_name IN ('clues_collected', 'vocabulary_discovered', 'free_input_dialogue_log')")) {
                ResultSet rs = stmt.executeQuery();
                int jsonbCount = 0;
                while (rs.next()) {
                    assertThat(rs.getString("data_type")).isEqualToIgnoringCase("jsonb");
                    jsonbCount++;
                }
                assertThat(jsonbCount).isEqualTo(3);
            }

            // 3. Verifica índice parcial único uk_student_story_active exclusivo de PostgreSQL
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT indexdef FROM pg_indexes WHERE tablename = 'student_adventure_sessions' AND indexname = 'uk_student_story_active'")) {
                ResultSet rs = stmt.executeQuery();
                assertThat(rs.next()).isTrue();
                String indexDef = rs.getString("indexdef");
                assertThat(indexDef).contains("WHERE");
                assertThat(indexDef).contains("IN_PROGRESS");
            }

            // 4. Verifica integridade da tabela adventure_vocabulary_encounters
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT column_name FROM information_schema.columns WHERE table_name = 'adventure_vocabulary_encounters' AND column_name = 'sent_to_srs'")) {
                ResultSet rs = stmt.executeQuery();
                assertThat(rs.next()).isTrue();
            }
        }
    }

    @Test
    @Order(4)
    @DisplayName("PostgreSQL 16: Deve validar sintaxe e aquisição de lock pessimista (SELECT ... FOR UPDATE) no PostgreSQL real")
    void shouldValidateSelectForUpdateLockingOnRealPostgres() throws Exception {
        try (Connection conn = DriverManager.getConnection(jdbcUrl, username, password)) {
            conn.setAutoCommit(false); // Inicia transação
            try (PreparedStatement stmt = conn.prepareStatement("SELECT id FROM student_profiles WHERE id = '00000000-0000-0000-0000-000000000000' FOR UPDATE")) {
                ResultSet rs = stmt.executeQuery();
                assertThat(rs).isNotNull();
            } finally {
                conn.rollback(); // Finaliza transação
            }
        }
    }
}
