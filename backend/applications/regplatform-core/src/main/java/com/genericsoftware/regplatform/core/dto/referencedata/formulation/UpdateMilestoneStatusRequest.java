package com.genericsoftware.regplatform.core.dto.referencedata.formulation;

import java.util.Optional;

/**
 * Request DTO for updating a MilestoneStatus (partial update support).
 *
 * @since 1.0
 */
public record UpdateMilestoneStatusRequest(Optional<String> name, Optional<Boolean> active) {
}
