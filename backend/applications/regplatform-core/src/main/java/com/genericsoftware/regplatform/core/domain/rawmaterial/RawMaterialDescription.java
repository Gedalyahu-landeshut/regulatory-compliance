package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * RawMaterialDescription entity representing extended metadata for raw materials.
 *
 * <p>
 * This entity stores additional details about raw materials including product type, launch date, and description. It
 * has a one-to-one relationship with RawMaterial.
 *
 * @see RawMaterial
 * @see ProductType
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_description",
        indexes = {
                @Index(name = "idx_rawmaterial_description_rawmaterial_id", columnList = "rawmaterial_id",
                        unique = true),
                @Index(name = "idx_rawmaterial_description_product_type_id", columnList = "product_type_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialDescription extends AuditableEntity {

    @Id
    @Column(name = "rawmaterial_id")
    private UUID rawMaterialId;

    @Column(columnDefinition = "text")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_type_id")
    private ProductType productType;

    @Column(name = "launch_date")
    private LocalDate launchDate;
}
