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
 * Substance function inventory reference data entity.
 *
 * <p>
 * Represents official regulatory inventory designations for substance functions (e.g., "EU Cosmetic Inventory", "US FDA
 * List", "Japan Cosmetic Inventory"). Allows substances to be linked to multiple official inventories that recognize
 * their functional roles.
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_function_inventory",
        indexes = {@Index(name = "idx_substance_function_inventory_name", columnList = "name", unique = true)})
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceFunctionInventory extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    /**
     * Gets the function inventory ID.
     *
     * @return the UUID identifier
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the function inventory ID.
     *
     * @param id the UUID identifier
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Gets the function inventory name.
     *
     * @return the name (e.g., "EU Cosmetic Inventory", "US FDA List")
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the function inventory name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }
}
