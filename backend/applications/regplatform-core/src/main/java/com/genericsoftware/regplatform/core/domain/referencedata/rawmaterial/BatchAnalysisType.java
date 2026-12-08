package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
 * BatchAnalysisType reference data entity classifying the kind of analysis performed on a raw material batch (MP-689).
 *
 * <p>
 * Modeled as admin-managed reference data rather than a fixed Java enum, per the "Enums vs. Reference Data" rule and
 * following the two nearest precedents in this feature area ({@link BatchStatus} from MP-647 and
 * {@link BatchAuditEventType} from V027): "which kinds of analysis do we perform?" is a lab-process list, not a fact
 * about the code, so a customer wanting a <em>Stability study</em> type must not need a deploy. The two codes
 * {@code INCOMING_CONTROL} and {@code RETEST} are seeded by migration V030.
 *
 * <p>
 * One coupling this creates, stated: the batch proposal logic branches on the literal code {@code RETEST} to offer a
 * new retest date, so that <em>code</em> is load-bearing while its label, its {@code active} flag and any admin-created
 * additional types are free. An unknown type simply produces no retest proposal, which degrades correctly. This is the
 * same exposure {@link BatchAuditEventType} already ships with, handled the same way: the seeded codes are not renamed.
 *
 * <p>
 * Example:
 *
 * <pre>
 * BatchAnalysisType type = BatchAnalysisType.builder().code("RETEST").label("Retest").build();
 * </pre>
 *
 * @since 4.5
 */
@Entity
@Table(name = "batch_analysis_type",
        uniqueConstraints = @UniqueConstraint(name = "uq_batch_analysis_type_code", columnNames = {"code"}))
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BatchAnalysisType extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /**
     * Stable machine-readable identifier, unique across analysis types (e.g. {@code RETEST}).
     */
    @Column(name = "code", nullable = false, length = 50)
    @NotBlank(message = "Batch analysis type code is required")
    @Size(max = 50, message = "Batch analysis type code must not exceed 50 characters")
    private String code;

    /**
     * Human-readable label shown in the UI (e.g. "Incoming control").
     */
    @Column(name = "label", nullable = false, length = 150)
    @NotBlank(message = "Batch analysis type label is required")
    @Size(max = 150, message = "Batch analysis type label must not exceed 150 characters")
    private String label;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
