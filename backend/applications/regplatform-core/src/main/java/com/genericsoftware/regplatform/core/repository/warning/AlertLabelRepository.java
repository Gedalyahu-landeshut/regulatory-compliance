package com.genericsoftware.regplatform.core.repository.warning;

import com.genericsoftware.regplatform.core.domain.warning.AlertLabel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data repository for AlertLabel entities.
 *
 * <p>
 * Provides CRUD and query methods for managing alert labels used in raw material warnings.
 *
 * @since 1.0
 */
@Repository
public interface AlertLabelRepository extends JpaRepository<AlertLabel, UUID> {

    /**
     * Checks if an alert label with the given name exists.
     *
     * @param name the name to check
     * @return true if exists, false otherwise
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Checks if an alert label with the given name exists, excluding a specific ID.
     *
     * @param name the name to check
     * @param id the ID to exclude from the check
     * @return true if exists (excluding the given ID), false otherwise
     */
    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    /**
     * Finds an alert label by its name (case-insensitive).
     *
     * @param name the name to search for
     * @return the matching alert label, if found
     */
    Optional<AlertLabel> findByNameIgnoreCase(String name);

    /**
     * Finds alert labels by name containing a search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of alert labels matching the search term
     */
    Page<AlertLabel> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
