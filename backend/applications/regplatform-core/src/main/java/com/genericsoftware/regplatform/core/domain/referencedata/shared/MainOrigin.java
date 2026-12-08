package com.genericsoftware.regplatform.core.domain.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * MainOrigin reference data entity representing the primary origin categories for raw materials.
 *
 * <p>
 * Represents the main origin classes used in raw material sourcing (distinct from country-level origins). This is a
 * reference data entity that serves as a lookup table for origin types.
 *
 * <p>
 * Example:
 *
 * <pre>
 * MainOrigin natural = MainOrigin.builder().id(UUID.randomUUID()).name("Natural").build();
 * </pre>
 *
 * @since 4.1.1
 */
@Entity
@Table(name = "main_origin")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MainOrigin extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 255)
    @NotBlank(message = "Main origin name is required")
    @Size(max = 255, message = "Main origin name must not exceed 255 characters")
    private String name;

    /**
     * Whether this main origin record is active and available for selection.
     */
    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
