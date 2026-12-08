package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Currency reference data entity with ISO 4217 code as the primary key.
 *
 * <p>
 * Unlike most entities in this application, Currency uses a text primary key (the ISO 4217 currency code) instead of a
 * UUID. This allows natural identification and simpler foreign key references from other tables.
 *
 * <pre>
 * Currency eur = Currency.builder().code("EUR").name("Euro").active(true).build();
 * </pre>
 *
 * @since 1.0
 */
@Entity
@Table(name = "currency")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Currency extends AuditableEntity {

    @Id
    @Column(name = "code", length = 3)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
