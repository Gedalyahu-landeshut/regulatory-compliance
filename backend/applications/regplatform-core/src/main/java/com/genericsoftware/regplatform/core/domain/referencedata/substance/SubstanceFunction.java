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
 * Substance function reference data entity.
 *
 * <p>
 * Represents functional roles that substances can perform in formulations (e.g., "Emulsifier", "Preservative",
 * "Colorant"). Each function has a unique name and maintains full audit trail.
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_function",
        indexes = {@Index(name = "idx_substance_function_name", columnList = "name", unique = true)})
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceFunction extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    private String type;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    /**
     * Gets the function ID.
     *
     * @return the UUID identifier
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the function ID.
     *
     * @param id the UUID identifier
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Gets the function name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the function name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the function type.
     *
     * @return the type
     */
    public String getType() {
        return type;
    }

    /**
     * Sets the function type.
     *
     * @param type the type
     */
    public void setType(String type) {
        this.type = type;
    }
}
