package com.genericsoftware.regplatform.core.repository.warning;

import com.genericsoftware.regplatform.core.domain.warning.RawMaterialWarning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Spring Data repository for RawMaterialWarning entities.
 *
 * <p>
 * Provides CRUD and query methods for managing warnings assigned to raw materials.
 *
 * @since 1.0
 */
@Repository
public interface RawMaterialWarningRepository
        extends JpaRepository<RawMaterialWarning, UUID>, JpaSpecificationExecutor<RawMaterialWarning> {

    /**
     * Finds all warnings for a given raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return list of warnings for the raw material
     */
    List<RawMaterialWarning> findByRawMaterialId(UUID rawMaterialId);

    /**
     * Finds the warnings of several raw materials in ONE query, each with its alert label fetch-joined (MP-727).
     *
     * <p>
     * Backs the formula Screening tab, which needs every row's warnings at once: the alert label is to-one and
     * fetch-joined, so reading its id, name or {@code active} flag afterwards triggers no lazy load. The caller must
     * not pass an empty collection.
     *
     * @param rawMaterialIds the raw material ids, not empty
     * @return their warnings, alert label initialised, in no particular order
     */
    @Query("""
            SELECT w FROM RawMaterialWarning w
            JOIN FETCH w.alertLabel
            WHERE w.rawMaterial.id IN :rawMaterialIds
            """)
    List<RawMaterialWarning> findWithAlertLabelByRawMaterialIdIn(
            @Param("rawMaterialIds") Collection<UUID> rawMaterialIds);

    /**
     * Checks if a warning exists for the given raw material and alert label combination.
     *
     * @param rawMaterialId the raw material ID
     * @param alertLabelId the alert label ID
     * @return true if warning exists, false otherwise
     */
    boolean existsByRawMaterialIdAndAlertLabelId(UUID rawMaterialId, UUID alertLabelId);

    /**
     * Deletes a warning by raw material and alert label IDs.
     *
     * @param rawMaterialId the raw material ID
     * @param alertLabelId the alert label ID
     */
    void deleteByRawMaterialIdAndAlertLabelId(UUID rawMaterialId, UUID alertLabelId);
}
