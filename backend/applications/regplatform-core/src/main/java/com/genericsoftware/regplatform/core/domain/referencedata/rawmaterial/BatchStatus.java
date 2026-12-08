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
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * BatchStatus reference data entity representing the lifecycle status of a raw material batch.
 *
 * <p>
 * Modeled as admin-managed reference data rather than a fixed Java enum (MP-647): the four standard statuses
 * (Quarantine, Released, Rejected, Expired) are seeded by migration V027, and admins may add, rename, recolor or
 * deactivate further statuses without a code change. This follows the {@code InternalStatus} / {@code ProjectStatus}
 * colored-reference-data pattern.
 *
 * <p>
 * {@code standard} marks a seeded status that ships with the product; {@code system} marks a status the application
 * itself depends on by code (currently only {@code EXPIRED}, which the scheduled expiry job assigns), and which
 * therefore must not be deleted. Both flags are advisory metadata for the service layer — the database does not enforce
 * them.
 *
 * <p>
 * Example:
 *
 * <pre>
 * BatchStatus status = BatchStatus.builder().code("RELEASED").label("Released").color("#BBF7D0").standard(true)
 *         .system(false).build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "batch_status", indexes = {@Index(name = "idx_batch_status_code", columnList = "code")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BatchStatus extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * Stable machine-readable identifier, unique across batch statuses (e.g. {@code RELEASED}).
     */
    @Column(name = "code", nullable = false, unique = true, length = 50)
    @NotBlank(message = "Batch status code is required")
    @Size(max = 50, message = "Batch status code must not exceed 50 characters")
    private String code;

    /**
     * Human-readable label shown in the UI (e.g. "Released").
     */
    @Column(name = "label", nullable = false, length = 100)
    @NotBlank(message = "Batch status label is required")
    @Size(max = 100, message = "Batch status label must not exceed 100 characters")
    private String label;

    /**
     * Badge color as a six-digit hex code. Enforced in the database by {@code chk_batch_status_color}.
     */
    @Column(name = "color", nullable = false, length = 7)
    @NotBlank(message = "Batch status color is required")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Batch status color must be a valid hex color code")
    private String color;

    /**
     * True for the statuses seeded with the product, false for admin-created custom statuses.
     */
    @Builder.Default
    @Column(name = "standard", nullable = false)
    private Boolean standard = false;

    /**
     * True for statuses the application references by code and which must not be deleted.
     */
    @Builder.Default
    @Column(name = "system", nullable = false)
    private Boolean system = false;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
