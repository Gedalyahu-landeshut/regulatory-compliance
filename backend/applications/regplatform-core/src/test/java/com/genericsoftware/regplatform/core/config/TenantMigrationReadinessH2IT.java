package com.genericsoftware.regplatform.core.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * The readiness probe group includes {@code tenantMigrations} (group membership is validated at startup), and the
 * policy/guard beans load in a full context. Multi-tenant mode is off here, so the indicator is NOT_APPLICABLE (UP).
 */
@H2IntegrationTest
// src/test/resources/application.yaml shadows the main one, so repeat the main management settings here.
@TestPropertySource(properties = {"management.endpoint.health.probes.enabled=true",
        "management.endpoint.health.group.readiness.include=readinessState,tenantMigrations",
        "management.endpoint.health.group.readiness.show-details=always"})
class TenantMigrationReadinessH2IT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void readinessGroupReportsTenantMigrations() throws Exception {
        mockMvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk())
                .andExpect(jsonPath("$.components.tenantMigrations.status").value("UP"))
                .andExpect(jsonPath("$.components.tenantMigrations.details.state").value("NOT_APPLICABLE"))
                .andExpect(jsonPath("$.components.readinessState.status").value("UP"))
                .andExpect(jsonPath("$.components.db").doesNotExist());
    }
}
