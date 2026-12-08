package com.genericsoftware.regplatform.core.domain.company;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Company site entity representing a physical location belonging to a company.
 *
 * <p>
 * Uses {@code companyId} as a raw UUID column rather than a JPA relationship.
 *
 * @since 1.0
 */
@Entity
@Table(name = "company_site")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompanySite extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "company_id", nullable = false)
    private UUID companyId;

    @Column(name = "site_name")
    private String siteName;

    @Column(name = "country_code", nullable = false, length = 100)
    private String countryCode;

    @Column(name = "city", nullable = false)
    private String city;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "zip_code", length = 20)
    private String zipCode;

    @Column(name = "state_region")
    private String stateRegion;

    @Column(name = "phone_number", length = 50)
    private String phoneNumber;

    @Column(name = "email")
    private String email;

    @Column(name = "china_manufacturer", length = 500)
    private String chinaManufacturer;
}
