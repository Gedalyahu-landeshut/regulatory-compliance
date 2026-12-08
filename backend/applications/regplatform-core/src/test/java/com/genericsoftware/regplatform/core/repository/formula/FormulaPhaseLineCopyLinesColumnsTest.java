package com.genericsoftware.regplatform.core.repository.formula;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.Query;

import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the explicit column list of {@link FormulaPhaseLineRepository#copyLines(UUID, UUID, String, ZonedDateTime)}
 * (MP-691, design section 7).
 *
 * <p>
 * <strong>Why a TEXT test: the statement cannot be executed by any test harness here.</strong> {@code copyLines} and
 * {@code FormulaPhaseRepository#copyPhases} are native statements casting to {@code TIMESTAMPTZ}, an alias H2 2.x does
 * not know, so they have been PostgreSQL-only since MP-690 wrote them; the only Postgres harness in the repository
 * needs Docker. The regression this guards is silent and expensive: an {@code INSERT ... SELECT} with an explicit
 * column list cannot know about a column added later, so leaving {@code premix_formula_id} out would turn every pre-mix
 * line of a duplicated formula into an EMPTY line - both references {@code NULL}, a row every constraint accepts - and
 * drop the "Not included" pair with it.
 *
 * <p>
 * It asserts text, not behaviour: that the pre-mix reference and the "Not included" FLAG are both inserted and
 * selected, that the exclusion LEVEL is inserted as {@code NULL} rather than read from the source, that the lot and the
 * batch are still not read either (MP-690 AC10), and that the two lists are the same length, which is the one mistake
 * PostgreSQL would catch for us at run time.
 *
 * @since 1.0
 */
@DisplayName("copyLines column list")
class FormulaPhaseLineCopyLinesColumnsTest {

    private static String statement;
    private static List<String> insertedColumns;
    private static List<String> selectedExpressions;

    @BeforeAll
    static void readTheStatement() throws NoSuchMethodException {
        Query query = FormulaPhaseLineRepository.class
                .getMethod("copyLines", UUID.class, UUID.class, String.class, ZonedDateTime.class)
                .getAnnotation(Query.class);
        assertThat(query).as("copyLines must still be a native @Query").isNotNull();
        statement = query.value().replaceAll("\\s+", " ").trim();

        String columnList = statement.substring(statement.indexOf('(') + 1, statement.indexOf(')'));
        insertedColumns = Arrays.stream(columnList.split(",")).map(String::trim).toList();
        String selectList =
                statement.substring(statement.indexOf("SELECT ") + "SELECT ".length(), statement.indexOf(" FROM "));
        selectedExpressions = Arrays.stream(selectList.split(",")).map(String::trim).toList();
    }

    @Test
    @DisplayName("inserts the pre-mix reference and the Not included flag, read from the source line")
    void copyLines_carriesThePremixReferenceAndTheExclusionFlag() {
        assertThat(insertedColumns).contains("premix_formula_id", "not_included");
        assertThat(selectedExpressions).contains("l.premix_formula_id", "l.not_included");
    }

    /**
     * The duplicate is NOT a pre-mix - {@code FormulaService#create} hardcodes {@code isPremix(false)} on every new
     * formula, the duplicate path included - and a level on a formula that is not a pre-mix is the state rule S5 calls
     * invalid. Carrying it would make every ticked line of the copy permanently uneditable, because the grid's
     * full-replacement PUT resends the stored value and the service refuses it with
     * {@code exception.formula.line.not.included.level.not.premix}.
     */
    @Test
    @DisplayName("never carries the exclusion level: NULL is selected for it, as for the lot and the batch")
    void copyLines_selectsNullForTheExclusionLevel() {
        assertThat(insertedColumns).contains("not_included_level");
        assertThat(statement).doesNotContain("l.not_included_level");
    }

    @Test
    @DisplayName("still never reads the source line's lot nor its picked batch (MP-690 AC10)")
    void copyLines_leavesTheLotAndTheBatchUncopied() {
        assertThat(insertedColumns).contains("lot", "rawmaterial_batch_id");
        assertThat(statement).doesNotContain("l.lot").doesNotContain("l.rawmaterial_batch_id");
    }

    @Test
    @DisplayName("inserts exactly as many columns as the SELECT produces expressions")
    void copyLines_keepsTheTwoListsTheSameLength() {
        assertThat(insertedColumns).hasSameSizeAs(selectedExpressions);
    }
}
