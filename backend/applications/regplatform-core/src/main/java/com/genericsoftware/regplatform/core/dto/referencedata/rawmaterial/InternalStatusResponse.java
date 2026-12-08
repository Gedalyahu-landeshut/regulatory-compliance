package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for InternalStatus.
 *
 * @param id the unique identifier
 * @param code the internal status code
 * @param color the internal status color as hex code
 * @param active whether the internal status is active
 * @param usableInFormula whether a raw material with this status may be used in a formula composition (MP-706)
 * @param defaultForNewRawMaterial whether a new raw material gets this status when it is created; at most one status is
 * the default, and the default is always active (MP-706)
 * @param createdDate when the internal status was created
 * @param modifiedDate when the internal status was last modified
 * @param createdBy the user who created the internal status
 * @param modifiedBy the user who last modified the internal status
 * @since 1.0
 */
public record InternalStatusResponse(UUID id, String code, String color, Boolean active, Boolean usableInFormula,
        Boolean defaultForNewRawMaterial, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy,
        String modifiedBy) {
}
