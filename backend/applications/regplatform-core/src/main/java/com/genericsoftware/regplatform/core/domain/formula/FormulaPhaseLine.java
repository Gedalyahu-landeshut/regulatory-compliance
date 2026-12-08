package com.genericsoftware.regplatform.core.domain.formula;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialBatch;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * One line of a formula phase (MP-690, V032 {@code formula_phase_line}): a raw material OR a pre-mix formula, its
 * percentage, the QSP flag and its lot.
 *
 * <p>
 * A line references at most ONE of the two (MP-691): {@link #rawMaterial} on a raw-material line,
 * {@link #premixFormula} on a pre-mix line, neither on the empty line MP-690 creates before the formulator picks
 * anything. There is no discriminator field - what a line points at is its reference fields alone. "Never both" is
 * {@code chk_formula_phase_line_single_reference}; "exactly one on a FILLED line" spans no single column pair and is a
 * service rule, as are the nesting ceiling, indirect cycles and "the referenced formula must be a pre-mix".
 *
 * <p>
 * {@code formulaId} duplicates the phase's formula on purpose: the database pins it to the phase through the composite
 * foreign key {@code (formula_phase_id, formula_id)} and uses it for the "one QSP line per formula" partial unique
 * index (AC5). The service sets it from the phase's formula; it is never taken from a client.
 *
 * <p>
 * The lot is either TYPED ({@link #lot}, free text, AC22) or PICKED ({@link #batch}, a real batch of the line's raw
 * material, AC20-AC21) - never both, and a batch only once the line has a raw material. Both rules are CHECK
 * constraints and are also enforced by the service so they surface as precise messages.
 *
 * <p>
 * Every association is LAZY; readers load what they need with an explicit fetch join.
 *
 * @see FormulaPhase
 * @since 1.0
 */
@Entity
@Table(name = "formula_phase_line")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormulaPhaseLine extends AuditableEntity {

    /** Maximum length of a typed lot, matching {@code formula_phase_line.lot VARCHAR(255)}. */
    public static final int MAX_LOT_LENGTH = 255;

    /** Maximum length of the stored level code, matching {@code formula_phase_line.not_included_level VARCHAR(20)}. */
    public static final int MAX_NOT_INCLUDED_LEVEL_LENGTH = 20;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /** The formula this line belongs to - always the phase's formula. */
    @Column(name = "formula_id", nullable = false)
    private UUID formulaId;

    /** The phase holding this line. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formula_phase_id", nullable = false)
    private FormulaPhase phase;

    /** The raw material, {@code null} on an empty line created before the formulator picks one. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rawmaterial_id")
    private RawMaterial rawMaterial;

    /** The pre-mix formula this line references; {@code null} on a raw-material line and on an empty line. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "premix_formula_id")
    private Formula premixFormula;

    /** Percentage 0-100 with five decimals; {@code null} on an empty line and ignored on the QSP line. */
    @Column(name = "percentage", precision = 8, scale = 5)
    private BigDecimal percentage;

    /** Whether this is the formula's QSP line (at most one per formula). */
    @Builder.Default
    @Column(name = "is_qsp", nullable = false)
    private Boolean isQsp = false;

    /** The typed free-text lot, mutually exclusive with {@link #batch}. */
    @Column(name = "lot", length = MAX_LOT_LENGTH)
    private String lot;

    /** The picked batch of the line's raw material, mutually exclusive with {@link #lot}. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rawmaterial_batch_id")
    private RawmaterialBatch batch;

    /** Position of the line within its phase, {@code 0..n-1}. */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    /** Weighed in the lab, excluded from regulatory documents. Never {@code null}. */
    @Builder.Default
    @Column(name = "not_included", nullable = false)
    private Boolean notIncluded = false;

    /** Where the exclusion applies; {@code null} unless the flag is set on a formula that is itself a pre-mix. */
    @Enumerated(EnumType.STRING)
    @Column(name = "not_included_level", length = MAX_NOT_INCLUDED_LEVEL_LENGTH)
    private NotIncludedLevel notIncludedLevel;

    /**
     * This line's short operating instruction (MP-723 AC3), e.g. {@code "add below 35 °C"}.
     *
     * <p>
     * It rides the line's own identity, so it stays on this line through a reorder, a change of phase, a drag into
     * another phase and a rename of its phase - none of which change the row. It is writable on a line holding NO raw
     * material, since {@link #rawMaterial} is nullable by design.
     *
     * <p>
     * Distinct from {@link #lot}, which is a lot NUMBER for traceability, is mutually exclusive with {@link #batch} and
     * is deliberately not copied when a formula is duplicated. {@code TEXT} with no length: AC13 forbids a limit.
     *
     * @since 1.0
     */
    @Column(name = "instruction", columnDefinition = "TEXT")
    private String instruction;
}
