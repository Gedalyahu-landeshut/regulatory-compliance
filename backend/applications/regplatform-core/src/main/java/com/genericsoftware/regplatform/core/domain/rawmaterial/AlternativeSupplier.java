package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ReachStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Supplier;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * AlternativeSupplier entity representing alternative supplier options for raw materials per site.
 *
 * <p>
 * Each raw material can have multiple alternative suppliers at different sites. Within a specific site, the combination
 * of raw material, site, and trade name must be unique. This ensures that alternative suppliers are properly tracked
 * and managed per site.
 * </p>
 *
 * <p>
 * Fields include:
 * <ul>
 * <li>Site (mandatory drop-down)</li>
 * <li>Supplier Company (mandatory)</li>
 * <li>Manufacturer Company (optional)</li>
 * <li>Distributor Company (optional)</li>
 * <li>Trade Name (mandatory, unique per site)</li>
 * <li>Supplier Code (optional)</li>
 * <li>REACH Status (optional drop-down)</li>
 * <li>Pack Size (numeric, 4 decimals)</li>
 * <li>MOQ - Minimum Order Quantity (numeric, 4 decimals)</li>
 * <li>Unit (drop-down)</li>
 * <li>Average Price in EUR (numeric, 4 decimals)</li>
 * <li>Price Update Date</li>
 * <li>Dossier Updated Date</li>
 * <li>Lead Time in Days (numeric)</li>
 * <li>Status (Active/Inactive)</li>
 * <li>CSAR Code (optional)</li>
 * <li>China Manufacturer (boolean)</li>
 * <li>China RM Name (optional)</li>
 * <li>Audit fields: Created On, Created By, Updated On, Updated By</li>
 * </ul>
 * </p>
 *
 * @since 5.1
 */
@Entity
@Table(name = "alternative_supplier",
        indexes = {@Index(name = "idx_alternative_supplier_rawmaterial", columnList = "rawmaterial_id"),
                @Index(name = "idx_alternative_supplier_site", columnList = "site_id"),
                @Index(name = "idx_alternative_supplier_supplier", columnList = "supplier_id"),
                @Index(name = "idx_alternative_supplier_status", columnList = "status"),
                @Index(name = "idx_alternative_supplier_composite", columnList = "rawmaterial_id,site_id,trade_name")},
        uniqueConstraints = {@UniqueConstraint(name = "uk_alternative_supplier_composite",
                columnNames = {"rawmaterial_id", "site_id", "trade_name"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlternativeSupplier extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "rawmaterial_id", nullable = false)
    private UUID rawMaterialId;

    @Column(name = "site_id", nullable = false)
    private UUID siteId;

    @Column(name = "supplier_id", nullable = false)
    private UUID supplierId;

    @Column(name = "manufacturer_id")
    private UUID manufacturerId;

    @Column(name = "distributor_id")
    private UUID distributorId;

    @Column(name = "trade_name", nullable = false, length = 100)
    private String tradeName;

    @Column(name = "supplier_code", length = 50)
    private String supplierCode;

    @Column(name = "reach_status_id")
    private UUID reachStatusId;

    @Column(name = "pack_size", precision = 10, scale = 4)
    private BigDecimal packSize;

    @Column(name = "moq", precision = 10, scale = 4)
    private BigDecimal moq;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "average_price_eur", precision = 10, scale = 4)
    private BigDecimal averagePrice;

    @Column(name = "price_update_date")
    private LocalDate priceUpdateDate;

    @Column(name = "dossier_updated")
    private LocalDate dossierUpdated;

    @Column(name = "lead_time_days")
    private Integer leadTimeDays;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AlternativeSupplierStatus status = AlternativeSupplierStatus.ACTIVE;

    @Column(name = "csar_code", length = 50)
    private String csarCode;

    @Column(name = "china_manufacturer")
    private Boolean chinaManufacturer;

    @Column(name = "china_rm_name", columnDefinition = "text")
    private String chinaRmName;

    // Lazy-loaded relationships for read-only access
    @ManyToOne
    @JoinColumn(name = "rawmaterial_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_alternative_supplier_rawmaterial"))
    private RawMaterial rawMaterial;

    @ManyToOne
    @JoinColumn(name = "site_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_alternative_supplier_site"))
    private Site site;

    @ManyToOne
    @JoinColumn(name = "supplier_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_alternative_supplier_supplier"))
    private Supplier supplier;

    @ManyToOne
    @JoinColumn(name = "manufacturer_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_alternative_supplier_manufacturer"))
    private Supplier manufacturer;

    @ManyToOne
    @JoinColumn(name = "distributor_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_alternative_supplier_distributor"))
    private Supplier distributor;

    @ManyToOne
    @JoinColumn(name = "unit_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_alternative_supplier_unit"))
    private Unit unit;

    @ManyToOne
    @JoinColumn(name = "reach_status_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_alternative_supplier_reach_status"))
    private ReachStatus reachStatus;
}
