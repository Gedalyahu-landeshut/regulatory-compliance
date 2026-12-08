package com.genericsoftware.regplatform.core.repository.variant;

import com.genericsoftware.regplatform.core.domain.variant.Variant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * JPA repository for Variant entities.
 *
 * @since 1.0
 */
@Repository
public interface VariantRepository extends JpaRepository<Variant, UUID>, JpaSpecificationExecutor<Variant> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, UUID id);

    boolean existsByProject_IdAndNameIgnoreCase(UUID projectId, String name);

    boolean existsByProject_IdAndNameIgnoreCaseAndIdNot(UUID projectId, String name, UUID id);

    /**
     * Counts the variants of every given Project in ONE grouped query, so a page of Projects costs one roundtrip rather
     * than one per row.
     *
     * <p>
     * Backs {@code ProjectSummaryResponse#variantsCount}, which is derived at read time and backed by no column. Note
     * {@code Project} deliberately has no {@code variants} {@code @OneToMany}: counting through such a collection would
     * reintroduce exactly the per-Project query this avoids.
     *
     * <p>
     * Projects with no variants produce <em>no row</em>, not a zero: {@code GROUP BY} has nothing to group. Callers
     * must therefore read the result through {@code Map#getOrDefault(id, 0)} rather than assume a key per Project.
     *
     * @param projectIds the Project ids of the current page; an empty collection is never passed - callers early-return
     * on an empty page
     * @return one row per Project that has at least one variant
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.variant.ProjectVariantCount(
                   v.project.id,
                   count(v))
            FROM Variant v
            WHERE v.project.id IN :projectIds
            GROUP BY v.project.id
            """)
    List<ProjectVariantCount> countByProjectIdIn(@Param("projectIds") Collection<UUID> projectIds);
}
