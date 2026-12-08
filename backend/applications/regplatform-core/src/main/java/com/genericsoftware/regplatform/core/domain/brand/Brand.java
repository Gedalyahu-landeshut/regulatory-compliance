package com.genericsoftware.regplatform.core.domain.brand;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandType;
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
import jakarta.persistence.ManyToOne;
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
 * Brand entity representing a client, internal unit, or event in the formulation domain.
 *
 * <p>
 * Brand type and brand status are managed as reference data via {@code @ManyToOne} relationships. Brand-to-company
 * association is a many-to-many relationship via the {@code brand_company_link} junction table. The logo is stored as a
 * raw {@code DocumentCore} id rather than a JPA relation; lifecycle is managed by {@code BrandService} through
 * {@code DocumentCoreService}.
 *
 * @since 1.0
 */
@Entity
@Table(name = "brand")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Brand extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name", nullable = false, unique = true, length = 255)
    private String name;

    @Column(name = "brand_code", length = 100, unique = true)
    private String brandCode;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "brand_type_id", nullable = false)
    private BrandType brandType;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "brand_status_id", nullable = false)
    private BrandStatus brandStatus;

    @Column(name = "address_street", length = 500)
    private String addressStreet;

    @Column(name = "address_city", length = 255)
    private String addressCity;

    @Column(name = "address_postcode", length = 20)
    private String addressPostcode;

    @Column(name = "address_country", length = 100)
    private String addressCountry;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "logo_document_id")
    private UUID logoDocumentId;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "brand_company_link", joinColumns = @JoinColumn(name = "brand_id"),
            inverseJoinColumns = @JoinColumn(name = "company_id"))
    @Builder.Default
    private Set<Company> companies = new HashSet<>();
}
