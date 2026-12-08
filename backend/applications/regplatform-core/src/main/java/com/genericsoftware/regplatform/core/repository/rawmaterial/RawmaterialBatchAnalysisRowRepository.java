package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatchAnalysisRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Spring Data JPA repository for {@link RawmaterialBatchAnalysisRow} entities (MP-689).
 *
 * <p>
 * Result rows are always written and read through their parent analysis, so this repository exists for the two
 * {@code ON DELETE RESTRICT} pre-checks the new foreign keys oblige: without them, deleting an analysis definition or a
 * unit that a recorded analysis pins surfaces as an opaque {@code DataIntegrityViolationException}, i.e. a 500, instead
 * of a precise 409 naming what is in use.
 *
 * @since 4.5
 */
@Repository
public interface RawmaterialBatchAnalysisRowRepository extends JpaRepository<RawmaterialBatchAnalysisRow, UUID> {

    /**
     * Checks whether any recorded result row references an analysis definition.
     *
     * @param analysisDefinitionId the analysis definition ID
     * @return {@code true} if at least one result row references the definition
     */
    boolean existsByAnalysisDefinitionId(UUID analysisDefinitionId);

    /**
     * Checks whether any recorded result row pins a unit.
     *
     * @param unitId the unit ID
     * @return {@code true} if at least one result row pins the unit
     */
    boolean existsByUnitId(UUID unitId);
}
