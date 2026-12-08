package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.config.H2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateUsageAndStorageConditionsRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UsageAndStorageConditionsResponse;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@H2IntegrationTest
@DisplayName("UsageAndStorageConditions Service Integration Tests")
@Transactional
class UsageAndStorageConditionsServiceH2IT {

    @Autowired
    private UsageAndStorageConditionsService service;

    @Autowired
    private RawMaterialRepository rawMaterialRepository;

    private RawMaterial testRawMaterial;

    @BeforeEach
    void setUp() {
        testRawMaterial = rawMaterialRepository.save(RawMaterial.builder().commercialName("Test Material").build());
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Create sets audit fields when authenticated")
    void create_setsAuditFields_when_authenticated() {
        // Given
        var request = new CreateUsageAndStorageConditionsRequest("Incompatible with oils", "Mix with water",
                "Store at room temperature", 24, new BigDecimal("1.0500"), "Soluble in water", new BigDecimal("0.5000"),
                null, new BigDecimal("0.50"), new BigDecimal("5.00"), "Dispose safely");

        // When
        UsageAndStorageConditionsResponse response = service.create(testRawMaterial.getId(), request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.rawMaterialId()).isEqualTo(testRawMaterial.getId());
        assertThat(response.incompatibility()).isEqualTo("Incompatible with oils");
        assertThat(response.density()).isEqualTo(new BigDecimal("1.0500"));
        assertThat(response.createdBy()).isEqualTo("sysadmin");
        assertThat(response.modifiedBy()).isEqualTo("sysadmin");
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("FindById returns conditions with audit fields")
    void findById_returns_conditions_with_audit_fields() {
        // Given
        var request = new CreateUsageAndStorageConditionsRequest("Incompatible", "Guidance", "Storage", 24,
                new BigDecimal("1.05"), "Soluble", new BigDecimal("0.50"), null, new BigDecimal("0.50"),
                new BigDecimal("5.00"), "Disposal");
        UsageAndStorageConditionsResponse created = service.create(testRawMaterial.getId(), request);

        // When
        UsageAndStorageConditionsResponse found = service.findByRawMaterialId(testRawMaterial.getId());

        // Then
        assertThat(found).isNotNull();
        assertThat(found.rawMaterialId()).isEqualTo(testRawMaterial.getId());
        assertThat(found.createdDate()).isNotNull();
        assertThat(found.modifiedDate()).isNotNull();
        assertThat(found.createdBy()).isEqualTo("sysadmin");
    }
}
