package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.*;
import lombok.*;

/**
 * RawMaterialProperty entity representing the assignment of a property definition to a raw material.
 *
 * <p>
 * This junction table associates raw materials with their properties. Each combination of raw material and property
 * definition is unique, using a composite primary key. This design eliminates the need for a separate ID and ensures
 * referential integrity at the database level.
 *
 * @see RawMaterial
 * @see RawMaterialPropertyDefinition
 * @see RawMaterialPropertyId
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_properties")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialProperty extends AuditableEntity {

    @EmbeddedId
    private RawMaterialPropertyId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rawmaterial_id", insertable = false, updatable = false)
    private RawMaterial rawMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rawmaterial_property_definitions_id", insertable = false, updatable = false)
    private RawMaterialPropertyDefinition propertyDefinition;
}
