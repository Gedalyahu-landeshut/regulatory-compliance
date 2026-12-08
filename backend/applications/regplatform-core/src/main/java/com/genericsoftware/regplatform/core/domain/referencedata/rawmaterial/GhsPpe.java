package com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "ghs_ppe",
        indexes = {@Index(name = "idx_ghs_ppe_description", columnList = "description", unique = true)})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GhsPpe extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "description", unique = true, nullable = false, length = 255)
    private String description;

    @Column(name = "pictogram_document_id")
    private UUID pictogramDocumentId;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
