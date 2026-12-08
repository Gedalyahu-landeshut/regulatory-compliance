package com.genericsoftware.regplatform.core.repository.project;

import com.genericsoftware.regplatform.core.domain.project.ProjectActivityEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * JPA repository for ProjectActivityEvent entities.
 *
 * @since 1.0
 */
@Repository
public interface ProjectActivityEventRepository extends JpaRepository<ProjectActivityEvent, UUID> {

    /**
     * Finds recent activity events for entityType "project" where the entity id is one of the given project ids,
     * ordered most-recent-first.
     *
     * @param projectIds the ids of projects the current user is on the team of
     * @param pageable pagination (used here purely to cap the result size, e.g. top 20)
     * @return the matching events, most recent first
     */
    @Query("""
            select e from ProjectActivityEvent e
            where e.entityType = 'project' and e.entityId in :projectIds
            order by e.occurredAt desc
            """)
    List<ProjectActivityEvent> findRecentForProjects(@Param("projectIds") List<UUID> projectIds, Pageable pageable);
}
