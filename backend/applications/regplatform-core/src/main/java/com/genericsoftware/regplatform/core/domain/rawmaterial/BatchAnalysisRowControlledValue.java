package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * One acceptable vocabulary value pinned onto a {@link RawmaterialBatchAnalysisRow} whose result type is
 * {@code TEXT_CONTROLLED} (MP-689).
 *
 * <p>
 * A snapshot of what the pinned specification row listed at record time, not a live read of it. Both {@code DELETE
 * .../rows/{rowId}} and the specification-version delete exist, so a live read can return <em>nothing</em> for an
 * analysis that was recorded against a real vocabulary; the snapshot keeps the row self-contained, consistent with
 * every other {@code spec*} column on its parent.
 *
 * <p>
 * A dedicated child table rather than a JSON array, following {@link SpecRowControlledValue}: V007 stored a vocabulary
 * as {@code analysis_definition.controlled_values jsonb} and V025 deliberately moved it out to a child table.
 * Reintroducing {@code jsonb} for the same kind of list, in the same domain, would put the schema back where the
 * repository just moved it from. The table name drops the long parent prefix, the same precedent
 * {@code spec_row_controlled_value} set.
 *
 * @see RawmaterialBatchAnalysisRow
 * @since 4.5
 */
@Entity
@Table(name = "batch_analysis_row_controlled_value",
        uniqueConstraints = @UniqueConstraint(name = "uq_batch_analysis_row_controlled_value",
                columnNames = {"analysis_row_id", "value"}))
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BatchAnalysisRowControlledValue extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * The result row this value belongs to. Deleting the row cascades to its pinned vocabulary.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_row_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_batch_analysis_row_controlled_value_row"))
    private RawmaterialBatchAnalysisRow analysisRow;

    /**
     * The acceptable value, unique within its row ({@code uq_batch_analysis_row_controlled_value}).
     */
    @Column(name = "value", nullable = false, length = 500)
    @NotBlank(message = "Controlled value is required")
    @Size(max = 500, message = "Controlled value must not exceed 500 characters")
    private String value;
}
