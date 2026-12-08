package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for {@link UnitType} reference data.
 *
 * @since 4.3
 */
@Repository
public interface UnitTypeRepository extends JpaRepository<UnitType, UUID> {

    /**
     * Finds a UnitType by its unique code.
     *
     * @param code the unit type code
     * @return an Optional containing the unit type if found
     */
    Optional<UnitType> findByCode(String code);

    /**
     * Checks if a UnitType exists with the given code.
     *
     * @param code the unit type code
     * @return true if a unit type with the code exists, false otherwise
     */
    boolean existsByCode(String code);

    /**
     * Checks if a UnitType with the given code exists, excluding a specific ID.
     *
     * @param code the unit type code
     * @param id the unit type ID to exclude
     * @return true if another unit type with the code exists, false otherwise
     */
    boolean existsByCodeAndIdNot(String code, UUID id);

    /**
     * Finds unit types by code or name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of unit types matching the search term
     */
    @Query("SELECT ut FROM UnitType ut WHERE LOWER(ut.code) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(ut.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<UnitType> searchByCodeOrName(@Param("search") String search, Pageable pageable);

    /**
     * Finds unit types whose code is one of the given codes (exact, case-insensitive).
     *
     * <p>
     * Distinct from {@link #searchByCodeOrName}, which is a fuzzy single-term match: callers that need a known set —
     * the pricing screens, which only ever price per weight or volume — ask for exactly those codes so the server
     * returns the short list rather than the client fetching every type and discarding most of them.
     *
     * @param codes the unit type codes to match, compared lower-case
     * @param pageable pagination information
     * @return a page of unit types whose code is in {@code codes}
     */
    @Query("SELECT ut FROM UnitType ut WHERE LOWER(ut.code) IN :codes")
    Page<UnitType> findByCodeIn(@Param("codes") Collection<String> codes, Pageable pageable);
}
