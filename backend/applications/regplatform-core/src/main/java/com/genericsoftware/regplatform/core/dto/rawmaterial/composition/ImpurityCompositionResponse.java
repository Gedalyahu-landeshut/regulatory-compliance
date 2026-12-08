package com.genericsoftware.regplatform.core.dto.rawmaterial.composition;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for impurity composition entries.
 *
 * <p>
 * Contains complete information about an impurity entry including metadata from the reference impurity, concentration
 * data, audit trail, and auto-populated restriction tags.
 *
 * @param id the impurity composition ID (UUID)
 * @param impurityId the reference impurity ID
 * @param impurityName the name of the impurity from the reference table
 * @param casNumbers list of CAS numbers associated with this impurity
 * @param minConcentration minimum concentration (null if not specified)
 * @param maxConcentration maximum concentration (null if not specified)
 * @param concentrationUnit unit for concentration (PPM, PPB, PERCENT)
 * @param comment optional comment
 * @param restrictionTags list of restriction list names (IFRA, SVHC, P65, etc.) - auto-populated
 * @param createdBy username of creator
 * @param createdDate creation timestamp (UTC)
 * @param modifiedBy username of last modifier
 * @param modifiedDate modification timestamp (UTC)
 * @since 1.0
 */
public record ImpurityCompositionResponse(UUID id, UUID impurityId, String impurityName, List<String> casNumbers,
        BigDecimal minConcentration, BigDecimal maxConcentration, ConcentrationUnit concentrationUnit, String comment,
        List<String> restrictionTags, String createdBy, ZonedDateTime createdDate, String modifiedBy,
        ZonedDateTime modifiedDate) {
}
