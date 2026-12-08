package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for updating a Site (partial update support).
 *
 * @param code the site code (optional)
 * @param name the site name (optional)
 * @param active whether the site is active (optional)
 * @since 1.0
 */
public record UpdateSiteRequest(Optional<String> code, Optional<String> name, Optional<Boolean> active) {
}
