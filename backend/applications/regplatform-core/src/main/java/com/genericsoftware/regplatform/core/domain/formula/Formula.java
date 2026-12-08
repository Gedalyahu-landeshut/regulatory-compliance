package com.genericsoftware.regplatform.core.domain.formula;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Formula entity - level 3 of the Formulation hierarchy ({@code Project &gt; Variant &gt; Formula &gt; Batch}) and the
 * regulatory unit of record (MP-612 §2.1).
 *
 * <p>
 * {@code code} is unique GLOBALLY rather than per Variant: §2.1 says so explicitly, and §3.2's "duplicate from another
 * formula" search spans all Projects and Variants, so a code must identify a formula on its own.
 *
 * <p>
 * {@code duplicatedFromCode} stores the source formula's CODE rather than a foreign key (§2.1): provenance must survive
 * the source formula being renamed or deleted, which a foreign key would either block or null out.
 *
 * <p>
 * There is no stored "composition sums to 100%" flag: MP-709 removed the QSP = 100% submission check, and V033 dropped
 * the {@code qsp_complete} column that backed it.
 *
 * <p>
 * Whether this formula's composition is locked is never inferred from the status code - it is read from
 * {@link FormulaStatus#getLocksComposition()} (§4.4).
 *
 * @see FormulaStatus
 * @see FormulaAuditEvent
 * @since 1.0
 */
@Entity
@Table(name = "formula",
        indexes = {@Index(name = "idx_formula_variant_id", columnList = "variant_id"),
                @Index(name = "idx_formula_code", columnList = "code"),
                @Index(name = "idx_formula_site_id", columnList = "site_id"),
                @Index(name = "idx_formula_formulator_id", columnList = "formulator_id"),
                @Index(name = "idx_formula_status_id", columnList = "formula_status_id")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Formula extends AuditableEntity {

    /** Default batch weight in grams used to compute quantities to weigh (§2.1). */
    public static final BigDecimal DEFAULT_REFERENCE_WEIGHT_G = new BigDecimal("100.000");

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    /** Parent Variant. The Project is resolved through the Variant. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false)
    private Variant variant;

    /** Globally unique formula code, suggested as {@code [VariantCode].[NN]} (e.g. {@code PRJ5234MA-1.04}). */
    @Column(name = "code", nullable = false, unique = true, length = 100)
    private String code;

    /** Optional ERP / industrial-system code. */
    @Column(name = "external_code", length = 100)
    private String externalCode;

    /** Optional free-text name. */
    @Column(name = "name", length = 255)
    private String name;

    /**
     * Manufacturing site, reusing the shared {@code site} reference table. Determines the site-specific raw material
     * codes and prices of the composition, which is why §2.1 allows changing it only while the composition is unlocked.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "site_id", nullable = false)
    private Site site;

    /** The formulator responsible for this formula, drawn from the shared {@code team_member} list. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formulator_id", nullable = false)
    private TeamMember formulator;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formula_status_id", nullable = false)
    private FormulaStatus status;

    /** Batch weight used to compute quantities to weigh, in grams. Defaults to 100 g. */
    @Builder.Default
    @Column(name = "reference_weight_g", nullable = false, precision = 12, scale = 3)
    private BigDecimal referenceWeightG = DEFAULT_REFERENCE_WEIGHT_G;

    /**
     * Short one-line rationale for why THIS version exists (§2.1). Offered at creation and editable through the
     * attributes dialog; MP-687's version history renders it as its "Reason for this version" column.
     *
     * <p>
     * Deliberately distinct from {@link #notes}: this is a per-version fact that stops changing once the next version
     * exists, which is why it is length-bounded rather than free text.
     */
    @Column(name = "version_reason", length = 255)
    private String versionReason;

    /**
     * The formulator's lab notebook: free-length working notes that accumulate over the whole life of the formula. Kept
     * as {@code TEXT} on purpose - it is not a one-liner. For why a version exists, see {@link #versionReason}.
     */
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * The formula's general operating procedure (MP-723 AC1): HOW the formula is made - the order of the phases, the
     * heating, the mixing - for the whole formula.
     *
     * <p>
     * Deliberately NOT part of {@link #notes}, which V029 kept as the formulator's lab notebook rather than the
     * instructions for making the product. {@code TEXT} with no length: MP-723 AC13 forbids a length limit.
     *
     * <p>
     * {@code null} means "not set", which is true of every row predating MP-723; a blank write is normalised back to
     * {@code null} so "not set" has one spelling, and readers serve it as {@code ""}.
     *
     * @since 1.0
     */
    @Column(name = "operating_procedure", columnDefinition = "TEXT")
    private String operatingProcedure;

    /** When true this formula may be consumed as an ingredient by other formulas (§5). */
    @Builder.Default
    @Column(name = "is_premix", nullable = false)
    private Boolean isPremix = false;

    /** Code of the formula this one was duplicated from, or {@code null} for a blank formula (§2.1, §3.2). */
    @Column(name = "duplicated_from_code", length = 100)
    private String duplicatedFromCode;
}
