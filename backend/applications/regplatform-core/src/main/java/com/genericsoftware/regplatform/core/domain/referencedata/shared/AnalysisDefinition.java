package com.genericsoftware.regplatform.core.domain.referencedata.shared;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Shared reference data entity that defines an analysis parameter.
 *
 * <p>
 * Analysis definitions are shared across modules (raw materials, formulas, etc.). Each definition specifies what kind
 * of result a specification row should contain via {@link AnalysisResultType}, constrained at the DB layer by
 * {@code chk_analysis_definition_result_type}. When {@code resultType = TEXT_CONTROLLED}, the accepted values are
 * defined per specification row ({@code spec_row_controlled_value}), not on this definition — the master-level
 * {@code controlled_values} vocabulary was removed in 4.3 (MP-594/MP-650).
 * </p>
 *
 * <p>
 * Example:
 *
 * <pre>
 * AnalysisDefinition pH = AnalysisDefinition.builder().name("pH").resultType(AnalysisResultType.NUMERIC).build();
 * </pre>
 * </p>
 *
 * @since 4.2
 */
@Entity
@Table(name = "analysis_definition")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisDefinition extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 200, unique = true)
    @NotBlank(message = "{validation.analysis.definition.name.required}")
    @Size(max = 200, message = "{validation.analysis.definition.name.size}")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "result_type", nullable = false, length = 50)
    @NotNull(message = "{validation.analysis.definition.result.type.required}")
    private AnalysisResultType resultType;

    /**
     * Whether specification rows referencing this definition must carry a unit.
     *
     * <p>
     * Only a signal: the unit itself is picked downstream, on the specification row
     * ({@code rawmaterial_specification_row.unit_id}). This definition never stores which unit.
     * </p>
     */
    @Builder.Default
    @Column(name = "has_unit", nullable = false)
    private Boolean hasUnit = false;

    /**
     * Whether this definition is active and available for use in new spec rows.
     */
    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
