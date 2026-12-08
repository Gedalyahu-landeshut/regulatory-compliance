package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * RawmaterialBatch entity representing one physical lot of a raw material received at a site (MP-604).
 *
 * <p>
 * A batch carries the supplier's lot number, the internally assigned lot number, the received and currently available
 * quantities, and the dates that drive its lifecycle (receipt, expiration, retest). Its status is admin-managed
 * reference data rather than a fixed enum — see {@link BatchStatus}.
 *
 * <p>
 * Foreign keys are mapped twice, following the {@link RawmaterialSite} / {@link AlternativeSupplier} convention: a
 * writable raw {@code UUID} field carries the value on insert and update, while a read-only {@code @ManyToOne} field
 * ({@code insertable = false, updatable = false}) exposes the object graph for reads. Write to the {@code UUID} field;
 * the association fields are populated by Hibernate on load and are ignored on flush.
 *
 * <p>
 * Example:
 *
 * <pre>
 * RawmaterialBatch batch = RawmaterialBatch.builder().rawmaterialId(rawmaterialId).siteId(siteId)
 *         .supplierId(supplierId).batchStatusId(quarantineStatusId).supplierLotNo("SUP-2026-0031")
 *         .internalLotNo("INT-000142").qtyInitial(new BigDecimal("250.000")).qtyAvailable(new BigDecimal("250.000"))
 *         .unitId(kilogramUnitId).receiptDate(LocalDate.now()).build();
 * </pre>
 *
 * @see BatchStatus
 * @see RawmaterialBatchAuditEntry
 * @since 1.0
 */
@Entity
@Table(name = "rawmaterial_batch",
        indexes = {@Index(name = "idx_rawmaterial_batch_rawmaterial_id", columnList = "rawmaterial_id"),
                @Index(name = "idx_rawmaterial_batch_site_id", columnList = "site_id"),
                @Index(name = "idx_rawmaterial_batch_status_id", columnList = "batch_status_id"),
                @Index(name = "idx_rawmaterial_batch_unit_id", columnList = "unit_id"),
                @Index(name = "idx_rawmaterial_batch_expiration_date", columnList = "expiration_date")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawmaterialBatch extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * The raw material this batch is a lot of. Deleting the raw material cascades to its batches.
     */
    @Column(name = "rawmaterial_id", nullable = false)
    @NotNull(message = "Raw material is required")
    private UUID rawmaterialId;

    /**
     * The site where this batch was received and is stored.
     */
    @Column(name = "site_id", nullable = false)
    @NotNull(message = "Site is required")
    private UUID siteId;

    /**
     * The supplier the batch was received from, referencing {@code company.id} (filtered to supplier company types by
     * the service layer) rather than the older {@code supplier} reference table.
     */
    @Column(name = "supplier_id", nullable = false)
    @NotNull(message = "Supplier is required")
    private UUID supplierId;

    /**
     * The batch's current lifecycle status, referencing the {@code batch_status} reference table.
     */
    @Column(name = "batch_status_id", nullable = false)
    @NotNull(message = "Batch status is required")
    private UUID batchStatusId;

    /**
     * Lot number as printed on the supplier's delivery documents.
     */
    @Column(name = "supplier_lot_no", nullable = false, length = 100)
    @NotBlank(message = "Supplier lot number is required")
    @Size(max = 100, message = "Supplier lot number must not exceed 100 characters")
    private String supplierLotNo;

    /**
     * Lot number assigned internally on receipt.
     */
    @Column(name = "internal_lot_no", nullable = false, length = 100)
    @NotBlank(message = "Internal lot number is required")
    @Size(max = 100, message = "Internal lot number must not exceed 100 characters")
    private String internalLotNo;

    /**
     * Quantity received. Constrained non-negative in the database by
     * {@code chk_rawmaterial_batch_qty_initial_non_negative}.
     */
    @Column(name = "qty_initial", precision = 12, scale = 3)
    private BigDecimal qtyInitial;

    /**
     * Quantity still in stock. Constrained non-negative in the database by
     * {@code chk_rawmaterial_batch_qty_available_non_negative}.
     */
    @Column(name = "qty_available", precision = 12, scale = 3)
    private BigDecimal qtyAvailable;

    /**
     * Unit the quantities are expressed in (kg/g/L/mL/lb/oz/gallon per MP-604 §5.2), referencing the admin-managed
     * {@code unit} reference table rather than a free string — the same reuse as {@link RawmaterialSite#getUnitId()}.
     */
    @Column(name = "unit_id")
    private UUID unitId;

    /**
     * Date the batch was received at the site.
     */
    @Column(name = "receipt_date", nullable = false)
    @NotNull(message = "Receipt date is required")
    private LocalDate receiptDate;

    /**
     * Date the batch expires. Scanned by the scheduled expiry job; null means no expiration is tracked.
     */
    @Column(name = "expiration_date")
    private LocalDate expirationDate;

    /**
     * Date the batch is due for retesting. Null when no retest is scheduled.
     */
    @Column(name = "retest_date")
    private LocalDate retestDate;

    /**
     * Free-text notes about the batch, capped at 2000 characters (MP-604 §6.4).
     */
    @Column(name = "notes", columnDefinition = "text")
    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    private String notes;

    /**
     * True when the batch was released despite a non-conformity (MP-689 AC8). This is an attribute of the batch, not a
     * fifth status — {@code batch_status} gains no row and the status filter's options are unchanged.
     *
     * <p>
     * Set together with {@link #concessionReason} by the release-under-concession path, and cleared together with it by
     * the status-change path whenever the new status is neither {@code RELEASED} nor {@code EXPIRED}: a status that
     * revokes the release must not leave an "Under concession" badge beside "Rejected". Expiry deliberately does
     * <em>not</em> revoke a concession — the lot really was released under concession and has since expired — so the
     * scheduled expiry job needs no change.
     *
     * <p>
     * The pair is constrained in the database by {@code chk_rawmaterial_batch_concession}, which also rejects a blank
     * reason and forbids clearing only one of the two columns.
     */
    @Builder.Default
    @Column(name = "released_under_concession", nullable = false)
    private Boolean releasedUnderConcession = false;

    /**
     * Why the batch was released under concession. Mandatory and non-blank when {@link #releasedUnderConcession} is
     * true, and null otherwise — enforced by {@code chk_rawmaterial_batch_concession}.
     */
    @Column(name = "concession_reason", columnDefinition = "text")
    private String concessionReason;

    // Read-only relationships for object-graph access; the UUID fields above are the writable side.

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rawmaterial_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_batch_rawmaterial"))
    private RawMaterial rawMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "site_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_batch_site"))
    private Site site;

    /**
     * The supplying organization, as a {@link Company} rather than the older {@code supplier} reference table — the
     * current convention for organizations since MP-600, matching {@link RawmaterialSite#getSupplierCompany()}. The
     * column keeps the name {@code supplier_id}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_batch_supplier"))
    private Company supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_status_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_batch_status"))
    private BatchStatus batchStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_id", referencedColumnName = "id", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_rawmaterial_batch_unit"))
    private Unit unit;
}
