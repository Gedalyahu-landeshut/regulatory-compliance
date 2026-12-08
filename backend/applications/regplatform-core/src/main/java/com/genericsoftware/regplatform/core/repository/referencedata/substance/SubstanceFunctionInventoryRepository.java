package com.genericsoftware.regplatform.core.repository.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceFunctionInventory;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * Repository for managing SubstanceFunctionInventory entities.
 *
 * @since 1.0
 */
@Repository
public interface SubstanceFunctionInventoryRepository
        extends JpaRepository<SubstanceFunctionInventory, UUID>, JpaSpecificationExecutor<SubstanceFunctionInventory> {

    /**
     * Finds a substance function inventory by name.
     *
     * @param name inventory name
     * @return SubstanceFunctionInventory if found
     */
    Optional<SubstanceFunctionInventory> findByName(String name);

    /**
     * Checks if a substance function inventory with the given name exists.
     *
     * @param name inventory name
     * @return true if exists
     */
    boolean existsByName(String name);

    /**
     * Checks if a substance function inventory with the given name exists, excluding a specific ID.
     *
     * @param name inventory name
     * @param id inventory ID to exclude
     * @return true if exists
     */
    boolean existsByNameAndIdNot(String name, UUID id);

    /**
     * Finds substance function inventories by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of substance function inventories matching the search term
     */
    Page<SubstanceFunctionInventory> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
