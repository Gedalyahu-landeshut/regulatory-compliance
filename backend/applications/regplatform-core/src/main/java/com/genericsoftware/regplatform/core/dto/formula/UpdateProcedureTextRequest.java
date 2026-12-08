package com.genericsoftware.regplatform.core.dto.formula;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request DTO for one free-text operating procedure (MP-723): the formula's general procedure, one phase's procedure or
 * one line's short instruction. The same body serves all three writes, because all three are one text and nothing else.
 *
 * <p>
 * <strong>Contract: the text is written as sent, and an absent, {@code null} or blank text CLEARS it.</strong> This is
 * the {@code backend/CLAUDE.md} "clearable field" carve-out rather than the house {@code Optional<T>} partial-update
 * convention, and the reason is exact: a procedure must be erasable, and {@code Optional<T>} cannot express that -
 * Jackson maps both an omitted key and an explicit JSON {@code null} to {@code Optional.empty()}, so the usual
 * {@code ifPresent} would silently discard the clear. The carve-out is legal here because this record has exactly one
 * component and the only caller, the procedures editor, always sends it.
 *
 * <p>
 * Three consequences a client cannot infer from the type:
 * <ul>
 * <li><strong>There is no length limit</strong> - no {@code @Size} here, no column length in the schema, no client cap.
 * AC13 forbids one, matching the formula's Notes field.</li>
 * <li>A blank or whitespace-only text is stored as {@code NULL} and read back as {@code ""}, so "not set" has one
 * spelling on the wire and one in the database.</li>
 * <li>A text that is not blank is stored <strong>unchanged</strong>, leading and trailing whitespace included: the
 * newlines and indentation of a multi-step procedure are the author's, not noise to normalise.</li>
 * </ul>
 *
 * @param text the procedure text; {@code null}, absent or blank clears it, anything else is stored verbatim
 * @since 1.0
 */
@Schema(description = "One free-text operating procedure. The text is stored exactly as sent and has no length limit; "
        + "an omitted, null or blank text clears it, and a cleared text reads back as an empty string.")
public record UpdateProcedureTextRequest(@Schema(description = "The procedure text. Null or blank clears it.",
        example = "Heat phase A to 75 °C under gentle stirring.") String text) {
}
