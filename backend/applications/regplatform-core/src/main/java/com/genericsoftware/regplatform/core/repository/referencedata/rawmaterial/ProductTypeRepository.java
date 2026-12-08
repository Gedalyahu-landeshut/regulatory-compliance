package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for ProductType entities.
 *
 * @since 1.0
 */
@Repository
public interface ProductTypeRepository extends JpaRepository<ProductType, UUID> {

    /**
     * Finds a ProductType by its name.
     *
     * @param name the name to search for
     * @return an Optional containing the ProductType if found
     */
    Optional<ProductType> findByName(String name);

    /**
     * Checks if a ProductType exists with the given name.
     *
     * @param name the name to check
     * @return true if a ProductType with this name exists, false otherwise
     */
    boolean existsByName(String name);

    /**
     * Checks if a ProductType with the given name exists, excluding a specific ID.
     *
     * <p>
     * Useful for update operations to verify name uniqueness without considering the current entity being updated.
     *
     * @param name the name to check
     * @param id the ID to exclude from the search
     * @return true if another ProductType with this name exists, false otherwise
     */
    boolean existsByNameAndIdNot(String name, UUID id);

    /**
     * Finds ProductTypes by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of product types matching the search term
     */
    Page<ProductType> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
