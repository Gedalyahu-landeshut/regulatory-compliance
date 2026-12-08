package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.Optional;
import java.util.UUID;

/**
 * Request DTO for updating an existing raw material.
 *
 * <p>
 * All fields are optional to support partial updates. If a field is present, it will be updated; otherwise, the
 * existing value is retained.
 *
 * <p>
 * Supports updating chemical information fields including category, composition, origins, manufacturing process, and
 * starting compounds per US 4.1.1.
 *
 * @param commercialName the new unique commercial name (optional, max 200 chars)
 * @param chemicalCategoryId the UUID of the chemical category reference (optional)
 * @param chemicalCategoryComposition the chemical category composition description (optional, max 2000 chars)
 * @param detailsOfOrigins the details of origins description (optional, max 2000 chars)
 * @param manufacturingProcess the manufacturing process description (optional, max 2000 chars)
 * @param startingCompound the starting compound description (optional, max 2000 chars)
 * @since 1.0
 * @see com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial
 */
public record UpdateRawMaterialRequest(Optional<String> commercialName, Optional<UUID> chemicalCategoryId,
        Optional<String> chemicalCategoryComposition, Optional<String> detailsOfOrigins,
        Optional<String> manufacturingProcess, Optional<String> startingCompound) {
}
