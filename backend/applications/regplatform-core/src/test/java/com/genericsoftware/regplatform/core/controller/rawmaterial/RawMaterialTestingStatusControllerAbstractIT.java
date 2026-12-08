package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialTestingStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialTestingStatusRequest;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialTestingStatusRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Transactional
@DisplayName("RawMaterialTestingStatusController Integration Tests")
abstract class RawMaterialTestingStatusControllerAbstractIT {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected RawMaterialRepository rawMaterialRepository;

    @Autowired
    protected RawMaterialTestingStatusRepository testingStatusRepository;

    @Autowired
    protected ObjectMapper objectMapper;

    protected UUID rawMaterialId;
    protected UUID testingStatusId;
    protected RawMaterial rawMaterial;

    @BeforeEach
    void setUp() {
        // Create test raw material
        rawMaterial = RawMaterial.builder().commercialName("Test Raw Material " + UUID.randomUUID()).build();
        rawMaterial = rawMaterialRepository.save(rawMaterial);
        rawMaterialId = rawMaterial.getId();
    }

    // CREATE Tests
    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("createTestingStatus_success_returns201Created")
    void createTestingStatus_success_returns201Created() throws Exception {
        String requestBody = """
                {
                    "noAnimalTestingAfterMarch2009": true,
                    "comment": "No animal testing performed"
                }
                """;

        mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/animal-testing-status", rawMaterialId)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody).with(csrf()))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.rawMaterialId", is(rawMaterialId.toString())))
                .andExpect(jsonPath("$.noAnimalTestingAfterMarch2009", is(true)))
                .andExpect(jsonPath("$.comment", is("No animal testing performed")))
                .andExpect(jsonPath("$.createdDate").exists()).andExpect(jsonPath("$.createdBy", is("testuser")));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("createTestingStatus_returnExisting_whenStatusAlreadyExists")
    void createTestingStatus_returnExisting_whenStatusAlreadyExists() throws Exception {
        // Create initial testing status
        RawMaterialTestingStatus existing = RawMaterialTestingStatus.builder().rawMaterial(rawMaterial)
                .noAnimalTestingAfterMarch2009(true).comment("Existing status").build();
        existing = testingStatusRepository.save(existing);
        testingStatusId = existing.getId();

        String requestBody = """
                {
                    "noAnimalTestingAfterMarch2009": false,
                    "comment": "Different comment"
                }
                """;

        mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/animal-testing-status", rawMaterialId)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody).with(csrf()))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id", is(testingStatusId.toString())))
                .andExpect(jsonPath("$.noAnimalTestingAfterMarch2009", is(true)))
                .andExpect(jsonPath("$.comment", is("Existing status")));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("createTestingStatus_returns404_whenRawMaterialNotFound")
    void createTestingStatus_returns404_whenRawMaterialNotFound() throws Exception {
        UUID nonExistentId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        String requestBody = """
                {
                    "noAnimalTestingAfterMarch2009": true,
                    "comment": "Test comment"
                }
                """;

        mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/animal-testing-status", nonExistentId)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody).with(csrf()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("createTestingStatus_returns400_whenValidationFails")
    void createTestingStatus_returns400_whenValidationFails() throws Exception {
        String requestBody = """
                {
                    "noAnimalTestingAfterMarch2009": null,
                    "comment": "Test comment"
                }
                """;

        mockMvc.perform(post("/v1/raw-materials/{rawMaterialId}/animal-testing-status", rawMaterialId)
                .contentType(MediaType.APPLICATION_JSON).content(requestBody).with(csrf()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status", is(400)));
    }

    // READ Tests
    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("getTestingStatus_success_returns200OK")
    void getTestingStatus_success_returns200OK() throws Exception {
        RawMaterialTestingStatus testingStatus = RawMaterialTestingStatus.builder().rawMaterial(rawMaterial)
                .noAnimalTestingAfterMarch2009(true).comment("Test comment").build();
        testingStatus = testingStatusRepository.save(testingStatus);
        testingStatusId = testingStatus.getId();

        mockMvc.perform(get("/v1/raw-materials/{rawMaterialId}/animal-testing-status", rawMaterialId)
                .header("Accept-Language", "en")).andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(testingStatusId.toString())))
                .andExpect(jsonPath("$.rawMaterialId", is(rawMaterialId.toString())))
                .andExpect(jsonPath("$.noAnimalTestingAfterMarch2009", is(true)))
                .andExpect(jsonPath("$.comment", is("Test comment")));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("getTestingStatus_returns404_whenStatusNotFound")
    void getTestingStatus_returns404_whenStatusNotFound() throws Exception {
        mockMvc.perform(get("/v1/raw-materials/{rawMaterialId}/animal-testing-status", rawMaterialId)
                .header("Accept-Language", "en")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("getTestingStatusById_success_returns200OK")
    void getTestingStatusById_success_returns200OK() throws Exception {
        RawMaterialTestingStatus testingStatus = RawMaterialTestingStatus.builder().rawMaterial(rawMaterial)
                .noAnimalTestingAfterMarch2009(false).comment("By ID test").build();
        testingStatus = testingStatusRepository.save(testingStatus);
        testingStatusId = testingStatus.getId();

        mockMvc.perform(get("/v1/animal-testing-status/{id}", testingStatusId).header("Accept-Language", "en"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id", is(testingStatusId.toString())))
                .andExpect(jsonPath("$.noAnimalTestingAfterMarch2009", is(false)));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("getTestingStatusById_returns404_whenStatusNotFound")
    void getTestingStatusById_returns404_whenStatusNotFound() throws Exception {
        UUID nonExistentId = UUID.fromString("00000000-0000-0000-0000-000000000000");

        mockMvc.perform(get("/v1/animal-testing-status/{id}", nonExistentId).header("Accept-Language", "en"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status", is(404)));
    }

    // UPDATE Tests
    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("updateTestingStatus_success_returns200OK")
    void updateTestingStatus_success_returns200OK() throws Exception {
        RawMaterialTestingStatus testingStatus = RawMaterialTestingStatus.builder().rawMaterial(rawMaterial)
                .noAnimalTestingAfterMarch2009(true).comment("Original comment").build();
        testingStatus = testingStatusRepository.save(testingStatus);
        testingStatusId = testingStatus.getId();

        var request = new UpdateRawMaterialTestingStatusRequest(false, "Updated comment");

        mockMvc.perform(put("/v1/raw-materials/{rawMaterialId}/animal-testing-status", rawMaterialId)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id", is(testingStatusId.toString())))
                .andExpect(jsonPath("$.noAnimalTestingAfterMarch2009", is(false)))
                .andExpect(jsonPath("$.comment", is("Updated comment")));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("updateTestingStatus_partialUpdate_returns200OK")
    void updateTestingStatus_partialUpdate_returns200OK() throws Exception {
        RawMaterialTestingStatus testingStatus = RawMaterialTestingStatus.builder().rawMaterial(rawMaterial)
                .noAnimalTestingAfterMarch2009(true).comment("Original comment").build();
        testingStatus = testingStatusRepository.save(testingStatus);

        var request = new UpdateRawMaterialTestingStatusRequest(null, "Only comment updated");

        mockMvc.perform(put("/v1/raw-materials/{rawMaterialId}/animal-testing-status", rawMaterialId)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.noAnimalTestingAfterMarch2009", is(true)))
                .andExpect(jsonPath("$.comment", is("Only comment updated")));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("updateTestingStatus_returns404_whenStatusNotFound")
    void updateTestingStatus_returns404_whenStatusNotFound() throws Exception {
        var request = new UpdateRawMaterialTestingStatusRequest(false, null);

        mockMvc.perform(put("/v1/raw-materials/{rawMaterialId}/animal-testing-status", rawMaterialId)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)).with(csrf()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("updateTestingStatusById_success_returns200OK")
    void updateTestingStatusById_success_returns200OK() throws Exception {
        RawMaterialTestingStatus testingStatus = RawMaterialTestingStatus.builder().rawMaterial(rawMaterial)
                .noAnimalTestingAfterMarch2009(true).comment("By ID update test").build();
        testingStatus = testingStatusRepository.save(testingStatus);
        testingStatusId = testingStatus.getId();

        var request = new UpdateRawMaterialTestingStatusRequest(false, null);

        mockMvc.perform(put("/v1/animal-testing-status/{id}", testingStatusId).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)).with(csrf())).andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(testingStatusId.toString())))
                .andExpect(jsonPath("$.noAnimalTestingAfterMarch2009", is(false)));
    }

    // DELETE Tests
    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("deleteTestingStatus_success_returns204NoContent")
    void deleteTestingStatus_success_returns204NoContent() throws Exception {
        RawMaterialTestingStatus testingStatus = RawMaterialTestingStatus.builder().rawMaterial(rawMaterial)
                .noAnimalTestingAfterMarch2009(true).comment("To delete").build();
        testingStatus = testingStatusRepository.save(testingStatus);
        testingStatusId = testingStatus.getId();

        mockMvc.perform(delete("/v1/raw-materials/{rawMaterialId}/animal-testing-status", rawMaterialId).with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("deleteTestingStatus_returns404_whenStatusNotFound")
    void deleteTestingStatus_returns404_whenStatusNotFound() throws Exception {
        mockMvc.perform(delete("/v1/raw-materials/{rawMaterialId}/animal-testing-status", rawMaterialId)
                .header("Accept-Language", "en").with(csrf())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("deleteTestingStatusById_success_returns204NoContent")
    void deleteTestingStatusById_success_returns204NoContent() throws Exception {
        RawMaterialTestingStatus testingStatus = RawMaterialTestingStatus.builder().rawMaterial(rawMaterial)
                .noAnimalTestingAfterMarch2009(true).comment("To delete by ID").build();
        testingStatus = testingStatusRepository.save(testingStatus);
        testingStatusId = testingStatus.getId();

        mockMvc.perform(delete("/v1/animal-testing-status/{id}", testingStatusId).with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("deleteTestingStatusById_returns404_whenStatusNotFound")
    void deleteTestingStatusById_returns404_whenStatusNotFound() throws Exception {
        UUID nonExistentId = UUID.fromString("00000000-0000-0000-0000-000000000000");

        mockMvc.perform(
                delete("/v1/animal-testing-status/{id}", nonExistentId).header("Accept-Language", "en").with(csrf()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status", is(404)));
    }
}
