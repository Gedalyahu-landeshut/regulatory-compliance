package com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.PackagingType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for {@link PackagingType} reference data entities.
 *
 * @since 1.0
 */
@Repository
public interface PackagingTypeRepository extends JpaRepository<PackagingType, UUID> {

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, UUID id);

    List<PackagingType> findAllByActiveTrueOrderByLabelAsc();

    Page<PackagingType> findByCodeContainingIgnoreCaseOrLabelContainingIgnoreCase(String code, String label,
            Pageable pageable);
}
