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
 * Substance family reference data entity.
 *
 * <p>
 * Represents family classes for substances used to group related substances together. Each family has a unique name and
 * maintains full audit trail.
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_family",
        indexes = {@Index(name = "idx_substance_family_name", columnList = "name", unique = true)})
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceFamily extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    /**
     * Gets the family ID.
     *
     * @return the UUID identifier
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the family ID.
     *
     * @param id the UUID identifier
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Gets the family name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the family name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }
}
