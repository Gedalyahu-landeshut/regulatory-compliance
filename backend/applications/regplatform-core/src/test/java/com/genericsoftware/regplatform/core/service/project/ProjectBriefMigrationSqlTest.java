package com.genericsoftware.regplatform.core.service.project;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the TEXT of {@code V20261024_111845_729_01__add_project_brief_pricing_samples_and_documents.sql} (MP-729), on
 * the model of {@code config/PremixLineMigrationSqlTest}.
 *
 * <p>
 * <strong>Why this test exists: no test harness in this repository runs Flyway.</strong> The H2 and PostgreSQL test
 * profiles build their schema from the entity annotations with Flyway disabled, so this migration's statements - and
 * the unit-type rows {@link ProjectService} matches sample units against BY CODE - are first executed at application
 * startup. A seed whose code drifted from {@link ProjectService#SAMPLE_QUANTITY_UNIT_TYPE_CODE} would make every sample
 * quantity unit a "wrong type" 400 in production while every test stayed green. This test reads the migrations off the
 * classpath and pins the codes and the five {@code chk_project_*} constraints.
 *
 * <p>
 * <strong>It verifies text, not behaviour</strong> - nothing here connects to a database. Comments are stripped first:
 * every constraint name and both codes also appear in the migration's header comments, so asserting against the raw
 * text would pass on a comment alone.
 *
 * @see ProjectService
 * @since 1.0
 */
@DisplayName("MP-729 project brief migration content")
class ProjectBriefMigrationSqlTest {

    private static final String MIGRATION_DIRECTORY = "db/migration/";
    private static final String MIGRATION_PATH =
            MIGRATION_DIRECTORY + "V20261024_111845_729_01__add_project_brief_pricing_samples_and_documents.sql";
    private static final Pattern PROJECT_CHECK_NAME = Pattern.compile("ADD CONSTRAINT (chk_project_\\w+) CHECK");

    /** The MP-729 migration's statements, comments stripped and whitespace collapsed to single spaces. */
    private static String statements;

    /** Every migration's statements, the same way, for the rows seeded before MP-729. */
    private static List<String> allMigrations;

    @BeforeAll
    static void readMigrations() throws IOException {
        try (InputStream stream =
                ProjectBriefMigrationSqlTest.class.getClassLoader().getResourceAsStream(MIGRATION_PATH)) {
            assertThat(stream).as("the MP-729 migration must be on the classpath under db/migration").isNotNull();
            statements = normalise(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        }
        Resource[] resources =
                new PathMatchingResourcePatternResolver().getResources("classpath*:" + MIGRATION_DIRECTORY + "*.sql");
        allMigrations = Arrays.stream(resources).map(ProjectBriefMigrationSqlTest::read)
                .map(ProjectBriefMigrationSqlTest::normalise).toList();
    }

    private static String read(Resource resource) {
        try (InputStream stream = resource.getInputStream()) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read migration " + resource, ex);
        }
    }

    private static String normalise(String sql) {
        return Arrays.stream(sql.split("\n")).map(ProjectBriefMigrationSqlTest::withoutComment)
                .collect(Collectors.joining(" ")).replaceAll("\\s+", " ").trim();
    }

    private static String withoutComment(String line) {
        int comment = line.indexOf("--");
        return comment < 0 ? line : line.substring(0, comment);
    }

    @Test
    @DisplayName("seeds the sample-quantity unit type under the very code ProjectService requires, guarded per tenant")
    void migration_seedsCountUnitType_when_absent() {
        String code = ProjectService.SAMPLE_QUANTITY_UNIT_TYPE_CODE;

        assertThat(code).isEqualTo("COUNT");
        assertThat(statements).contains("INSERT INTO unit_type (id, code, name, active) SELECT gen_random_uuid(), '"
                + code + "', 'Count', TRUE WHERE NOT EXISTS (SELECT 1 FROM unit_type WHERE code = '" + code + "')");
    }

    @Test
    @DisplayName("the bulk-weight unit type ProjectService requires is seeded by an earlier migration and never deleted")
    void migrations_seedWeightUnitType_when_bulkWeightUnitRequired() {
        String code = ProjectService.BULK_WEIGHT_UNIT_TYPE_CODE;

        assertThat(code).isEqualTo("WEIGHT");
        assertThat(allMigrations).as("a migration inserting the %s unit type", code)
                .anyMatch(sql -> sql.contains("INSERT INTO unit_type (id, code, name, active) VALUES")
                        && sql.contains("(gen_random_uuid(), '" + code + "', 'Weight', TRUE)"));
        assertThat(allMigrations).noneMatch(sql -> sql.contains("DELETE FROM unit_type"));
    }

    @Test
    @DisplayName("declares exactly the five chk_project_* constraints, each with its NULL guards")
    void migration_declaresTheFiveProjectChecks() {
        Matcher names = PROJECT_CHECK_NAME.matcher(statements);
        Set<String> declared = names.results().map(match -> match.group(1)).collect(Collectors.toSet());

        assertThat(declared).containsExactlyInAnyOrder("chk_project_price_target_currency",
                "chk_project_sample_quantity_unit", "chk_project_bulk_weight_unit",
                "chk_project_price_targets_non_negative", "chk_project_sample_amounts_non_negative");
        assertThat(statements).contains("ADD CONSTRAINT chk_project_price_target_currency CHECK ( "
                + "currency_code IS NOT NULL OR (cost_price_target IS NULL AND distributor_price_target IS NULL "
                + "AND retail_price_target IS NULL))");
        assertThat(statements).contains("ADD CONSTRAINT chk_project_sample_quantity_unit CHECK ( "
                + "(sample_quantity IS NULL OR sample_quantity_unit_id IS NOT NULL) "
                + "AND (sample_quantity_unit_id IS NULL OR sample_quantity IS NOT NULL))");
        assertThat(statements).contains("ADD CONSTRAINT chk_project_bulk_weight_unit CHECK ( "
                + "(bulk_weight IS NULL OR bulk_weight_unit_id IS NOT NULL) "
                + "AND (bulk_weight_unit_id IS NULL OR bulk_weight IS NOT NULL))");
        assertThat(statements).contains("ADD CONSTRAINT chk_project_price_targets_non_negative CHECK ( "
                + "(cost_price_target IS NULL OR cost_price_target >= 0) "
                + "AND (distributor_price_target IS NULL OR distributor_price_target >= 0) "
                + "AND (retail_price_target IS NULL OR retail_price_target >= 0))");
        assertThat(statements).contains("ADD CONSTRAINT chk_project_sample_amounts_non_negative CHECK ( "
                + "(sample_quantity IS NULL OR sample_quantity >= 0) AND (bulk_weight IS NULL OR bulk_weight >= 0))");
    }
}
