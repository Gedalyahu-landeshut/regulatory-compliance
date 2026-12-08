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
 * Substance class reference data entity.
 *
 * <p>
 * Represents substance class types used to categorize substances within the system. Each class has a unique name and
 * maintains full audit trail.
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_class",
        indexes = {@Index(name = "idx_substance_class_name", columnList = "name", unique = true)})
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceClass extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    /**
     * Gets the class ID.
     *
     * @return the UUID identifier
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the class ID.
     *
     * @param id the UUID identifier
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Gets the class name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the class name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }
}
