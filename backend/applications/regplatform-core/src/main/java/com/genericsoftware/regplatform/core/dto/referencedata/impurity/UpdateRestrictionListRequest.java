package com.genericsoftware.regplatform.core.dto.referencedata.impurity;

import jakarta.validation.constraints.Size;

import java.util.Optional;

/**
 * Request DTO for updating an existing restriction list (partial update).
 *
 * @param name Optional display name
 * @param description Optional description
 * @param active whether this restriction list is active and available for selection
 * @since 1.0
 */
public record UpdateRestrictionListRequest(
        Optional<@Size(max = 255, message = "{validation.restriction.list.name.size}") String> name,

        Optional<String> description, Optional<Boolean> active) {
}
