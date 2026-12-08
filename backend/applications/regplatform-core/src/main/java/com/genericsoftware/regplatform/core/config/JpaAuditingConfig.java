package com.genericsoftware.regplatform.core.config;

import com.genericsoftware.regplatform.core.util.SecurityContextHelper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import java.util.Optional;

/**
 * Configuration for JPA entity auditing.
 *
 * <p>
 * Enables automatic tracking of creation and modification metadata on all audited entities:
 * <ul>
 * <li>createdDate: timestamp when entity was created (immutable)</li>
 * <li>createdBy: username of user who created the entity (immutable)</li>
 * <li>modifiedDate: timestamp when entity was last modified</li>
 * <li>modifiedBy: username of user who last modified the entity</li>
 * </ul>
 * </p>
 *
 * <p>
 * Auditor information is obtained from the current security context via SecurityContextHelper. For system operations
 * (when no authenticated user is available), the AuditorAware returns empty Optional, preventing updates to
 * 
 * @LastModifiedBy columns. This preserves the audit trail showing the last real user who modified the entity.
 * </p>
 *
 * @see EnableJpaAuditing
 * @see AuditorAware
 * @see SecurityContextHelper
 * @since 1.0
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    /**
     * Provides the current auditor (user) for JPA auditing.
     *
     * <p>
     * Attempts to retrieve the current authenticated user's username from the security context.
     * </p>
     *
     * <p>
     * Behavior:
     * <ul>
     * <li>Real user authenticated: Returns username, enabling all audit field updates
     * (@CreatedBy, @CreatedDate, @LastModifiedBy, @LastModifiedDate)</li>
     * <li>System operation (no authentication): Returns empty Optional, skipping all audit field updates and preserving
     * the original audit trail</li>
     * </ul>
     * </p>
     *
     * <p>
     * For system operations (scheduled jobs, background tasks, bulk imports), all audit fields remain NULL or
     * unchanged, maintaining accurate tracking of real user modifications.
     * </p>
     *
     * @return Optional containing the current auditor's username, or empty if system operation
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            String username = SecurityContextHelper.getCurrentUsernameOrDefault(null);
            return username != null ? Optional.of(username) : Optional.empty();
        };
    }
}
