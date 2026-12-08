package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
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
import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the active price offer from a supplier for a given raw material site.
 *
 * <p>
 * One offer per rawmaterial_site (enforced by UNIQUE constraint). Carries the invariant data that applies to all
 * packagings: currency, price unit, lead time, and validity dates.
 *
 * <pre>
 * RawmaterialSiteOffer offer =
 *         RawmaterialSiteOffer.builder().rawmaterialSiteId(siteId).currencyCode("EUR").priceUnitId(kgUnitId).build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_site_offer",
        indexes = {@Index(name = "idx_offer_rawmaterial_site", columnList = "rawmaterial_site_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawmaterialSiteOffer extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "rawmaterial_site_id", nullable = false)
    private UUID rawmaterialSiteId;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Column(name = "price_unit_id", nullable = false)
    private UUID priceUnitId;

    /** Delivery lead time in days, or {@code null} when none is recorded. */
    @Column(name = "lead_time_days")
    private Integer leadTimeDays;

    @Column(name = "valid_from")
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    // -------------------------------------------------------------------------
    // JPA read-only relationships (for denormalisation in responses)
    // -------------------------------------------------------------------------

    @ManyToOne
    @JoinColumn(name = "rawmaterial_site_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_offer_site"))
    private RawmaterialSite rawmaterialSite;

    @ManyToOne
    @JoinColumn(name = "currency_code", referencedColumnName = "code", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_offer_currency"))
    private Currency currency;

    @ManyToOne
    @JoinColumn(name = "price_unit_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_offer_unit"))
    private Unit priceUnit;
}
