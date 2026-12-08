package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAnalysisType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link BatchAnalysisType} reference data (MP-689).
 *
 * @since 4.5
 */
@Repository
public interface BatchAnalysisTypeRepository extends JpaRepository<BatchAnalysisType, UUID> {

    /**
     * Finds a batch analysis type by its code.
     *
     * <p>
     * The write path resolves the type by code rather than by id, matching the mock contract in which an analysis
     * carries {@code type: "INCOMING_CONTROL"}. {@code uq_batch_analysis_type_code} makes the lookup single-row.
     *
     * @param code the analysis type code
     * @return the type, if one exists with that code
     */
    Optional<BatchAnalysisType> findByCode(String code);

    /**
     * Checks whether a batch analysis type with the given code exists.
     *
     * @param code the analysis type code
     * @return {@code true} if a type with that code exists
     */
    boolean existsByCode(String code);

    /**
     * Checks whether another batch analysis type already holds the given code.
     *
     * @param code the analysis type code
     * @param id the ID to exclude (the type being updated)
     * @return {@code true} if a different type already holds the code
     */
    boolean existsByCodeAndIdNot(String code, UUID id);
}
