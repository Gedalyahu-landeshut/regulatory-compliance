package com.genericsoftware.regplatform.core.repository;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialCodeHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for Raw Material Code History entities.
 *
 * <p>
 * Provides database operations for tracking code changes per raw material and site.
 *
 * @since 5.1
 */
@Repository
public interface RawMaterialCodeHistoryRepository extends JpaRepository<RawMaterialCodeHistory, UUID> {

    /**
     * Find all code history records for a given raw material, ordered by creation date descending.
     *
     * @param rawmaterialId the raw material ID
     * @param pageable pagination information
     * @return page of code history records ordered by most recent first
     */
    Page<RawMaterialCodeHistory> findByRawmaterialIdOrderByCreatedDateDesc(UUID rawmaterialId, Pageable pageable);
}
