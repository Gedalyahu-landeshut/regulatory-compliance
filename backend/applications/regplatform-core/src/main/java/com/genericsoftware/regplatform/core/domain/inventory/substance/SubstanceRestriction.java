package com.genericsoftware.regplatform.core.domain.inventory.substance;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Substance restriction entity for cosmetic substances.
 *
 * <p>
 * Represents substance restrictions applied to substances in different geographic areas. Includes restriction type,
 * maximum percentage limits, applicable uses, and regulatory references. All modifications are tracked via audit
 * fields.
 *
 * <p>
 * Example:
 * 
 * <pre>
 * SubstanceRestriction restriction = SubstanceRestriction.builder().substance(phenoxyethanol).country(asean)
 *         .substanceRestrictionType(SubstanceRestrictionType.REGULATED).maximumPercentage(new BigDecimal("1.000000"))
 *         .substanceApplicationsAndUses(List.of(lipsApplication, bodyApplication))
 *         .observations("Listed in annex VI as preservative").build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "substance_restriction")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubstanceRestriction extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "substance_id", nullable = false)
    @NotNull(message = "Substance is required")
    private Substance substance;

    @ManyToOne(optional = false)
    @JoinColumn(name = "country_code", referencedColumnName = "code", nullable = false)
    @NotNull(message = "Country is required")
    private Country country;

    @Enumerated(EnumType.STRING)
    @Column(name = "substance_restriction_type", nullable = false, length = 50)
    @NotNull(message = "Restriction type is required")
    private SubstanceRestrictionType substanceRestrictionType;

    @Column(name = "maximum_percentage", precision = 9, scale = 6)
    @DecimalMin(value = "0.0", message = "Maximum percentage must be at least 0")
    @DecimalMax(value = "100.0", message = "Maximum percentage must not exceed 100")
    private BigDecimal maximumPercentage;

    @ManyToMany
    @JoinTable(name = "restriction_applications", joinColumns = @JoinColumn(name = "restriction_id"),
            inverseJoinColumns = @JoinColumn(name = "application_id"))
    @Builder.Default
    private List<SubstanceApplicationAndUse> substanceApplicationsAndUses = new ArrayList<>();

    @Column(name = "application_and_use_notes", columnDefinition = "TEXT")
    private String applicationAndUseNotes;

    @Column(name = "observations", length = 5000)
    @Size(max = 5000, message = "Observations must not exceed 5000 characters")
    private String observations;

    @Column(name = "internal_comment", length = 5000)
    @Size(max = 5000, message = "Internal comment must not exceed 5000 characters")
    private String internalComment;

    @Column(name = "labeling_requirements", length = 5000)
    @Size(max = 5000, message = "Labeling requirements must not exceed 5000 characters")
    private String labelingRequirements;

    @Column(name = "regulatory_reference", length = 2000)
    @Size(max = 2000, message = "Regulatory reference must not exceed 2000 characters")
    private String regulatoryReference;

    @Column(name = "date_of_revision")
    private LocalDate dateOfRevision;

    @Column(name = "source", length = 1000)
    @Size(max = 1000, message = "Source must not exceed 1000 characters")
    private String source;

    @Column(name = "regulatory_category", length = 500)
    @Size(max = 500, message = "Regulatory category must not exceed 500 characters")
    private String regulatoryCategory;

    @Column(name = "safety_concern", length = 1000)
    @Size(max = 1000, message = "Safety concern must not exceed 1000 characters")
    private String safetyConcern;

    @Column(name = "initial_listing_date")
    private LocalDate initialListingDate;

    @Column(name = "allowed_until")
    private LocalDate allowedUntil;
}
