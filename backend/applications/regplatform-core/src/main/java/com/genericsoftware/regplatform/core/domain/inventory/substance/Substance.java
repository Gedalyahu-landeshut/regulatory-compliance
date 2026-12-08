package com.genericsoftware.regplatform.core.domain.inventory.substance;

import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import com.genericsoftware.regplatform.core.domain.inventory.Inci;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "substance",
        uniqueConstraints = {
                @UniqueConstraint(name = "unique_eu_us_inci_id", columnNames = {"eu_inci_id", "us_inci_id"})})
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Substance extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "eu_inci_id", nullable = false)
    private Inci euName;

    @ManyToOne
    @JoinColumn(name = "us_inci_id", nullable = false)
    private Inci usName;

    @Column(name = "allergens_26")
    private Boolean allergens26;

    @Column(name = "regulatory_notes", columnDefinition = "TEXT")
    private String regulatoryNotes;

    @OneToMany(mappedBy = "substance", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SubstanceIdentifier> identifiers = new ArrayList<>();

    @OneToOne(mappedBy = "substance", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private SubstanceFunctionAssignment functionAssignment;

    @OneToMany(mappedBy = "substance", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SubstanceFunctionInventoryAssignment> functionInventoryAssignments = new ArrayList<>();
}
