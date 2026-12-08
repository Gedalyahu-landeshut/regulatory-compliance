package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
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
 * A single price bracket within a packaging.
 *
 * <p>
 * Simplified compared to v1: only qty_from, qty_to, and price. Currency and price unit are inherited from the parent
 * {@link RawmaterialSiteOffer}. The MOQ is derived from the parent {@link RawmaterialSitePackaging#getPackSize()}.
 *
 * <p>
 * {@code qtyFrom} is auto-derived by the service layer — it equals the pack size for the first bracket, or the
 * {@code qtyTo} of the previous bracket for subsequent ones. It is read-only from the user's perspective.
 *
 * <pre>
 * RawmaterialSitePriceBracket bracket = RawmaterialSitePriceBracket.builder().packagingId(packagingId)
 *         .qtyFrom(new BigDecimal("25")).qtyTo(new BigDecimal("100")).price(new BigDecimal("12.50")).build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_site_price_bracket",
        indexes = {@Index(name = "idx_bracket_packaging", columnList = "packaging_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawmaterialSitePriceBracket extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "packaging_id", nullable = false)
    private UUID packagingId;

    /** Lower bound (inclusive). Auto-derived — not user-editable. */
    @Column(name = "qty_from", nullable = false, precision = 18, scale = 4)
    private BigDecimal qtyFrom;

    /** Upper bound (exclusive). Null means no upper limit. */
    @Column(name = "qty_to", precision = 18, scale = 4)
    private BigDecimal qtyTo;

    @Column(name = "price", nullable = false, precision = 18, scale = 6)
    private BigDecimal price;

    // -------------------------------------------------------------------------
    // JPA read-only relationships (for denormalisation in responses)
    // -------------------------------------------------------------------------

    @ManyToOne
    @JoinColumn(name = "packaging_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_bracket_packaging"))
    private RawmaterialSitePackaging packaging;
}
