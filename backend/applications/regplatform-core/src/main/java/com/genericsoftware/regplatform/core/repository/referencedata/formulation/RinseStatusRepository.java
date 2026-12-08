package com.genericsoftware.regplatform.core.repository.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for RinseStatus reference data entities.
 *
 * @since 1.0
 */
@Repository
public interface RinseStatusRepository extends JpaRepository<RinseStatus, UUID> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    List<RinseStatus> findAllByActiveTrue();

    Page<RinseStatus> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
