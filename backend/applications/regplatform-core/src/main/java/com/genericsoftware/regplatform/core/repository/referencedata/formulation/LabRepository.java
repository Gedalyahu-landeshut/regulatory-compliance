package com.genericsoftware.regplatform.core.repository.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Lab;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Lab reference data entities.
 *
 * @since 1.0
 */
@Repository
public interface LabRepository extends JpaRepository<Lab, UUID> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    List<Lab> findAllByActiveTrue();

    Page<Lab> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
