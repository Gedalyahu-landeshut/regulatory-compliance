package com.genericsoftware.regplatform.core.dto.formula;

import java.util.Map;
import java.util.UUID;

/**
 * Every operating procedure of one formula in ONE answer (MP-723): the general procedure, the procedure of each phase
 * and the short instruction of each line.
 *
 * <p>
 * The three texts are read together because the composition grid renders them together - one read populates the
 * formula-level editor, every phase header and every line. The three write routes answer with this same object, so a
 * save needs no second read.
 *
 * <p>
 * <strong>The maps are keyed by the phase's and the line's id, never by the phase label.</strong> The label is exactly
 * what AC6's rename changes, and a procedure must survive it; keying by id also means a reorder, a drag and a change of
 * a line's phase cell all leave a text where it was, because none of them change the row's identity.
 *
 * <p>
 * <strong>A row with no text is absent from its map</strong> rather than present with an empty string. That is what
 * lets the grid style "this phase has a procedure" from the answer alone, with no second flag and no derived column.
 * The general text is the one exception: it is always present, served as {@code ""} when it is not set, because there
 * is exactly one of it.
 *
 * @param formulaId the formula these procedures belong to
 * @param general the formula's general procedure, {@code ""} when not set
 * @param byPhaseId phase id to that phase's procedure; a phase with no procedure is absent
 * @param byLineId line id to that line's instruction; a line with no instruction is absent
 * @since 1.0
 */
public record FormulaProceduresResponse(UUID formulaId, String general, Map<UUID, String> byPhaseId,
        Map<UUID, String> byLineId) {
}
