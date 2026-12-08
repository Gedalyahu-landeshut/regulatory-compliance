package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.genericsoftware.regplatform.core.validation.ValidProductType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for creating a new raw material.
 *
 * <p>
 * Commercial name must be unique across the entire system.
 *
 * <p>
 * Description fields are optional and will be used to create the RawMaterialDescription if any are provided. If any of
 * {@code description}, {@code productTypeId}, or {@code launchDate} are provided, a RawMaterialDescription entity will
 * be automatically created in the same transaction as the RawMaterial.
 *
 * <p>
 * <strong>Internal status contract:</strong> {@code internalStatusId} is optional. When it is omitted or sent as
 * {@code null}, the new raw material gets the internal status flagged as the default for new raw materials, and
 * creation is refused when no status is flagged. When it is given, the raw material gets that status instead: an
 * unknown ID is refused with 404 and an inactive status is refused with 400. In every refused case nothing is written.
 *
 * <p>
 * Validation constraints:
 * <ul>
 * <li>{@code commercialName}: Required, 1-200 characters, must be unique</li>
 * <li>{@code description}: Optional, max 2000 characters</li>
 * <li>{@code productTypeId}: Optional, must reference existing ProductType</li>
 * <li>{@code launchDate}: Optional, no specific constraints</li>
 * <li>{@code internalStatusId}: Optional, must reference an existing, active InternalStatus</li>
 * </ul>
 *
 * @param commercialName the unique commercial name (mandatory, 1-200 chars)
 * @param description the detailed description of the raw material (optional, max 2000 chars)
 * @param productTypeId the ID of the product type (optional, must exist, references ProductType)
 * @param launchDate the launch date of the raw material (optional)
 * @param internalStatusId the ID of the internal status to assign (optional; omitted or {@code null} means the default
 * status for new raw materials)
 * @since 1.0
 */
public record CreateRawMaterialRequest(
        @NotBlank(message = "{validation.commercial.name.required}") @Size(min = 1, max = 200,
                message = "{validation.commercial.name.size}") String commercialName,

        @Size(max = 2000, message = "{validation.description.size}") String description,

        @ValidProductType UUID productTypeId,

        LocalDate launchDate,

        @Schema(description = "Internal status to give the new raw material. Omitted or null: the status flagged as "
                + "the default for new raw materials is used, and creation is refused when there is none. "
                + "Given: that status is used; an unknown ID returns 404 and an inactive status returns 400. "
                + "Nothing is created when the request is refused.") UUID internalStatusId) {
}
