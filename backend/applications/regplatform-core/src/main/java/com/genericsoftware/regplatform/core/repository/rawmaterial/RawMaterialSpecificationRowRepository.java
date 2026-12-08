package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationRow;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Spring Data JPA repository for {@link RawMaterialSpecificationRow} entities.
 *
 * @since 4.2
 */
@Repository
public interface RawMaterialSpecificationRowRepository extends JpaRepository<RawMaterialSpecificationRow, UUID> {

    /**
     * Checks whether a specification row belongs to a given version.
     *
     * @param id the row ID
     * @param versionId the version ID
     * @return {@code true} if the row belongs to the version
     */
    boolean existsByIdAndVersionId(UUID id, UUID versionId);

    /**
     * Checks whether any specification row references the given {@link AnalysisDefinition}.
     *
     * <p>
     * Used by {@code AnalysisDefinitionService} to lock a definition's {@code name} (and, historically,
     * {@code resultType}) once it is referenced by at least one row — {@code resultType} is not present on
     * {@code UpdateAnalysisDefinitionRequest} at all, so it is already immutable by construction.
     * </p>
     *
     * @param analysisDefinitionId the analysis definition ID
     * @return {@code true} if at least one row references the definition
     */
    boolean existsByAnalysisDefinitionId(UUID analysisDefinitionId);

    /**
     * Checks whether a version already carries a row for the given {@link AnalysisDefinition}.
     *
     * <p>
     * Backs the service-layer pre-check for {@code uq_rm_spec_row_version_analysis}, so a repeated definition surfaces
     * as a 409 naming the definition instead of a raw constraint violation.
     * </p>
     *
     * @param versionId the specification version ID
     * @param analysisDefinitionId the analysis definition ID
     * @return {@code true} if the version already has a row for that definition
     */
    boolean existsByVersionIdAndAnalysisDefinitionId(UUID versionId, UUID analysisDefinitionId);
}
