package com.genericsoftware.regplatform.core.domain.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsHCode;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.GhsPpe;
import com.genericsoftware.regplatform.core.config.SystemAwareAuditingEntityListener;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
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
import com.genericsoftware.regplatform.core.domain.base.AuditableEntity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "rawmaterial_ghs_labeling")
@EntityListeners(SystemAwareAuditingEntityListener.class)
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialGhsLabeling extends AuditableEntity {

    @Id
    @Column(name = "rawmaterial_id", nullable = false)
    private UUID rawMaterialId;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "rawmaterial_ghs_labeling_h_code", joinColumns = @JoinColumn(name = "rawmaterial_id"),
            inverseJoinColumns = @JoinColumn(name = "h_code_id"))
    @Builder.Default
    private Set<GhsHCode> hCodes = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "rawmaterial_ghs_labeling_ppe", joinColumns = @JoinColumn(name = "rawmaterial_id"),
            inverseJoinColumns = @JoinColumn(name = "ppe_id"))
    @Builder.Default
    private Set<GhsPpe> ppe = new HashSet<>();
}
