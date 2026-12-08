package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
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
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * RawmaterialSite entity representing the relationship between a raw material and a site.
 *
 * <p>
 * Associates a raw material with a specific site and stores site-specific code for the raw material. Each raw material
 * can be associated with only one site (1:1 relationship).
 *
 * <p>
 * Example:
 *
 * <pre>
 * RawmaterialSite rms = RawmaterialSite.builder().rawmaterialId(UUID.fromString("...")).siteId(UUID.fromString("..."))
 *         .rawmaterialCode("RM-SITE-001").build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_site",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_rawmaterial_site_composite", columnNames = {"rawmaterial_id", "site_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawmaterialSite extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "rawmaterial_id", nullable = false)
    private UUID rawmaterialId;

    @Column(name = "site_id", nullable = false)
    private UUID siteId;

    @Column(name = "rawmaterial_code", length = 100)
    @Size(max = 100, message = "{validation.rawmaterial.site.code.size}")
    private String rawmaterialCode;

    @Column(name = "price_per_unit", precision = 10, scale = 4)
    private BigDecimal pricePerUnit;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "supplier_company_id")
    private UUID supplierCompanyId;

    @Column(name = "currency_code", length = 3)
    private String currencyCode;

    @ManyToOne
    @JoinColumn(name = "rawmaterial_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_site_rawmaterial"))
    private RawMaterial rawMaterial;

    @ManyToOne
    @JoinColumn(name = "site_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_site_site"))
    private Site site;

    @ManyToOne
    @JoinColumn(name = "unit_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_site_unit"))
    private com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit unit;

    @ManyToOne
    @JoinColumn(name = "supplier_company_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_site_supplier_company"))
    private Company supplierCompany;

    @ManyToOne
    @JoinColumn(name = "currency_code", referencedColumnName = "code", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_site_currency"))
    private Currency currency;
}
