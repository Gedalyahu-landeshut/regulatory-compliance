package com.genericsoftware.regplatform.core.domain.rawmaterial;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

/**
 * Composite primary key for RawMaterialProperty entity.
 *
 * <p>
 * Represents the unique combination of raw material and property definition that identifies a RawMaterialProperty
 * association.
 *
 * @see RawMaterialProperty
 * @since 1.0
 */
@Embeddable
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class RawMaterialPropertyId implements Serializable {

    @Column(name = "rawmaterial_id", nullable = false)
    private UUID rawMaterialId;

    @Column(name = "rawmaterial_property_definitions_id", nullable = false)
    private UUID rawMaterialPropertyDefinitionId;
}
