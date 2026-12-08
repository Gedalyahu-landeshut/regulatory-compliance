package com.genericsoftware.regplatform.core.domain.formula;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * One named phase of a formula's composition (MP-690, V032 {@code formula_phase}).
 *
 * <p>
 * A composition is an ordered list of phases, each holding an ordered list of {@link FormulaPhaseLine lines}. The label
 * is free text and unique per formula; {@code ""} is a legal label (lines entered without a phase). The service always
 * writes the label TRIMMED, so {@code "Phase A"} and {@code "Phase A "} cannot both exist. Case is not folded.
 *
 * <p>
 * {@code formulaId} is a plain column rather than an association: nothing on this side navigates to the formula, and
 * the composite foreign key from {@code formula_phase_line} needs only the value.
 *
 * <p>
 * {@code sortOrder} is the phase's position within the formula, renumbered {@code 0..n-1} by the service; its unique
 * constraint is {@code DEFERRABLE INITIALLY DEFERRED}, so a reorder may pass through duplicates inside one transaction.
 *
 * @see FormulaPhaseLine
 * @since 1.0
 */
@Entity
@Table(name = "formula_phase")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormulaPhase extends AuditableEntity {

    /** Maximum length of a phase label, matching {@code formula_phase.label VARCHAR(255)}. */
    public static final int MAX_LABEL_LENGTH = 255;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /** The formula this phase belongs to. */
    @Column(name = "formula_id", nullable = false)
    private UUID formulaId;

    /** Trimmed free-text label, unique per formula; {@code ""} for lines entered without a phase. */
    @Builder.Default
    @Column(name = "label", nullable = false, length = MAX_LABEL_LENGTH)
    private String label = "";

    /** Position of the phase within the formula, {@code 0..n-1}. */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    /**
     * This phase's operating procedure (MP-723 AC2): the method for this phase alone.
     *
     * <p>
     * It sits on the phase row, which is what makes a rename free: renaming writes only {@link #label}, so the row
     * keeps its {@code id}, its {@link #sortOrder} and this procedure (AC6). A phase emptied of its last lines is
     * deleted by the service and takes its procedure with it (AC8).
     *
     * <p>
     * {@code TEXT} with no length (AC13 forbids a limit) and nullable, unlike the sibling {@link #label}, which is
     * {@code NOT NULL DEFAULT ""} because every phase has a name: a procedure is genuinely optional and {@code null} is
     * the honest value for "none was written".
     *
     * @since 1.0
     */
    @Column(name = "operating_procedure", columnDefinition = "TEXT")
    private String operatingProcedure;
}
