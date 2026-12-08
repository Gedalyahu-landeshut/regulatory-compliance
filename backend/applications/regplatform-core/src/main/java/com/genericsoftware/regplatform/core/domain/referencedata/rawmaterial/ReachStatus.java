package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * ReachStatus reference data entity representing REACH registration statuses for chemical materials.
 *
 * <p>
 * The REACH (Registration, Evaluation, Authorisation and Restriction of Chemicals) regulation defines the registration
 * status based on material composition and tonnage thresholds. This entity allows flexible management of REACH statuses
 * without code changes.
 * </p>
 *
 * <p>
 * Examples:
 * 
 * <pre>
 * - Code: EXEMPT_POLYMER, Description: Exempt : polymer
 * - Code: EXEMPT_TONNAGE_BELOW_1T, Description: Exempt : tonnage below 1T
 * - Code: REGISTERED_1_10T, Description: Registered 1-10 T
 * </pre>
 * </p>
 *
 * @since 5.1
 */
@Entity
@Table(name = "reach_status",
        indexes = {@Index(name = "idx_reach_status_code", columnList = "code", unique = true),
                @Index(name = "idx_reach_status_display_order", columnList = "display_order")})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReachStatus extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "code", unique = true, nullable = false, length = 100)
    private String code;

    @Column(name = "description", nullable = false, columnDefinition = "text")
    private String description;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
