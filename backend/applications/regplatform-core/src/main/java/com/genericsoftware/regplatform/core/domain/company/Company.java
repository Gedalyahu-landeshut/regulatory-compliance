package com.genericsoftware.regplatform.core.domain.company;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.referencedata.company.CompanyType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Company entity representing an organization in the system.
 *
 * <p>
 * Supports a self-referencing subsidiary relationship via {@code subsidiaryOfId} stored as a raw UUID column. Company
 * types are managed as reference data via a {@code @ManyToMany} relationship with the {@code company_type_assignment}
 * join table.
 *
 * @since 1.0
 */
@Entity
@Table(name = "company")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Company extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "web", length = 500)
    private String web;

    @Column(name = "total_revenue", length = 100)
    private String totalRevenue;

    @Column(name = "worldwide_workforce", length = 100)
    private String worldwideWorkforce;

    @Column(name = "company_code", length = 100, unique = true)
    private String companyCode;

    @Column(name = "is_subsidiary", nullable = false)
    private boolean isSubsidiary;

    @Column(name = "subsidiary_of_id")
    private UUID subsidiaryOfId;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "company_type_assignment", joinColumns = @JoinColumn(name = "company_id"),
            inverseJoinColumns = @JoinColumn(name = "company_type_id"))
    @Builder.Default
    private Set<CompanyType> companyTypes = new HashSet<>();
}
