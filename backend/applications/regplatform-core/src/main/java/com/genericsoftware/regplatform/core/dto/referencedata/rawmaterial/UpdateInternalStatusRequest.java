package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Optional;

/**
 * Request DTO for updating an InternalStatus (partial update support).
 *
 * <p>
 * <strong>Contract:</strong> a field that is omitted <em>or sent as {@code null}</em> is left unchanged; only a value
 * changes it. To turn a flag off, send {@code false}.
 *
 * <p>
 * Rules on {@code defaultForNewRawMaterial} (MP-706), applied by the service:
 * <ul>
 * <li>setting it to {@code true} removes the flag from the status that was the default before, in the same transaction,
 * so there is always at most one default;</li>
 * <li>the default must be active: making an inactive status the default, or deactivating the default status, is
 * refused;</li>
 * <li>setting it to {@code false} on the default is allowed; new raw materials then cannot be created until an
 * administrator chooses another default.</li>
 * </ul>
 *
 * @param code the internal status code (optional)
 * @param color the internal status color as hex code (optional)
 * @param active whether the internal status is active (optional)
 * @param usableInFormula whether a raw material with this status may be used in a formula composition (optional)
 * @param defaultForNewRawMaterial whether this status is the one new raw materials get (optional)
 * @since 1.0
 */
@Schema(description = "Partial update of an internal status: an omitted or null field is left unchanged. "
        + "Setting defaultForNewRawMaterial to true removes it from the previous default status. "
        + "The default status must be active.")
public record UpdateInternalStatusRequest(Optional<String> code, Optional<String> color, Optional<Boolean> active,
        @Schema(description = "Whether a raw material with this status may be used in a formula composition. "
                + "Omitted or null leaves it unchanged.") Optional<Boolean> usableInFormula,
        @Schema(description = "Whether new raw materials get this status. true removes it from the previous default; "
                + "refused when the status is inactive. Omitted or null leaves it unchanged.") Optional<Boolean> defaultForNewRawMaterial) {
}
