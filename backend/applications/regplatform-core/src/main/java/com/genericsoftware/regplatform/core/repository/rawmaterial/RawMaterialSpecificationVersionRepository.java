package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialSpecificationVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link RawMaterialSpecificationVersion} entities.
 *
 * @since 4.2
 */
@Repository
public interface RawMaterialSpecificationVersionRepository
        extends JpaRepository<RawMaterialSpecificationVersion, UUID> {

    /**
     * Returns all specification versions for a given raw material, ordered by version number descending.
     *
     * @param rawMaterialId the raw material ID
     * @return list of versions
     */
    List<RawMaterialSpecificationVersion> findByRawMaterialIdOrderByVersionNumberDesc(UUID rawMaterialId);

    /**
     * Returns the maximum version number for a raw material, or {@link Optional#empty()} if none exist.
     *
     * @param rawMaterialId the raw material ID
     * @return optional maximum version number
     */
    @Query("SELECT MAX(v.versionNumber) FROM RawMaterialSpecificationVersion v WHERE v.rawMaterial.id = :rawMaterialId")
    Optional<Integer> findMaxVersionNumberByRawMaterialId(@Param("rawMaterialId") UUID rawMaterialId);

    /**
     * Checks whether a specification version belongs to a given raw material.
     *
     * @param id the version ID
     * @param rawMaterialId the raw material ID
     * @return {@code true} if the version belongs to the raw material
     */
    boolean existsByIdAndRawMaterialId(UUID id, UUID rawMaterialId);
}
