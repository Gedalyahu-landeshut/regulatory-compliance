package com.genericsoftware.regplatform.core.domain.project;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.brand.Brand;
import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.milestonetemplate.MilestoneTemplate;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulationProductType;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Lab;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Project entity - the top-level entity in the Formulation hierarchy (Project &gt; Variant &gt; Formula &gt; Batch).
 *
 * <p>
 * Carries the commercial brief, regulatory context, team, and planning milestones for a formulation effort. Follows the
 * same relation conventions as {@code Brand}: single-valued references ({@code projectStatus}, {@code brand},
 * {@code formulationProductType}, {@code lab}, {@code subcontractor}) are plain {@code @ManyToOne} FK columns; the
 * multi-valued team relationship is a dedicated join entity ({@link ProjectTeamMember}) because it carries a per-member
 * role payload.
 *
 * <p>
 * {@code code} is a frozen string assigned at creation time (optionally auto-suggested, see {@code ProjectCodeService})
 * - editing it after child entities (Variants) exist is allowed but does not cascade to already-created children,
 * matching the MP-607 spec.
 *
 * @since 1.0
 */
@Entity
@Table(name = "project",
        indexes = {@Index(name = "idx_project_name", columnList = "name"),
                @Index(name = "idx_project_code", columnList = "code"),
                @Index(name = "idx_project_project_status_id", columnList = "project_status_id"),
                @Index(name = "idx_project_rinse_status_id", columnList = "rinse_status_id"),
                @Index(name = "idx_project_brand_id", columnList = "brand_id"),
                @Index(name = "idx_project_formulation_product_type_id", columnList = "formulation_product_type_id"),
                @Index(name = "idx_project_lab_id", columnList = "lab_id"),
                @Index(name = "idx_project_subcontractor_company_id", columnList = "subcontractor_company_id"),
                @Index(name = "idx_project_target_launch_date", columnList = "target_launch_date")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Project extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name", nullable = false, unique = true, length = 255)
    private String name;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "rinse_status_id", nullable = false)
    private RinseStatus rinseStatus;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "project_status_id", nullable = false)
    private ProjectStatus projectStatus;

    @Column(name = "status_reason", columnDefinition = "TEXT")
    private String statusReason;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "brand_id")
    private Brand brand;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "formulation_product_type_id")
    private FormulationProductType formulationProductType;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "lab_id")
    private Lab lab;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subcontractor_company_id")
    private Company subcontractor;

    @Column(name = "target_launch_date")
    private LocalDate targetLaunchDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "source_template_id")
    private MilestoneTemplate sourceTemplate;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    // ── Brief (MP-729) ── free text, NULL when not set.
    @Column(name = "target_consumer", columnDefinition = "TEXT")
    private String targetConsumer;

    @Column(name = "claims", columnDefinition = "TEXT")
    private String claims;

    @Column(name = "formulation_constraints", columnDefinition = "TEXT")
    private String formulationConstraints;

    @Column(name = "packaging_constraints", columnDefinition = "TEXT")
    private String packagingConstraints;

    // ── Pricing (MP-729) ── chk_project_price_target_currency: any target set requires a currency; a currency alone
    // is allowed. The three new @ManyToOne below are LAZY, unlike the EAGER references above: only the project detail
    // view shows them, and EAGER would add a join to every page of ProjectService.search.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_code", referencedColumnName = "code")
    private Currency currency;

    @Column(name = "cost_price_target", precision = 14, scale = 4)
    private BigDecimal costPriceTarget;

    @Column(name = "distributor_price_target", precision = 14, scale = 4)
    private BigDecimal distributorPriceTarget;

    @Column(name = "retail_price_target", precision = 14, scale = 4)
    private BigDecimal retailPriceTarget;

    // ── Samples (MP-729) ── each amount and its unit are both set or both NULL (chk_project_sample_quantity_unit,
    // chk_project_bulk_weight_unit). The unit's type (COUNT / WEIGHT) is checked by the service, not the database.
    @Column(name = "sample_quantity", precision = 12, scale = 3)
    private BigDecimal sampleQuantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_quantity_unit_id")
    private Unit sampleQuantityUnit;

    @Column(name = "bulk_weight", precision = 12, scale = 3)
    private BigDecimal bulkWeight;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_weight_unit_id")
    private Unit bulkWeightUnit;

    // ── Regulatory (MP-729) ── plain link tables with a composite PK and no payload, mapped like Brand.companies but
    // LAZY: EAGER would load both link tables on every project load and every search page. A read that returns them
    // must load them explicitly (fetch join or @EntityGraph).
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "project_application_use", joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "application_id"))
    @Builder.Default
    private Set<SubstanceApplicationAndUse> applicationUses = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "project_target_market", joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "country_code", referencedColumnName = "code"))
    @Builder.Default
    private Set<Country> targetMarkets = new HashSet<>();

    // @BatchSize(20) matches the default page size (see @PageableDefault(size = 20) on the search controllers): when a
    // page of projects is mapped to ProjectSummaryResponse and each entity's lazy milestones/team is touched,
    // Hibernate loads them in one batched IN(...) query per collection instead of one query per project (N+1).
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    @BatchSize(size = 20)
    @Builder.Default
    private List<ProjectMilestone> milestones = new ArrayList<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
    @OrderBy("changedAt DESC")
    @Builder.Default
    private List<ProjectStatusHistory> statusHistory = new ArrayList<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @BatchSize(size = 20)
    @Builder.Default
    private List<ProjectTeamMember> team = new ArrayList<>();

    /**
     * Replaces this project's milestones wholesale, re-linking each milestone back to this project.
     *
     * <p>
     * Used by {@code applyMilestoneTemplate}, which replaces (never merges) a project's milestones with a template's
     * ordered steps, per the MP-642/MP-607 spec.
     *
     * @param newMilestones the new ordered milestones (must already have {@code sortOrder} set)
     */
    public void replaceMilestones(List<ProjectMilestone> newMilestones) {
        milestones.clear();
        newMilestones.forEach(milestone -> milestone.setProject(this));
        milestones.addAll(newMilestones);
    }

    /**
     * Returns whether this project is late: it has a target launch date in the past and is not in a terminal status
     * (Completed/Cancelled).
     *
     * <p>
     * Deliberately not persisted - always derived at read time from {@code targetLaunchDate} and
     * {@code projectStatus.name}, matching the frontend mock's client-side derivation and avoiding a stored value that
     * could drift from the current date.
     *
     * @param today the current date to compare against (injected for testability)
     * @return true if the project is late
     */
    public boolean isLate(LocalDate today) {
        if (targetLaunchDate == null) {
            return false;
        }
        boolean isTerminalStatus = "Completed".equalsIgnoreCase(projectStatus.getName())
                || "Cancelled".equalsIgnoreCase(projectStatus.getName());
        return targetLaunchDate.isBefore(today) && !isTerminalStatus;
    }
}
