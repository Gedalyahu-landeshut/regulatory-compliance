package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for updating an existing raw material SPM status assessment.
 *
 * <p>
 * All fields are optional to support partial updates. Only provided fields will be updated; omitted fields will remain
 * unchanged.
 * </p>
 *
 * @since 1.0
 */
public record UpdateRawMaterialSpmStatusRequest(Optional<String> statusJustification, Optional<String> assessmentMethod,
        Optional<String> results) {
}
