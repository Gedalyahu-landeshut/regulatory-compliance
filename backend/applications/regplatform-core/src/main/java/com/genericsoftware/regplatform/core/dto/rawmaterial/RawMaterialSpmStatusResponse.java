package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for RawMaterialSpmStatus linking entity.
 *
 * @param id the unique identifier
 * @param rawMaterialId the raw material ID
 * @param spmStatusId the SPM status ID
 * @param spmStatusResponse nested SPM status details
 * @param statusJustification brief explanation of the rationale behind the selected SPM status
 * @param assessmentMethod methodology used to assess the presence or absence of microplastics
 * @param results summary of test outcomes or analytical findings
 * @param createdDate timestamp when the assessment was created (UTC)
 * @param modifiedDate timestamp when the assessment was last modified (UTC)
 * @param createdBy username of the user who created the assessment
 * @param modifiedBy username of the user who last modified the assessment
 * @since 1.0
 */
public record RawMaterialSpmStatusResponse(UUID id, UUID rawMaterialId, UUID spmStatusId,
        SpmStatusResponse spmStatusResponse, String statusJustification, String assessmentMethod, String results,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
