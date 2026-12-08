package com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial;

import java.util.Optional;

/**
 * Request DTO for partially updating an existing unit type.
 *
 * <p>
 * All fields are optional to support partial updates. Fields that are not provided (empty Optional) are left unchanged.
 *
 * @param code the new unique code
 * @param name the new descriptive name
 * @param active whether the unit type is active
 * @since 4.3
 */
public record UpdateUnitTypeRequest(Optional<String> code, Optional<String> name, Optional<Boolean> active) {
}
