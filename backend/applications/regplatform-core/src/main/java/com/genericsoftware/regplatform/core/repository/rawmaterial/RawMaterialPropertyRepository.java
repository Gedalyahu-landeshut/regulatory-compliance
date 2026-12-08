package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialProperty;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialPropertyId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data repository for RawMaterialProperty entities.
 *
 * <p>
 * Provides methods for persisting and querying raw material property assignments. Uses composite key
 * (RawMaterialPropertyId) to manage associations.
 *
 * @since 1.0
 */
@Repository
public interface RawMaterialPropertyRepository extends JpaRepository<RawMaterialProperty, RawMaterialPropertyId> {

    /**
     * Finds all property assignments for a specific raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return list of property assignments
     * @since 1.0
     */
    @Query("SELECT rmp FROM RawMaterialProperty rmp WHERE rmp.id.rawMaterialId = :rawMaterialId")
    List<RawMaterialProperty> findByRawMaterialId(@Param("rawMaterialId") UUID rawMaterialId);

    /**
     * Finds all raw materials that have a specific property.
     *
     * @param propertyId the property definition ID
     * @return list of property assignments
     * @since 1.0
     */
    @Query("SELECT rmp FROM RawMaterialProperty rmp WHERE rmp.id.rawMaterialPropertyDefinitionId = :propertyId")
    List<RawMaterialProperty> findByPropertyId(@Param("propertyId") UUID propertyId);

    /**
     * Checks if a specific raw material-property combination exists.
     *
     * @param rawMaterialId the raw material ID
     * @param propertyId the property definition ID
     * @return true if the assignment exists, false otherwise
     * @since 1.0
     */
    @Query("SELECT CASE WHEN COUNT(rmp) > 0 THEN true ELSE false END " + "FROM RawMaterialProperty rmp "
            + "WHERE rmp.id.rawMaterialId = :rawMaterialId "
            + "AND rmp.id.rawMaterialPropertyDefinitionId = :propertyId")
    boolean existsByRawMaterialIdAndPropertyId(@Param("rawMaterialId") UUID rawMaterialId,
            @Param("propertyId") UUID propertyId);

    /**
     * Deletes all property assignments for a specific raw material.
     *
     * @param rawMaterialId the raw material ID
     * @since 1.0
     */
    @Modifying
    @Query("DELETE FROM RawMaterialProperty rmp WHERE rmp.id.rawMaterialId = :rawMaterialId")
    void deleteByRawMaterialId(@Param("rawMaterialId") UUID rawMaterialId);

    /**
     * Deletes all property assignments for a specific property definition.
     *
     * @param propertyId the property definition ID
     * @since 1.0
     */
    @Modifying
    @Query("DELETE FROM RawMaterialProperty rmp WHERE rmp.id.rawMaterialPropertyDefinitionId = :propertyId")
    void deleteByPropertyId(@Param("propertyId") UUID propertyId);
}
