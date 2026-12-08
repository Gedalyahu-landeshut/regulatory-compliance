package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialInternalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for RawmaterialInternalStatus entities.
 *
 * <p>
 * Provides data access methods for raw material and internal status associations.
 *
 * @since 1.0
 */
@Repository
public interface RawmaterialInternalStatusRepository extends JpaRepository<RawmaterialInternalStatus, UUID> {

    /**
     * Finds a raw material internal status by raw material ID.
     *
     * <p>
     * Since the relationship is 1:1, this returns at most one result.
     *
     * @param rawmaterialId the raw material ID
     * @return optional containing the raw material internal status if found
     */
    Optional<RawmaterialInternalStatus> findByRawmaterialId(UUID rawmaterialId);

    /**
     * Checks if a raw material internal status exists for the given raw material ID.
     *
     * @param rawmaterialId the raw material ID
     * @return true if a raw material internal status exists for the raw material
     */
    boolean existsByRawmaterialId(UUID rawmaterialId);

    /**
     * Returns a raw material's internal status code and {@code usableInFormula} flag as a flat projection - one query,
     * and none of the eager associations of {@link RawmaterialInternalStatus} are loaded. Backs the composition
     * eligibility rule (MP-690, MP-706).
     *
     * @param rawmaterialId the raw material id
     * @return the status code and flag, empty when the material has no status
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.rawmaterial.InternalStatusFormulaUseRow(
                   ist.code,
                   ist.usableInFormula)
            FROM RawmaterialInternalStatus rmis
            JOIN InternalStatus ist ON ist.id = rmis.internalStatusId
            WHERE rmis.rawmaterialId = :rawmaterialId
            """)
    Optional<InternalStatusFormulaUseRow> findFormulaUseByRawmaterialId(@Param("rawmaterialId") UUID rawmaterialId);
}
