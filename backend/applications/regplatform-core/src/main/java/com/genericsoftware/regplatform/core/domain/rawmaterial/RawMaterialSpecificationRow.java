package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.AnalysisDefinition;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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
 * A single specification row within a {@link RawMaterialSpecificationVersion}.
 *
 * <p>
 * Each row references an {@link AnalysisDefinition} and stores a result value. {@code textValue} and
 * {@code numericValue} are mutually exclusive (enforced by DB CHECK constraint {@code chk_spec_value_exclusivity}). The
 * {@code type} column is stamped from the definition at row creation time to decouple history from future changes to
 * the definition.
 * </p>
 *
 * <p>
 * An {@link AnalysisDefinition} may appear at most once per version (enforced by
 * {@code uq_rm_spec_row_version_analysis}); {@code RawMaterialSpecificationService} pre-checks this so the caller gets
 * a 409 naming the definition rather than a raw constraint violation.
 * </p>
 *
 * @since 4.2
 */
@Entity
@Table(name = "rawmaterial_specification_row",
        uniqueConstraints = @UniqueConstraint(name = "uq_rm_spec_row_version_analysis",
                columnNames = {"version_id", "analysis_definition_id"}))
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialSpecificationRow extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "version_id", nullable = false)
    private RawMaterialSpecificationVersion version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_definition_id", nullable = false)
    private AnalysisDefinition analysisDefinition;

    /**
     * Result type stamped from the analysis definition at row creation. Decouples the row's historical type from future
     * changes to the definition.
     */
    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @Column(name = "text_value", length = 500)
    private String textValue;

    @Column(name = "numeric_value", precision = 20, scale = 6)
    private BigDecimal numericValue;

    @Column(name = "min_value", precision = 20, scale = 6)
    private BigDecimal minValue;

    @Column(name = "max_value", precision = 20, scale = 6)
    private BigDecimal maxValue;

    @Column(name = "reference_method", length = 500)
    private String referenceMethod;

    @Column(name = "method", length = 500)
    private String method;

    @Column(name = "comment", columnDefinition = "text")
    private String comment;

    /**
     * The unit this row's value is expressed in. Only meaningful when the row's analysis definition has
     * {@code hasUnit = true} — a cross-row rule enforced by {@code RawMaterialSpecificationService}, not by a CHECK.
     *
     * <p>
     * Unit <em>type</em> is deliberately not stored: it is a UI-only filter that narrows the unit dropdown, and the
     * chosen unit already implies its type via {@code unit.unit_type_id}.
     * </p>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_id")
    private Unit unit;

    /**
     * This row's own vocabulary when {@code type = TEXT_CONTROLLED}. Add-only; at least one value is required to save,
     * enforced by {@code RawMaterialSpecificationService}.
     */
    @Builder.Default
    @OneToMany(mappedBy = "specificationRow", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SpecRowControlledValue> controlledValues = new ArrayList<>();
}
