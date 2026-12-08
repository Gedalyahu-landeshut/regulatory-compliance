package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Supplier;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * RawmaterialSupplier junction entity representing a one-to-one relationship between raw materials and suppliers.
 *
 * <p>
 * Each raw material is associated with exactly one supplier. The relationship is enforced at the database level through
 * a unique constraint on the rawmaterial_id column.
 * </p>
 *
 * @since 3.1.1
 */
@Entity
@Table(name = "rawmaterial_supplier",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_rawmaterial_supplier_rawmaterial", columnNames = {"rawmaterial_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawmaterialSupplier extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "rawmaterial_id", nullable = false, unique = true)
    private UUID rawmaterialId;

    @Column(name = "supplier_id", nullable = false)
    private UUID supplierId;

    @ManyToOne
    @JoinColumn(name = "rawmaterial_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_supplier_rawmaterial"))
    private RawMaterial rawMaterial;

    @ManyToOne
    @JoinColumn(name = "supplier_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_supplier_supplier"))
    private Supplier supplier;
}
