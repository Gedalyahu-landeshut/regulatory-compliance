package com.genericsoftware.regplatform.core.repository.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ProjectStatus reference data entities.
 *
 * @since 1.0
 */
@Repository
public interface ProjectStatusRepository extends JpaRepository<ProjectStatus, UUID> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    List<ProjectStatus> findAllByActiveTrue();

    Page<ProjectStatus> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Optional<ProjectStatus> findByNameIgnoreCase(String name);
}
