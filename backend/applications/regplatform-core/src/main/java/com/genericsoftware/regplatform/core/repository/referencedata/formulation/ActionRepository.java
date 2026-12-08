package com.genericsoftware.regplatform.core.repository.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Action;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for action reference data.
 *
 * @since 1.0
 */
@Repository
public interface ActionRepository extends JpaRepository<Action, UUID> {

    /**
     * Case-insensitive duplicate probe. An exact lookup, never a page of a search.
     *
     * @param name the (already trimmed) name
     * @return true if an action with that name exists, ignoring case
     */
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    Page<Action> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
