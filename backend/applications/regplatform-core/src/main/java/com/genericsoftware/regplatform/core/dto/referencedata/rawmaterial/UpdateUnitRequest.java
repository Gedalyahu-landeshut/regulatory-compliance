package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating an existing unit.
 *
 * <p>
 * All fields are optional to support partial updates. Fields that are not provided (empty Optional) will not be
 * modified.
 *
 * @param code the new code for the unit
 * @param name the new descriptive name
 * @param unitTypeId the new {@code unit_type} reference-data category
 * @param isDefault the new default flag status
 * @param active whether the unit is active (optional)
 * @since 1.0
 */
public record UpdateUnitRequest(Optional<String> code, Optional<String> name, Optional<UUID> unitTypeId,
        Optional<Boolean> isDefault, Optional<Boolean> active) {
}
