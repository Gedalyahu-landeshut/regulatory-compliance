package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "ghs_h_code", indexes = {@Index(name = "idx_ghs_h_code_code", columnList = "code", unique = true)})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GhsHCode extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "code", unique = true, nullable = false, length = 20)
    private String code;

    @Column(name = "hazard_statement", nullable = false, columnDefinition = "text")
    private String hazardStatement;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
