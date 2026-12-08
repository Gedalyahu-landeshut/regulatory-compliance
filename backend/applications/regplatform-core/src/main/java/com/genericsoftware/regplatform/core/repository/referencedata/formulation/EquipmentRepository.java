package com.genericsoftware.regplatform.core.repository.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Equipment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for equipment.
 *
 * <p>
 * Both associations are {@code LAZY}; the paged list shows the type name and the site name of every row, so
 * {@link #findAll(Specification, Pageable)} fetches them in the same query instead of one query per row.
 *
 * @since 1.0
 */
@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, UUID>, JpaSpecificationExecutor<Equipment> {

    @Override
    @EntityGraph(attributePaths = {"equipmentType", "site"})
    Page<Equipment> findAll(Specification<Equipment> spec, Pageable pageable);

    /**
     * Per-site, case-insensitive duplicate probe.
     *
     * @param name the (already trimmed) name
     * @param siteId the site
     * @return true if that site already has equipment of that name, ignoring case
     */
    boolean existsByNameIgnoreCaseAndSiteId(String name, UUID siteId);

    boolean existsByNameIgnoreCaseAndSiteIdAndIdNot(String name, UUID siteId, UUID id);

    /**
     * Whether any equipment is of the given type; backs the refusal to delete an equipment type in use.
     *
     * @param equipmentTypeId the equipment type
     * @return true if at least one piece of equipment has that type
     */
    boolean existsByEquipmentTypeId(UUID equipmentTypeId);

    /**
     * Whether any equipment is on the given site; backs the refusal to delete a site that has equipment.
     *
     * @param siteId the site
     * @return true if at least one piece of equipment is on that site
     */
    boolean existsBySiteId(UUID siteId);
}
