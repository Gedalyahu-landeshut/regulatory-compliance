package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * BatchAuditEventType reference data entity classifying the kinds of event recorded in a batch audit trail.
 *
 * <p>
 * Modeled as reference data rather than a fixed enum per the "Enums vs. Reference Data" rule: batch statuses looked
 * equally fixed until MP-647 asked for admin-managed custom ones, so a closed set is not assumed here either. The event
 * types used by the application (e.g. {@code CREATED}, {@code STATUS_CHANGED}) are seeded by migration V027.
 *
 * <p>
 * Example:
 *
 * <pre>
 * BatchAuditEventType type = BatchAuditEventType.builder().code("STATUS_CHANGED").label("Status changed").build();
 * </pre>
 *
 * @see RawmaterialBatchAuditEntry
 * @since 1.0
 */
@Entity
@Table(name = "batch_audit_event_type",
        indexes = {@Index(name = "idx_batch_audit_event_type_code", columnList = "code")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BatchAuditEventType extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * Stable machine-readable identifier, unique across event types (e.g. {@code STATUS_CHANGED}).
     */
    @Column(name = "code", nullable = false, unique = true, length = 50)
    @NotBlank(message = "Batch audit event type code is required")
    @Size(max = 50, message = "Batch audit event type code must not exceed 50 characters")
    private String code;

    /**
     * Human-readable label shown in the audit trail (e.g. "Status changed").
     */
    @Column(name = "label", nullable = false, length = 150)
    @NotBlank(message = "Batch audit event type label is required")
    @Size(max = 150, message = "Batch audit event type label must not exceed 150 characters")
    private String label;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
