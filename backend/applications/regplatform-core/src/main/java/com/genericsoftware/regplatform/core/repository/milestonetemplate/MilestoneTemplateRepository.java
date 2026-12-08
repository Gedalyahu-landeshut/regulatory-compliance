package com.genericsoftware.regplatform.core.repository.milestonetemplate;

import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * JPA repository for MilestoneTemplate entities.
 *
 * @since 1.0
 */
@Repository
public interface MilestoneTemplateRepository extends JpaRepository<MilestoneTemplate, UUID> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    List<MilestoneTemplate> findAllByActiveTrue();

    /**
     * Counts active templates that contain at least one step with the given label name (case-insensitive).
     *
     * @param labelName the label name to search for
     * @return the number of distinct active templates referencing the label
     */
    @Query("""
            select count(distinct t.id) from MilestoneTemplate t join t.steps s
            where t.active = true and lower(s.labelName) = lower(:labelName)
            """)
    long countActiveTemplatesUsingLabel(@Param("labelName") String labelName);

    /**
     * Counts templates (active or not) that contain at least one step with the given label name (case-insensitive).
     * Used to decide whether a label rename needs to touch any template step at all.
     *
     * @param labelName the label name to search for
     * @return the number of distinct templates referencing the label
     */
    @Query("""
            select count(distinct t.id) from MilestoneTemplate t join t.steps s
            where lower(s.labelName) = lower(:labelName)
            """)
    long countTemplatesUsingLabel(@Param("labelName") String labelName);
}
