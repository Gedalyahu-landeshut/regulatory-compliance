package com.genericsoftware.regplatform.core.config;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Equipment;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the TEXT of {@code V20261028_191112_724_01__create_equipment_type_action_and_equipment_tables.sql} (MP-724).
 *
 * <p>
 * <strong>Why this test exists: no test harness in this repository runs Flyway.</strong> Both test profiles generate
 * their schema from the entity annotations, so this migration's statements are first executed by the
 * {@code flyway-compatibility} PR check and by application startup. This test reads the migration off the classpath and
 * asserts that the constraint names, the {@code ON DELETE} rules, the three name CHECKs and the index are still in the
 * file, and that it neither seeds rows nor schema-qualifies anything.
 *
 * <p>
 * <strong>It verifies text, not behaviour.</strong> Nothing here connects to a database. Comments are stripped before
 * the assertions run, so a name that survives only in a comment fails.
 *
 * @see Equipment
 * @since 1.0
 */
@DisplayName("MP-724 equipment reference data migration content")
class EquipmentReferenceDataMigrationSqlTest {

    private static final String MIGRATION_PATH =
            "db/migration/V20261028_191112_724_01__create_equipment_type_action_and_equipment_tables.sql";

    private static final String NAME_TRIMMED =
            "CHECK (name = BTRIM(name, E' \\t\\n\\r\\f\\u000B\\u00A0\\u2007\\u202F') AND name <> '')";

    /** A row-writing key word, as a whole word, in any letter case. */
    private static final Pattern SEED_STATEMENT =
            Pattern.compile("\\b(INSERT|COPY|MERGE|VALUES)\\b", Pattern.CASE_INSENSITIVE);

    /** The migration's statements, comments stripped and whitespace collapsed to single spaces. */
    private static String statements;

    @BeforeAll
    static void readMigration() throws IOException {
        try (InputStream stream =
                EquipmentReferenceDataMigrationSqlTest.class.getClassLoader().getResourceAsStream(MIGRATION_PATH)) {
            assertThat(stream).as("the MP-724 migration must be on the classpath under db/migration").isNotNull();
            String sql = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            statements = Arrays.stream(sql.split("\n")).map(EquipmentReferenceDataMigrationSqlTest::withoutComment)
                    .collect(Collectors.joining(" ")).replaceAll("\\s+", " ").trim();
        }
    }

    private static String withoutComment(String line) {
        int comment = line.indexOf("--");
        return comment < 0 ? line : line.substring(0, comment);
    }

    @Test
    @DisplayName("creates the three tables and alters, drops and qualifies nothing")
    void migration_createsTheThreeTablesOnly() {
        assertThat(statements).contains("CREATE TABLE IF NOT EXISTS equipment_type (");
        assertThat(statements).contains("CREATE TABLE IF NOT EXISTS action (");
        assertThat(statements).contains("CREATE TABLE IF NOT EXISTS equipment (");
        assertThat(statements).doesNotContain("ALTER TABLE");
        assertThat(statements).doesNotContain("DROP ");
        assertThat(statements).doesNotContain("public.");
    }

    /**
     * AC7: the three lists are empty after the migration. SQL key words are case-insensitive, so the match is too, and
     * it covers every statement shape that writes rows ({@code INSERT}, {@code COPY}, {@code MERGE}) plus a bare
     * {@code VALUES} list. Whole words only, so a column or constraint name merely containing one of them would not
     * trip it.
     */
    @Test
    @DisplayName("seeds no rows - no INSERT, COPY, MERGE or VALUES in any letter case (AC7)")
    void migration_seedsNoRows() {
        assertThat(statements).doesNotContainPattern(SEED_STATEMENT);
    }

    @Test
    @DisplayName("declares the three unique constraints, per site for equipment")
    void migration_declaresTheUniqueConstraints() {
        assertThat(statements).contains("CONSTRAINT uq_equipment_type_name UNIQUE (name)");
        assertThat(statements).contains("CONSTRAINT uq_action_name UNIQUE (name)");
        assertThat(statements).contains("CONSTRAINT uq_equipment_site_name UNIQUE (site_id, name)");
    }

    @Test
    @DisplayName("declares both foreign keys with ON DELETE RESTRICT")
    void migration_declaresTheForeignKeys() {
        assertThat(statements).contains("CONSTRAINT fk_equipment_equipment_type FOREIGN KEY (equipment_type_id) "
                + "REFERENCES equipment_type(id) ON DELETE RESTRICT");
        assertThat(statements)
                .contains("CONSTRAINT fk_equipment_site FOREIGN KEY (site_id) REFERENCES site(id) ON DELETE RESTRICT");
    }

    @Test
    @DisplayName("declares the trimmed / non-empty name CHECK on each of the three tables")
    void migration_declaresTheNameChecks() {
        assertThat(statements).contains("CONSTRAINT chk_equipment_type_name_trimmed " + NAME_TRIMMED);
        assertThat(statements).contains("CONSTRAINT chk_action_name_trimmed " + NAME_TRIMMED);
        assertThat(statements).contains("CONSTRAINT chk_equipment_name_trimmed " + NAME_TRIMMED);
    }

    @Test
    @DisplayName("creates the equipment-type lookup index")
    void migration_createsTheTypeIndex() {
        assertThat(statements).contains(
                "CREATE INDEX IF NOT EXISTS idx_equipment_equipment_type_id ON equipment (equipment_type_id)");
    }
}
