package com.genericsoftware.regplatform.core.config;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.util.DateTimeUtils;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

/**
 * Custom JPA entity listener that respects system operations (no authenticated user) by skipping audit field updates.
 *
 * <p>
 * This listener ensures that when system operations (scheduled jobs, background tasks, bulk imports) execute, audit
 * fields remain NULL instead of being automatically populated with current timestamp and user. All timestamps are
 * stored in UTC timezone.
 * </p>
 *
 * <p>
 * Usage: Apply to entities that extend AuditableEntity
 * alongside @EntityListeners(SystemAwareAuditingEntityListener.class).
 * </p>
 *
 * @since 1.0
 */
@Component
public class SystemAwareAuditingEntityListener {

    @Autowired(required = false)
    private AuditorAware<String> auditorAware;

    /**
     * Called before entity persistence.
     *
     * <p>
     * Sets createdDate and createdBy only if an auditor (authenticated user) is present. For system operations (no
     * authenticated user), audit fields remain NULL.
     * </p>
     *
     * @param entity the entity being persisted
     */
    @PrePersist
    public void prePersist(Object entity) {
        if (!(entity instanceof AuditableEntity auditable)) {
            return;
        }

        // Only set audit fields if an auditor is present (authenticated user)
        if (auditorAware != null && auditorAware.getCurrentAuditor().isPresent()) {
            auditable.setCreatedDate(DateTimeUtils.nowUtc());
            auditable.setCreatedBy(auditorAware.getCurrentAuditor().get());
            auditable.setModifiedDate(DateTimeUtils.nowUtc());
            auditable.setModifiedBy(auditorAware.getCurrentAuditor().get());
        }
        // For system operations (auditorAware returns empty), audit fields remain NULL
    }

    /**
     * Called before entity update.
     *
     * <p>
     * Sets modifiedDate and modifiedBy only if an auditor (authenticated user) is present. For system operations (no
     * authenticated user), modifiedDate and modifiedBy remain unchanged (preserving original creation info).
     * </p>
     *
     * @param entity the entity being updated
     */
    @PreUpdate
    public void preUpdate(Object entity) {
        if (!(entity instanceof AuditableEntity auditable)) {
            return;
        }

        // Only set modification fields if an auditor is present (authenticated user)
        if (auditorAware != null && auditorAware.getCurrentAuditor().isPresent()) {
            auditable.setModifiedDate(DateTimeUtils.nowUtc());
            auditable.setModifiedBy(auditorAware.getCurrentAuditor().get());
        }
        // For system operations (auditorAware returns empty), modifiedDate and modifiedBy remain unchanged
    }
}
