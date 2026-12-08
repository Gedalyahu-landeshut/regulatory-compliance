package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsClassification;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsEuhCode;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsPCode;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsRiskCode;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsSignalWord;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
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
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "rawmaterial_ghs_risk")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialGhsRisk extends AuditableEntity {

    @Id
    @Column(name = "rawmaterial_id", nullable = false)
    private UUID rawMaterialId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "signal_word_id")
    private GhsSignalWord signalWord;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "rawmaterial_ghs_risk_classification", joinColumns = @JoinColumn(name = "rawmaterial_id"),
            inverseJoinColumns = @JoinColumn(name = "classification_id"))
    @Builder.Default
    private Set<GhsClassification> classifications = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "rawmaterial_ghs_risk_code", joinColumns = @JoinColumn(name = "rawmaterial_id"),
            inverseJoinColumns = @JoinColumn(name = "risk_code_id"))
    @Builder.Default
    private Set<GhsRiskCode> riskCodes = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "rawmaterial_ghs_risk_euh_code", joinColumns = @JoinColumn(name = "rawmaterial_id"),
            inverseJoinColumns = @JoinColumn(name = "euh_code_id"))
    @Builder.Default
    private Set<GhsEuhCode> euhCodes = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "rawmaterial_ghs_risk_p_code", joinColumns = @JoinColumn(name = "rawmaterial_id"),
            inverseJoinColumns = @JoinColumn(name = "p_code_id"))
    @Builder.Default
    private Set<GhsPCode> pCodes = new HashSet<>();
}
