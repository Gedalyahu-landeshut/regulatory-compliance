package com.genericsoftware.regplatform.core.repository.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.MilestoneStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for MilestoneStatus reference data entities.
 *
 * @since 1.0
 */
@Repository
public interface MilestoneStatusRepository extends JpaRepository<MilestoneStatus, UUID> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    List<MilestoneStatus> findAllByActiveTrue();

    Page<MilestoneStatus> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Optional<MilestoneStatus> findByNameIgnoreCase(String name);
}
