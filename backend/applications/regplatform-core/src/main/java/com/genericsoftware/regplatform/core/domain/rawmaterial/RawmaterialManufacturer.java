package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.company.CompanySite;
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
 * RawmaterialManufacturer junction entity representing a one-to-one relationship between a raw material and its
 * manufacturer company.
 *
 * <p>
 * Each raw material can be associated with at most one manufacturer. The relationship is enforced at the database level
 * through a unique constraint on the rawmaterial_id column. The manufacturer must be a {@link Company} with type
 * "Manufacturer".
 *
 * <p>
 * Optionally includes a reference to the manufacturer's specific site ({@link CompanySite}).
 *
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_manufacturer",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_rawmaterial_manufacturer_rawmaterial", columnNames = {"rawmaterial_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawmaterialManufacturer extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "rawmaterial_id", nullable = false, unique = true)
    private UUID rawmaterialId;

    @Column(name = "manufacturer_company_id", nullable = false)
    private UUID manufacturerCompanyId;

    @Column(name = "manufacturer_site_id")
    private UUID manufacturerSiteId;

    @ManyToOne
    @JoinColumn(name = "rawmaterial_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_manufacturer_rawmaterial"))
    private RawMaterial rawMaterial;

    @ManyToOne
    @JoinColumn(name = "manufacturer_company_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_manufacturer_company"))
    private Company manufacturerCompany;

    @ManyToOne
    @JoinColumn(name = "manufacturer_site_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_manufacturer_site"))
    private CompanySite manufacturerSite;
}
