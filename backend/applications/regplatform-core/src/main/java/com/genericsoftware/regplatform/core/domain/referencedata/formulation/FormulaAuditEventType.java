package com.genericsoftware.regplatform.core.domain.referencedata.formulation;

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
 * FormulaAuditEventType reference data entity - the MP-612 §6.2 Formula history event vocabulary.
 *
 * <p>
 * Reference data rather than a Java enum, mirroring the choice already made for the batch audit trail (V027). The six
 * standard event kinds are seeded by migration V028: {@code CREATED}, {@code STATUS_CHANGED},
 * {@code COMPOSITION_UNLOCKED}, {@code ATTRIBUTE_MODIFIED}, {@code INGREDIENT_ADDED} and {@code INGREDIENT_REMOVED}.
 *
 * <p>
 * The two ingredient events are seeded but not raised by this ticket - the composition grid that raises them ships in
 * MP-690.
 *
 * @see com.genericsoftware.regplatform.core.domain.formula.FormulaAuditEvent
 * @since 1.0
 */
@Entity
@Table(name = "formula_audit_event_type",
        indexes = {@Index(name = "idx_formula_audit_event_type_code", columnList = "code")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormulaAuditEventType extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * Stable machine-readable identifier, unique across event types (e.g. {@code STATUS_CHANGED}).
     */
    @Column(name = "code", nullable = false, unique = true, length = 50)
    @NotBlank(message = "Formula audit event type code is required")
    @Size(max = 50, message = "Formula audit event type code must not exceed 50 characters")
    private String code;

    /**
     * Human-readable label shown in the History tab's Event column (e.g. "Status changed").
     */
    @Column(name = "label", nullable = false, length = 150)
    @NotBlank(message = "Formula audit event type label is required")
    @Size(max = 150, message = "Formula audit event type label must not exceed 150 characters")
    private String label;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
