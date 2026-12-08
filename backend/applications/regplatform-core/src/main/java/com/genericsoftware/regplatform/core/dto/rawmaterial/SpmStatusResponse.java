package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for SPM (Synthetic Polymer Microparticles) Status.
 *
 * @param id the unique identifier for the SPM status record
 * @param statusValue the SPM status value (e.g., "Banned", "Derogation 4A")
 * @param statusJustification brief explanation of the rationale behind the selected SPM status
 * @param assessmentMethod methodology used to assess the presence or absence of microplastics
 * @param results summary of test outcomes or analytical findings regarding microplastic content
 * @param active whether this SPM status record is active and available for selection
 * @param createdDate timestamp when the SPM status record was created (UTC)
 * @param modifiedDate timestamp when the SPM status record was last modified (UTC)
 * @param createdBy username of the user who created the record
 * @param modifiedBy username of the user who last modified the record
 * @since 1.0
 */
public record SpmStatusResponse(UUID id, String statusValue, String statusJustification, String assessmentMethod,
        String results, Boolean active, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy,
        String modifiedBy) {
}
