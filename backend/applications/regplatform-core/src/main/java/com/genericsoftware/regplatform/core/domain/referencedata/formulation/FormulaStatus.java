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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * FormulaStatus reference data entity - the MP-612 §4.1 Formula status workflow.
 *
 * <p>
 * Modeled as admin-managed reference data rather than a fixed Java enum: §4.1 states outright that administrators can
 * define additional custom statuses via the admin panel, so the value set is admin-extensible by specification. The
 * seven standard statuses are seeded by migration V028.
 *
 * <p>
 * {@code locksComposition} carries the §4.4 composition-lock behaviour as data, so a custom status added later declares
 * its own lock semantics instead of the application inferring it from a code. Application code must always consult this
 * flag and never hardcode a status code to decide whether a composition is locked.
 *
 * <p>
 * {@code standard} marks the statuses the specification itself defines; §4.1 forbids deleting them or altering their
 * lock behaviour, which {@code FormulaStatusService} enforces against this flag. The database does not enforce it.
 *
 * <p>
 * Example:
 *
 * <pre>
 * FormulaStatus validated = FormulaStatus.builder().code("VALIDATED").label("Validated").color("#A7F3D0")
 *         .locksComposition(true).displayOrder(50).standard(true).build();
 * </pre>
 *
 * @see com.genericsoftware.regplatform.core.domain.formula.Formula
 * @since 1.0
 */
@Entity
@Table(name = "formula_status", indexes = {@Index(name = "idx_formula_status_code", columnList = "code")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormulaStatus extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * Stable machine-readable identifier, unique across formula statuses (e.g. {@code VALIDATED_ACTIVE}).
     */
    @Column(name = "code", nullable = false, unique = true, length = 50)
    @NotBlank(message = "Formula status code is required")
    @Size(max = 50, message = "Formula status code must not exceed 50 characters")
    private String code;

    /**
     * Human-readable label shown in the UI (e.g. "Validated - Active").
     */
    @Column(name = "label", nullable = false, length = 100)
    @NotBlank(message = "Formula status label is required")
    @Size(max = 100, message = "Formula status label must not exceed 100 characters")
    private String label;

    /**
     * Badge color as a six-digit hex code. Enforced in the database by {@code chk_formula_status_color}.
     */
    @Column(name = "color", nullable = false, length = 7)
    @NotBlank(message = "Formula status color is required")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Formula status color must be a valid hex color code")
    private String color;

    /**
     * Whether a formula in this status has its composition locked (§4.4). The single source of truth for the lock
     * decision - never inferred from {@link #code}.
     */
    @Builder.Default
    @Column(name = "locks_composition", nullable = false)
    private Boolean locksComposition = false;

    /**
     * Presentation order of the status within the workflow (§4.1).
     */
    @Column(name = "display_order", nullable = false)
    @NotNull(message = "Formula status display order is required")
    private Integer displayOrder;

    /**
     * True for the statuses seeded with the product, false for admin-created custom statuses. Standard statuses can
     * neither be deleted nor have their {@link #locksComposition} altered (§4.1).
     */
    @Builder.Default
    @Column(name = "standard", nullable = false)
    private Boolean standard = false;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
