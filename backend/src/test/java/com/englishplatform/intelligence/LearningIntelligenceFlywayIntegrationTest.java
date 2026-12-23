package com.englishplatform.intelligence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class LearningIntelligenceFlywayIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Test
    @DisplayName("Deve validar a sintaxe e constraints da migration V5 em banco H2 compatível com PostgreSQL")
    void shouldValidateV5MigrationScriptSyntaxAndIntegrity() throws Exception {
        String testDbUrl = "jdbc:h2:mem:v5_isolated_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH";
        try (Connection conn = java.sql.DriverManager.getConnection(testDbUrl, "sa", "");
             Statement stmt = conn.createStatement()) {

            // Assegura compatibilidade de funções de UUID em ambiente H2 de teste
            stmt.execute("CREATE ALIAS IF NOT EXISTS uuid_generate_v4 FOR \"java.util.UUID.randomUUID\"");

            // Cria tabelas base de dependência (student_profiles e srs_cards) para validar V5
            stmt.execute("CREATE TABLE users (id UUID DEFAULT gen_random_uuid() PRIMARY KEY)");
            stmt.execute("CREATE TABLE student_profiles (id UUID DEFAULT gen_random_uuid() PRIMARY KEY, user_id UUID REFERENCES users(id))");
            stmt.execute("CREATE TABLE srs_cards (id UUID DEFAULT gen_random_uuid() PRIMARY KEY, student_profile_id UUID REFERENCES student_profiles(id), reps INT DEFAULT 0)");

            // Ler o conteúdo da migration V5 oficial
            InputStream is = getClass().getResourceAsStream("/db/migration/V5__learning_intelligence_schema.sql");
            assertThat(is).as("Arquivo V5__learning_intelligence_schema.sql deve estar no classpath").isNotNull();

            String v5Content = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            // Remover comentários SQL (-- até fim da linha) antes de splitar por ';'
            String cleanSql = v5Content.replaceAll("(?m)--.*$", "");

            // Executar comandos da V5 sequencialmente
            String[] statements = cleanSql.split(";");
            for (String sql : statements) {
                String trimmed = sql.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }

            // Validar que as tabelas foram criadas com sucesso
            String[] expectedTables = {
                    "curriculum_competencies",
                    "student_skill_evidence",
                    "student_mastery_records",
                    "student_language_opportunities",
                    "student_mistake_occurrences",
                    "student_fossilized_patterns",
                    "student_skill_profiles",
                    "learning_plans",
                    "planned_activities"
            };

            for (String tableName : expectedTables) {
                try (ResultSet rs = stmt.executeQuery(
                        "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE LOWER(TABLE_NAME) = '" + tableName + "'")) {
                    assertThat(rs.next()).isTrue();
                    assertThat(rs.getInt(1))
                            .as("Tabela " + tableName + " deve existir após execução da V5")
                            .isGreaterThan(0);
                }
            }

            // Validar que a coluna lexical_state foi adicionada em srs_cards com default UNASSESSED
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT COLUMN_DEFAULT FROM INFORMATION_SCHEMA.COLUMNS WHERE LOWER(TABLE_NAME) = 'srs_cards' AND LOWER(COLUMN_NAME) = 'lexical_state'")) {
                assertThat(rs.next()).isTrue();
                assertThat(rs.getString(1)).containsIgnoringCase("UNASSESSED");
            }
        }
    }
}
