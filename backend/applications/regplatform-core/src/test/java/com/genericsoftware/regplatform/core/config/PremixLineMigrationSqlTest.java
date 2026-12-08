package com.genericsoftware.regplatform.core.config;

import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import com.genericsoftware.regplatform.core.domain.formula.NotIncludedLevel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the TEXT of {@code V20261023_045713_691_01__add_premix_reference_and_not_included_to_formula_phase_line.sql}
 * (MP-691).
 *
 * <p>
 * <strong>Why this test exists: no test harness in this repository runs Flyway.</strong> The {@code h2} profile sets
 * {@code spring.flyway.enabled: false} with {@code ddl-auto: create-drop}, and the PostgreSQL Testcontainers profile
 * forces {@code ddl-auto=create} with Flyway disabled - so every test schema is generated from the entity annotations
 * and this migration's statements are first executed by Flyway at application startup, in each environment. This test
 * therefore does the one thing that is honest and cheap at build time: it reads the migration off the classpath and
 * asserts that the three columns, the foreign key with its {@code ON DELETE} rule, each of the five constraint NAMES
 * and the index name are still in the file, so none of them can be edited away unnoticed.
 *
 * <p>
 * <strong>It verifies text, not behaviour.</strong> It does not prove any constraint rejects anything - nothing here
 * connects to a database. The four-cases-per-{@code CHECK} verification the design document asks for (section 4.1)
 * needs a schema built by Flyway, which only a real startup provides today.
 *
 * <p>
 * Comments are stripped before the assertions run: every constraint name also appears in the migration's header and
 * inline comments, so asserting against the raw text would pass on a comment alone.
 *
 * @see FormulaPhaseLine
 * @since 1.0
 */
@DisplayName("MP-691 pre-mix line migration content")
class PremixLineMigrationSqlTest {

    private static final String MIGRATION_PATH =
            "db/migration/V20261023_045713_691_01__add_premix_reference_and_not_included_to_formula_phase_line.sql";

    /** The migration's statements, comments stripped and whitespace collapsed to single spaces. */
    private static String statements;

    @BeforeAll
    static void readMigration() throws IOException {
        try (InputStream stream =
                PremixLineMigrationSqlTest.class.getClassLoader().getResourceAsStream(MIGRATION_PATH)) {
            assertThat(stream)
                    .as("the MP-691 migration must be on the classpath under db/migration - Flyway finds it nowhere "
                            + "else")
                    .isNotNull();
            String sql = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            statements = Arrays.stream(sql.split("\n")).map(PremixLineMigrationSqlTest::withoutComment)
                    .collect(Collectors.joining(" ")).replaceAll("\\s+", " ").trim();
        }
    }

    private static String withoutComment(String line) {
        int comment = line.indexOf("--");
        return comment < 0 ? line : line.substring(0, comment);
    }

    @Test
    @DisplayName("alters formula_phase_line and nothing else, with no schema qualification")
    void migration_altersTheCompositionLineTableOnly() {
        assertThat(statements).contains("ALTER TABLE formula_phase_line");
        assertThat(statements).doesNotContain("public.");
        assertThat(statements).doesNotContain("CREATE TABLE");
        assertThat(statements).doesNotContain("DROP ");
    }

    @Test
    @DisplayName("adds the three columns, with the NOT NULL flag defaulted so populated rows need no backfill")
    void migration_addsTheThreeColumns() {
        assertThat(statements).contains("ADD COLUMN premix_formula_id UUID");
        assertThat(statements).contains("ADD COLUMN not_included BOOLEAN NOT NULL DEFAULT FALSE");
        assertThat(statements).contains(
                "ADD COLUMN not_included_level VARCHAR(" + FormulaPhaseLine.MAX_NOT_INCLUDED_LEVEL_LENGTH + ")");
    }

    @Test
    @DisplayName("declares the foreign key to formula with ON DELETE RESTRICT")
    void migration_declaresThePremixForeignKey() {
        assertThat(statements).contains("ADD CONSTRAINT fk_formula_phase_line_premix "
                + "FOREIGN KEY (premix_formula_id) REFERENCES formula(id) ON DELETE RESTRICT");
    }

    @Test
    @DisplayName("declares the five named CHECK constraints, each with its explicit IS NULL guard")
    void migration_declaresTheFiveChecks() {
        assertThat(statements).contains("ADD CONSTRAINT chk_formula_phase_line_single_reference "
                + "CHECK (rawmaterial_id IS NULL OR premix_formula_id IS NULL)");
        assertThat(statements).contains("ADD CONSTRAINT chk_formula_phase_line_premix_not_self "
                + "CHECK (premix_formula_id IS NULL OR premix_formula_id <> formula_id)");
        assertThat(statements).contains("ADD CONSTRAINT chk_formula_phase_line_premix_no_batch "
                + "CHECK (premix_formula_id IS NULL OR rawmaterial_batch_id IS NULL)");
        assertThat(statements).contains("ADD CONSTRAINT chk_formula_phase_line_not_included_level "
                + "CHECK (not_included_level IS NULL OR not_included_level IN ('" + NotIncludedLevel.THIS_PREMIX.name()
                + "', '" + NotIncludedLevel.FINAL_FORMULA.name() + "'))");
        assertThat(statements).contains("ADD CONSTRAINT chk_formula_phase_line_not_included_level_needs_flag "
                + "CHECK (not_included_level IS NULL OR not_included = TRUE)");
    }

    @Test
    @DisplayName("creates the pre-mix lookup index, re-run safely")
    void migration_createsThePremixIndex() {
        assertThat(statements).contains("CREATE INDEX IF NOT EXISTS idx_formula_phase_line_premix_formula_id "
                + "ON formula_phase_line (premix_formula_id)");
    }
}
