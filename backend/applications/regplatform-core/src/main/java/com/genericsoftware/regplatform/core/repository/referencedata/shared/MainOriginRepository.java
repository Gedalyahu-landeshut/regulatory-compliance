package com.genericsoftware.regplatform.core.repository.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for MainOrigin entities.
 *
 * @since 4.1.1
 */
@Repository
public interface MainOriginRepository extends JpaRepository<MainOrigin, UUID> {

    /**
     * Finds a MainOrigin by its name.
     *
     * @param name the name to search for
     * @return an Optional containing the MainOrigin if found
     */
    Optional<MainOrigin> findByName(String name);

    /**
     * Checks if a MainOrigin exists with the given name.
     *
     * @param name the name to check
     * @return true if a MainOrigin with this name exists, false otherwise
     */
    boolean existsByName(String name);

    /**
     * Checks if a MainOrigin with the given name exists, excluding a specific ID.
     *
     * <p>
     * Useful for update operations to verify name uniqueness without considering the current entity being updated.
     *
     * @param name the name to check
     * @param id the ID to exclude from the search
     * @return true if another MainOrigin with this name exists, false otherwise
     */
    boolean existsByNameAndIdNot(String name, UUID id);

    /**
     * Finds main origins by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of main origins matching the search term
     */
    Page<MainOrigin> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
