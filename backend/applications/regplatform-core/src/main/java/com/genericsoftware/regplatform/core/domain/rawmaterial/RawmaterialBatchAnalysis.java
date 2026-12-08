package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAnalysisType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A dated analysis event performed internally on one {@link RawmaterialBatch} (MP-689).
 *
 * <p>
 * A batch carries 0..N analyses. Each analysis pins one {@link RawMaterialSpecificationVersion}, holds one
 * {@link RawmaterialBatchAnalysisRow} per measured parameter, and stores the {@link BatchAnalysisVerdict} the QC rules
 * derived, so every screen renders one evaluation instead of recomputing it.
 *
 * <p>
 * <strong>The criterion is snapshotted onto the rows, not read live through the pinned version.</strong> A
 * specification version's rows stay editable after the version exists, so a live read would let an edit to a
 * {@code min_value} silently flip a six-month-old verdict. Each row therefore carries its own copy of the criterion it
 * was judged against — see {@link RawmaterialBatchAnalysisRow}. That is what makes "creating a later specification
 * version never retroactively changes an existing verdict" true at the data layer rather than by convention.
 *
 * <p>
 * <strong>{@code specVersion} is nullable and its number is snapshotted.</strong> The
 * {@code fk_rm_batch_analysis_spec_version} foreign key is {@code ON DELETE SET NULL}, because deleting a raw material
 * cascades to its specification versions and to its batches simultaneously and {@code RESTRICT} would abort that delete
 * depending on cascade order. {@link #specVersionNumber} is stored so the UI still renders "V2" afterwards. An analysis
 * whose pin has been nulled is <em>read-only</em>: {@code BatchAnalysisService} refuses to update it (409), because
 * re-deriving the snapshot from a re-selected version would re-stamp criteria the analysis was never judged against. It
 * stays fully readable and cancellable.
 *
 * <p>
 * Mapping style: plain writable associations plus a cascading {@code @OneToMany}, matching the
 * {@link RawMaterialSpecificationVersion} / {@link RawMaterialSpecificationRow} / {@link SpecRowControlledValue} family
 * this aggregate mirrors, rather than the writable-UUID + read-only-association pair {@link RawmaterialBatch} uses.
 * Both are established in this domain; the aggregate shape decides it here, since the analysis, its rows and their
 * pinned vocabulary are written together in one transaction.
 *
 * @see RawmaterialBatchAnalysisRow
 * @see BatchAnalysisType
 * @since 4.5
 */
@Entity
@Table(name = "rawmaterial_batch_analysis",
        indexes = {@Index(name = "idx_rm_batch_analysis_batch_date", columnList = "batch_id, analysis_date"),
                @Index(name = "idx_rm_batch_analysis_spec_version", columnList = "spec_version_id"),
                @Index(name = "idx_rm_batch_analysis_type", columnList = "analysis_type_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawmaterialBatchAnalysis extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * The batch this analysis was performed on. Deleting the batch cascades to its analyses, their result rows and the
     * pinned vocabulary of those rows.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rm_batch_analysis_batch"))
    private RawmaterialBatch batch;

    /**
     * Calendar date the analysis was performed. A date with no instant — the client sends {@code yyyy-MM-dd}.
     */
    @Column(name = "analysis_date", nullable = false)
    @NotNull(message = "Analysis date is required")
    private LocalDate analysisDate;

    /**
     * Who performed the analysis, as free text rather than a {@code team_member} reference: the lab operator is
     * frequently not an application user. Defaulted from the session name by the client, but editable.
     */
    @Column(name = "performed_by", nullable = false, length = 200)
    @NotBlank(message = "Performed by is required")
    @Size(max = 200, message = "Performed by must not exceed 200 characters")
    private String performedBy;

    /**
     * The kind of analysis event, referencing the admin-managed {@code batch_analysis_type} reference table.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_type_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_rm_batch_analysis_type"))
    private BatchAnalysisType analysisType;

    /**
     * The specification version this analysis was judged against. Null once that version has been deleted — the foreign
     * key is {@code ON DELETE SET NULL} — which makes the analysis read-only but leaves it fully readable, because
     * every criterion lives on the rows.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spec_version_id", foreignKey = @ForeignKey(name = "fk_rm_batch_analysis_spec_version"))
    private RawMaterialSpecificationVersion specVersion;

    /**
     * Snapshot of the pinned version's number, written once at record time. This is the value the UI renders, and it
     * must survive the deletion {@link #specVersion} allows.
     */
    @Column(name = "spec_version_number", nullable = false)
    @NotNull(message = "Specification version number is required")
    private Integer specVersionNumber;

    /**
     * The analysis-level verdict, derived server-side from every row in the same transaction that writes them.
     * Constrained to the enum's constants in the database by {@code chk_rm_batch_analysis_verdict}.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "verdict", nullable = false, length = 50)
    @NotNull(message = "Verdict is required")
    private BatchAnalysisVerdict verdict;

    /**
     * A cancelled analysis stays listed and readable, struck through, and is excluded from every count.
     */
    @Builder.Default
    @Column(name = "cancelled", nullable = false)
    private Boolean cancelled = false;

    /**
     * Why the analysis was cancelled. Mandatory when {@link #cancelled} is true and forbidden otherwise, enforced in
     * the database by {@code chk_rm_batch_analysis_cancellation} — which also rejects a blank reason.
     */
    @Column(name = "cancellation_reason", columnDefinition = "text")
    private String cancellationReason;

    /**
     * The measured parameters of this analysis. Written together with the analysis in one transaction; read ordered
     * {@code specified DESC, analysis_definition.name} by the service, since a child table has no inherent order.
     */
    @Builder.Default
    @OneToMany(mappedBy = "analysis", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RawmaterialBatchAnalysisRow> rows = new ArrayList<>();
}
