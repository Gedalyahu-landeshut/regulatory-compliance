package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.UUID;

/**
 * InternalStatus entity representing an internal status reference data.
 *
 * <p>
 * Stores information about internal statuses with a code and color representation.
 *
 * <p>
 * Example:
 *
 * <pre>
 * InternalStatus status = InternalStatus.builder().code("ACTIVE").color("#00FF00").build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "internal_status")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InternalStatus extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "code", nullable = false, unique = true)
    @NotBlank(message = "Internal status code is required")
    @Size(max = 100, message = "Internal status code must not exceed 100 characters")
    private String code;

    @Column(name = "color", nullable = false)
    @NotBlank(message = "Internal status color is required")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Internal status color must be a valid hex color code")
    private String color;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    /**
     * Whether a raw material carrying this status may be used in a formula composition. Admin-set; mapped to
     * {@code usable_in_formula} (V034).
     */
    @Builder.Default
    @Column(name = "usable_in_formula", nullable = false)
    private Boolean usableInFormula = false;

    /**
     * Whether this is the status a new raw material receives on creation. At most one row is the default (partial
     * unique index {@code uq_internal_status_single_default}), and the default must be active (CHECK
     * {@code internal_status_default_for_new_raw_material_check}); both are enforced in the database (V034).
     */
    @Builder.Default
    @Column(name = "default_for_new_raw_material", nullable = false)
    private Boolean defaultForNewRawMaterial = false;
}
