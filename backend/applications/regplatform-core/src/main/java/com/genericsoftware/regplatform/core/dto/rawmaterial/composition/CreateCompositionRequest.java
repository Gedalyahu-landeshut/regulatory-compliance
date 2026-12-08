package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

/**
 * Request DTO for creating a new composition version for a raw material.
 *
 * <p>
 * Used when initializing a new composition or creating a new version. The version comment is optional for the first
 * version (V1) but mandatory for subsequent versions; the requirement for V2+ is enforced in
 * {@code RawMaterialCompositionService#createNewVersion}.
 *
 * @param versionComment optional comment for V1, mandatory for V2+ (validated in service layer)
 * @since 1.0
 */
public record CreateCompositionRequest(String versionComment) {
}
