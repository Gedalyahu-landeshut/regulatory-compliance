package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisResultType;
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
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * One measured parameter inside a {@link RawmaterialBatchAnalysis} (MP-689).
 *
 * <p>
 * The row carries <strong>both</strong> the pinned specification criterion ({@code spec*}, {@link #unit} and
 * {@link #controlledValues}) and the measured result ({@link #numericValue} / {@link #textValue} /
 * {@link #manualVerdict}). The {@code spec*} columns are a snapshot: {@code BatchAnalysisService} derives them once,
 * from the analysis's pinned specification version, and never updates them — the request's own {@code spec*} fields are
 * ignored. That is what makes a row's {@link #verdict} reproducible from the row alone, with no join to the
 * specification, which is the durability property the whole feature rests on.
 *
 * <p>
 * {@link #resultType} is stamped from the pinned version for the same reason V025 gives for
 * {@code rawmaterial_specification_row.type}: it decides which widget rendered the result and which branch judged it,
 * so editing an {@link AnalysisDefinition} from {@code NUMERIC} to {@code TEXT_FREE} must not reinterpret a measurement
 * already taken.
 *
 * <p>
 * What is <em>not</em> part of the judged criterion is deliberately not snapshotted and is read through a foreign key
 * instead — the parameter's display name via {@link #analysisDefinition} and the unit's code via {@link #unit}. Those
 * are labels of the same entity and a rename should propagate; both foreign keys are {@code ON DELETE RESTRICT}, which
 * is what keeps reading them safe.
 *
 * <p>
 * Constraints enforced in the database, none of which Hibernate can see: {@code uq_rm_batch_analysis_row_definition} (a
 * parameter appears at most once per analysis), {@code chk_rm_batch_analysis_row_result_by_type},
 * {@code chk_rm_batch_analysis_row_manual_verdict} (only {@code TEXT_FREE} carries a manual verdict),
 * {@code chk_rm_batch_analysis_row_spec_exclusivity}, {@code chk_rm_batch_analysis_row_spec_min_max}, and
 * {@code chk_rm_batch_analysis_row_unspecified} (an unspecified parameter carries no criterion and is always
 * {@code NOT_APPLICABLE}). The service normalises the measured fields against the stamped {@link #resultType} before
 * insert, so those CHECKs are a backstop rather than the first line of defence.
 *
 * @see RawmaterialBatchAnalysis
 * @see BatchAnalysisRowControlledValue
 * @since 4.5
 */
@Entity
@Table(name = "rawmaterial_batch_analysis_row",
        uniqueConstraints = @UniqueConstraint(name = "uq_rm_batch_analysis_row_definition",
                columnNames = {"analysis_id", "analysis_definition_id"}),
        indexes = {@Index(name = "idx_rm_batch_analysis_row_unit_id", columnList = "unit_id"),
                @Index(name = "idx_rm_batch_analysis_row_analysis_definition_id",
                        columnList = "analysis_definition_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawmaterialBatchAnalysisRow extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * The analysis this row belongs to. Deleting the analysis cascades to its rows.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_rm_batch_analysis_row_analysis"))
    private RawmaterialBatchAnalysis analysis;

    /**
     * The parameter measured. The display name is read through this association rather than copied, which is only safe
     * because the foreign key is {@code ON DELETE RESTRICT}: a definition used by a recorded analysis is deactivated,
     * never deleted.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_definition_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_rm_batch_analysis_row_definition"))
    private AnalysisDefinition analysisDefinition;

    /**
     * Result type stamped from the pinned specification row at record time, decoupling this historical row from future
     * changes to the definition. Constrained in the database by {@code chk_rm_batch_analysis_row_result_type}, which
     * rejects {@code PASS_FAIL} exactly as {@code chk_analysis_definition_result_type} does one table over.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "result_type", nullable = false, length = 50)
    @NotNull(message = "Result type is required")
    private AnalysisResultType resultType;

    /**
     * False for a parameter added by hand via "+ Add parameter", i.e. absent from the pinned specification version.
     * Such a row carries no criterion and is always {@code NOT_APPLICABLE}, so it can never move the analysis verdict
     * whatever value it is given ({@code chk_rm_batch_analysis_row_unspecified}). No database default: the service
     * always states it.
     */
    @Column(name = "specified", nullable = false)
    @NotNull(message = "Specified flag is required")
    private Boolean specified;

    /**
     * Expected text, pinned from the specification row. Mutually exclusive with {@link #specNumericValue}.
     */
    @Column(name = "spec_text_value", length = 500)
    @Size(max = 500, message = "Specification text value must not exceed 500 characters")
    private String specTextValue;

    /**
     * Exact expected value, pinned from the specification row. Mutually exclusive with {@link #specTextValue}.
     */
    @Column(name = "spec_numeric_value", precision = 20, scale = 6)
    private BigDecimal specNumericValue;

    /**
     * Pinned lower bound.
     */
    @Column(name = "spec_min_value", precision = 20, scale = 6)
    private BigDecimal specMinValue;

    /**
     * Pinned upper bound. Never below {@link #specMinValue} ({@code chk_rm_batch_analysis_row_spec_min_max}).
     */
    @Column(name = "spec_max_value", precision = 20, scale = 6)
    private BigDecimal specMaxValue;

    /**
     * The unit the pinned criterion and the measured value are expressed in. The <em>pointer</em> is snapshotted, not
     * the code: an edit to the specification row's unit does not reach this row, while a rename of the unit itself
     * should propagate. Same shape as {@code rawmaterial_specification_row.unit_id}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_id", foreignKey = @ForeignKey(name = "fk_rm_batch_analysis_row_unit"))
    private Unit unit;

    /**
     * Measured numeric result, only for {@code NUMERIC} rows. Compare against the pinned limits with
     * {@code BigDecimal.compareTo(...) == 0}, never {@code equals(...)}: the pinned values arrive at scale 6 while a
     * request value parses at scale 0, and {@code equals} is scale-sensitive.
     */
    @Column(name = "numeric_value", precision = 20, scale = 6)
    private BigDecimal numericValue;

    /**
     * Measured text result, only for {@code TEXT_FREE} and {@code TEXT_CONTROLLED} rows. {@code VARCHAR(500)} because
     * the limit is a real rule here: a {@code TEXT_CONTROLLED} value must be one of the pinned vocabulary values, which
     * are themselves {@code VARCHAR(500)}. Prose belongs in {@link #comment}.
     */
    @Column(name = "text_value", length = 500)
    @Size(max = 500, message = "Text value must not exceed 500 characters")
    private String textValue;

    /**
     * The user-set pass/fail judgement, {@code TEXT_FREE} only — the single manually judged result type.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "manual_verdict", length = 50)
    private BatchAnalysisManualVerdict manualVerdict;

    /**
     * Free prose about this measurement.
     */
    @Column(name = "comment", columnDefinition = "text")
    private String comment;

    /**
     * The verdict of this parameter, derived server-side on create and on update and never accepted from the request.
     * Null means "awaiting result" — the parameter is specified but has not been measured yet.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "verdict", length = 50)
    private BatchAnalysisRowVerdict verdict;

    /**
     * Snapshot of the acceptable values the pinned specification row listed, for a {@code TEXT_CONTROLLED} parameter.
     * Snapshotted rather than read live because the specification row and its whole version can both be deleted, which
     * would leave a reopened Incomplete analysis rendering an empty select.
     */
    @Builder.Default
    @OneToMany(mappedBy = "analysisRow", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BatchAnalysisRowControlledValue> controlledValues = new ArrayList<>();
}
