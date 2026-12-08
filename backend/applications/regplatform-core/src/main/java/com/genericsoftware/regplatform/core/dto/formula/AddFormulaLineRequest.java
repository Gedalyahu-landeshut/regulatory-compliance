package com.genericsoftware.regplatform.core.dto.formula;

import java.util.UUID;

/**
 * Request DTO for adding a line to a formula's composition (MP-690 AC3).
 *
 * <p>
 * The line is placed right after {@code afterLineId} when that line sits in the phase named {@code phase}; otherwise -
 * {@code afterLineId} null, or a line of another phase - it is appended at the end of the named phase. The phase is
 * found by its TRIMMED label and created at the end of the formula when it does not exist yet. A {@code null} phase
 * means the unnamed phase {@code ""}. The 255-character bound is enforced by the service so it is refused with its own
 * message.
 *
 * <p>
 * <strong>The new line is always EMPTY - it names no ingredient at all.</strong> Neither a raw material nor a pre-mix
 * is accepted here, and neither is the "Not included" pair: the product flow is "create an empty line, then fill it",
 * and the fill goes through {@code PUT /v1/formulas/&#123;id&#125;/lines/&#123;lineId&#125;}, the full-replacement
 * write where every eligibility, lot, pre-mix and exclusion rule already lives. MP-691 briefly accepted a pre-mix here
 * so the pick could create the row already holding its reference; no client ever sent it - {@code
 * api/formula-composition.ts#addFormulaLine} posts {@code afterLineId} and {@code phase} and nothing else - so the
 * branch was reachable only from tests and has been removed rather than left as an unwired second way to do the same
 * thing.
 *
 * @param afterLineId the line to insert after, or {@code null} to append to the phase
 * @param phase the phase label, trimmed by the service; {@code null} is treated as {@code ""}
 * @see UpdateFormulaLineRequest
 * @since 1.0
 */
public record AddFormulaLineRequest(UUID afterLineId, String phase) {
}
