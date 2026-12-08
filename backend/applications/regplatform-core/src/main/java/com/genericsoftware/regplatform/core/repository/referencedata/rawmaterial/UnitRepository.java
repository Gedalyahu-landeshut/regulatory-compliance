package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Unit entities.
 *
 * <p>
 * Provides database access methods for Unit reference data. Extends JpaRepository for standard CRUD operations and
 * defines custom query methods for specific lookups.
 *
 * @since 1.0
 */
@Repository
public interface UnitRepository extends JpaRepository<Unit, UUID> {

    /**
     * Finds a Unit by its unique code.
     *
     * @param code the unit code
     * @return an Optional containing the unit if found
     */
    Optional<Unit> findByCode(String code);

    /**
     * Checks if a Unit exists with the given code.
     *
     * @param code the unit code
     * @return true if a unit with the code exists, false otherwise
     */
    boolean existsByCode(String code);

    /**
     * Checks if a Unit with the given code exists, excluding a specific ID.
     *
     * <p>
     * Useful for update operations to verify code uniqueness without considering the current entity.
     *
     * @param code the unit code
     * @param id the unit ID to exclude
     * @return true if a unit with the code exists (excluding the specified ID), false otherwise
     */
    boolean existsByCodeAndIdNot(String code, UUID id);

    /**
     * Finds a Unit that is marked as default for a specific unit type.
     *
     * @param unitTypeId the unit type identifier
     * @return an Optional containing the default unit for the type if found
     */
    Optional<Unit> findByUnitTypeIdAndIsDefaultTrue(UUID unitTypeId);

    /**
     * Checks if a Unit with the given unit type is already marked as default.
     *
     * @param unitTypeId the unit type identifier
     * @return true if a default unit exists for the type, false otherwise
     */
    boolean existsByUnitTypeIdAndIsDefaultTrue(UUID unitTypeId);

    /**
     * Checks whether any Unit references the given unit type.
     *
     * <p>
     * Used to produce a precise business error instead of a raw {@code ON DELETE RESTRICT} FK violation when an in-use
     * unit type is deleted.
     *
     * @param unitTypeId the unit type identifier
     * @return true if at least one unit references the type
     */
    boolean existsByUnitTypeId(UUID unitTypeId);

    /**
     * Finds units by code or name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of units matching the search term
     */
    @Query("SELECT u FROM Unit u WHERE LOWER(u.code) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Unit> searchByCodeOrName(@Param("search") String search, Pageable pageable);
}
