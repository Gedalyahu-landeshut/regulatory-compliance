package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.PackagingType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A specific packaging format available from the supplier within an offer.
 *
 * <p>
 * The {@code packSize} determines the MOQ automatically — the first price bracket of this packaging always starts at
 * the pack size value, and the MOQ shown to the user equals the pack size.
 *
 * <pre>
 * RawmaterialSitePackaging pkg = RawmaterialSitePackaging.builder().offerId(offerId).packagingTypeId(drumTypeId)
 *         .packSize(new BigDecimal("200")).packSizeUnitId(kgUnitId).build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_site_packaging", indexes = {@Index(name = "idx_packaging_offer", columnList = "offer_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawmaterialSitePackaging extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "offer_id", nullable = false)
    private UUID offerId;

    @Column(name = "packaging_type_id", nullable = false)
    private UUID packagingTypeId;

    /** Pack size value — also used as the MOQ for this packaging. */
    @Column(name = "pack_size", nullable = false, precision = 18, scale = 4)
    private BigDecimal packSize;

    @Column(name = "pack_size_unit_id", nullable = false)
    private UUID packSizeUnitId;

    // -------------------------------------------------------------------------
    // JPA read-only relationships (for denormalisation in responses)
    // -------------------------------------------------------------------------

    @ManyToOne
    @JoinColumn(name = "offer_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pkg_offer"))
    private RawmaterialSiteOffer offer;

    @ManyToOne
    @JoinColumn(name = "packaging_type_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pkg_type"))
    private PackagingType packagingType;

    @ManyToOne
    @JoinColumn(name = "pack_size_unit_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pkg_size_unit"))
    private Unit packSizeUnit;
}
