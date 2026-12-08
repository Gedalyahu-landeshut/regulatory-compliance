package com.genericsoftware.regplatform.core.repository.milestonelabel;

import com.genericsoftware.regplatform.core.domain.milestonelabel.MilestoneLabel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA repository for MilestoneLabel entities.
 *
 * @since 1.0
 */
@Repository
public interface MilestoneLabelRepository extends JpaRepository<MilestoneLabel, UUID> {

    boolean existsByNameIgnoreCase(String name);

    Optional<MilestoneLabel> findByNameIgnoreCase(String name);

    List<MilestoneLabel> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

    List<MilestoneLabel> findAllByOrderByNameAsc();

    List<MilestoneLabel> findByActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc(String name);

    List<MilestoneLabel> findByActiveTrueOrderByNameAsc();
}
