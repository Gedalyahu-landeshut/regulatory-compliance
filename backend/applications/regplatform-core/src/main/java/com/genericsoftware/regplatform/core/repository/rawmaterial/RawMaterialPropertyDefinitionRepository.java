package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialPropertyDefinition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for RawMaterialPropertyDefinition entities.
 *
 * @since 1.0
 */
@Repository
public interface RawMaterialPropertyDefinitionRepository extends JpaRepository<RawMaterialPropertyDefinition, UUID> {

    /**
     * Finds a RawMaterialPropertyDefinition by its name.
     *
     * @param name the name to search for
     * @return an Optional containing the RawMaterialPropertyDefinition if found
     */
    Optional<RawMaterialPropertyDefinition> findByName(String name);

    /**
     * Checks if a RawMaterialPropertyDefinition exists with the given name.
     *
     * @param name the name to check
     * @return true if a RawMaterialPropertyDefinition with this name exists, false otherwise
     */
    boolean existsByName(String name);

    /**
     * Checks if a RawMaterialPropertyDefinition with the given name exists, excluding a specific ID.
     *
     * <p>
     * Useful for update operations to verify name uniqueness without considering the current entity being updated.
     *
     * @param name the name to check
     * @param id the ID to exclude from the search
     * @return true if another RawMaterialPropertyDefinition with this name exists, false otherwise
     */
    boolean existsByNameAndIdNot(String name, UUID id);

    /**
     * Finds property definitions by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of property definitions matching the search term
     */
    Page<RawMaterialPropertyDefinition> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
