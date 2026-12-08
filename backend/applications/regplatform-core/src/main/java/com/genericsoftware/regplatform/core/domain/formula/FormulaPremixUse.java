package com.genericsoftware.regplatform.core.domain.formula;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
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

import java.util.UUID;

/**
 * Records that one Formula consumes another as a pre-mix ingredient (MP-612 §4.5, §5.1).
 *
 * <p>
 * This is the only piece of composition MP-612 needs: it answers §4.5's "this formula is used as a pre-mix in X
 * daughter formula(s)", which gates turning the pre-mix flag off. The ingredient rows themselves - quantities,
 * percentages, lots - arrive with the composition grid in MP-690.
 *
 * <p>
 * {@link #formula} is the DAUGHTER (the consumer) and {@link #premixFormula} is the pre-mix being consumed.
 *
 * <p>
 * The pair is UNIQUE: one row per {@code (formula, pre-mix)} however many composition lines name the pre-mix. The
 * constraint itself was created by V028 as {@code uq_formula_premix_use} and is only DECLARED here - no migration adds
 * it, and {@code ddl-auto=validate} does not check unique constraints. Declaring it matters because the H2 and
 * PostgreSQL test harnesses generate their schema from these annotations and run no Flyway: without this line the
 * constraint {@code FormulaPremixUseRepository#insertUseIfAbsent} relies on would be absent from every test schema, and
 * an idempotence test would pass for the wrong reason.
 *
 * @see Formula
 * @since 1.0
 */
@Entity
@Table(name = "formula_premix_use",
        uniqueConstraints = @UniqueConstraint(name = "uq_formula_premix_use",
                columnNames = {"formula_id", "premix_formula_id"}),
        indexes = {@Index(name = "idx_formula_premix_use_formula_id", columnList = "formula_id"),
                @Index(name = "idx_formula_premix_use_premix_formula_id", columnList = "premix_formula_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormulaPremixUse extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /** The daughter formula that consumes the pre-mix. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formula_id", nullable = false)
    private Formula formula;

    /** The pre-mix formula being consumed. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "premix_formula_id", nullable = false)
    private Formula premixFormula;
}
