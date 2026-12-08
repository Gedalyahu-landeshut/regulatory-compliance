package com.genericsoftware.regplatform.core.domain.referencedata.substance;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Allergen group reference data entity.
 *
 * <p>
 * Represents allergen groups used to categorize substances by their allergenic properties. Each group has a unique name
 * and maintains full audit trail.
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_allergen_group",
        indexes = {@Index(name = "idx_substance_allergen_group_name", columnList = "name", unique = true)})
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceAllergenGroup extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    /**
     * Gets the allergen group ID.
     *
     * @return the UUID identifier
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the allergen group ID.
     *
     * @param id the UUID identifier
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Gets the allergen group name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the allergen group name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }
}
