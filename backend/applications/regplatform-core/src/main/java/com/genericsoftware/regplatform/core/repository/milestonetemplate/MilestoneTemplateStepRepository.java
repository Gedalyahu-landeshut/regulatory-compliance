package com.genericsoftware.regplatform.core.repository.milestonetemplate;

import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplateStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * JPA repository for MilestoneTemplateStep entities.
 *
 * @since 1.0
 */
@Repository
public interface MilestoneTemplateStepRepository extends JpaRepository<MilestoneTemplateStep, UUID> {

    /**
     * Bulk-renames every step whose label name case-insensitively matches {@code oldName} to {@code newName}.
     *
     * <p>
     * This is the service-level string rewrite that propagates a {@code MilestoneLabel} rename to templates, per the
     * MP-642 spec: renaming a label updates templates only, never already-created project milestones.
     *
     * @param oldName the current label name to match (case-insensitive)
     * @param newName the new label name to write
     * @return the number of steps updated
     */
    @Modifying
    @Query("update MilestoneTemplateStep s set s.labelName = :newName where lower(s.labelName) = lower(:oldName)")
    int renameLabelInSteps(@Param("oldName") String oldName, @Param("newName") String newName);
}
