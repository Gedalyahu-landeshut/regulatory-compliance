package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a Site.
 *
 * @param code the site code (required, max 100 characters)
 * @param name the site name (required, max 255 characters)
 * @since 1.0
 */
public record CreateSiteRequest(
        @NotBlank(message = "{validation.site.code.not.blank}") @Size(max = 100,
                message = "{validation.site.code.size}") String code,
        @NotBlank(message = "{validation.site.name.not.blank}") @Size(max = 255,
                message = "{validation.site.name.size}") String name) {
}
