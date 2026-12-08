package com.genericsoftware.regplatform.core.domain.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * SubstanceApplicationAndUse reference entity for cosmetic substances.
 *
 * <p>
 * Represents substanceApplicationsAndUses and uses in cosmetic regulations (e.g., "Lips", "General case", "Children
 * under 3 years"). Applications are categorized by type (product form, target area, age group, etc.) for better
 * organization.
 *
 * <p>
 * Example:
 * 
 * <pre>
 * SubstanceApplicationAndUse lips = SubstanceApplicationAndUse.builder().name("Lips")
 *         .category(SubstanceApplicationAndUseCategory.TARGET_AREA).description("Products applied to lips").build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_application_and_use")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceApplicationAndUse extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, unique = true, length = 500)
    @NotBlank(message = "Substance Application and Use name is required")
    @Size(max = 500, message = "SubstanceApplicationAndUse name must not exceed 500 characters")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    @NotNull(message = "Substance Application and Use category is required")
    private SubstanceApplicationAndUseCategory category;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
