package com.genericsoftware.regplatform.core.repository.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Spring Data JPA repository for {@link AnalysisDefinition} entities.
 *
 * @since 4.2
 */
@Repository
public interface AnalysisDefinitionRepository extends JpaRepository<AnalysisDefinition, UUID> {

    /**
     * Checks whether an analysis definition with the given name exists.
     *
     * @param name the name to check (case-sensitive)
     * @return {@code true} if a definition with this name exists
     */
    boolean existsByName(String name);

    /**
     * Checks whether an analysis definition with the given name exists, excluding a specific ID.
     *
     * @param name the name to check
     * @param id the ID to exclude (the current entity being updated)
     * @return {@code true} if another definition with this name exists
     */
    boolean existsByNameAndIdNot(String name, UUID id);

    /**
     * Finds analysis definitions whose name contains the given search term (case-insensitive).
     *
     * @param search the search term
     * @param pageable pagination information
     * @return a page of matching definitions
     */
    Page<AnalysisDefinition> findByNameIgnoreCaseContaining(String search, Pageable pageable);
}
