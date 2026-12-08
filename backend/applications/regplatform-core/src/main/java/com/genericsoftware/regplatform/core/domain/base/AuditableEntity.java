package com.genericsoftware.regplatform.core.domain.base;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;

/**
 * Base class for auditable entities.
 *
 * <p>
 * Provides common audit fields (createdDate, modifiedDate, createdBy, modifiedBy) that are managed by a custom JPA
 * entity listener (SystemAwareAuditingEntityListener). All timestamps are stored in UTC timezone. Fields remain NULL
 * for system operations (no authenticated user).
 * </p>
 *
 * <p>
 * Usage:
 *
 * <pre>
 * &#64;Entity
 * &#64;EntityListeners(SystemAwareAuditingEntityListener.class)
 * public class MyEntity extends AuditableEntity {
 *     @Id
 *     private UUID id;
 *
 *     private String name;
 * }
 * </pre>
 * </p>
 *
 * @since 1.0
 */
@MappedSuperclass
@Getter
@Setter
public abstract class AuditableEntity {

    /**
     * Timestamp when the entity was created (UTC). Remains NULL for system operations.
     */
    @Column(name = "created_date", updatable = false)
    private ZonedDateTime createdDate;

    /**
     * Timestamp when the entity was last modified (UTC). Remains unchanged for system operations.
     */
    @Column(name = "modified_date")
    private ZonedDateTime modifiedDate;

    /**
     * Username of the user who created the entity. Remains NULL for system operations.
     */
    @Column(name = "created_by", updatable = false, length = 100)
    private String createdBy;

    /**
     * Username of the user who last modified the entity. Remains unchanged for system operations.
     */
    @Column(name = "modified_by", length = 100)
    private String modifiedBy;
}
