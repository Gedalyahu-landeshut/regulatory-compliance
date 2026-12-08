package com.genericsoftware.regplatform.core.dto.warning;

import java.util.Optional;

/**
 * Request DTO for updating RawMaterialFTO (Freedom to Operate).
 *
 * <p>
 * All fields are optional for partial updates.
 *
 * @param ftoText optional new Freedom to Operate text content
 * @since 1.0
 */
public record UpdateFTORequest(Optional<String> ftoText) {
}
