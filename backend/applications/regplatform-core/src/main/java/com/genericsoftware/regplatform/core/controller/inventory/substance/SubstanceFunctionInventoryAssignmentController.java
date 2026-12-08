package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.dto.inventory.substance.UpdateSubstanceFunctionInventoryAssignmentRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFunctionInventoryAssignmentResponse;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceFunctionInventoryAssignmentService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing substance function inventory assignments.
 *
 * <p>
 * Provides endpoints for CRUD operations on substance-function inventory associations (many-to-many). A substance can
 * be in multiple official regulatory function inventories.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/substances/{substanceId}/function-inventory")
@RequiredArgsConstructor
public class SubstanceFunctionInventoryAssignmentController {

    private final SubstanceFunctionInventoryAssignmentService service;

    /**
     * Update function inventory assignments for a substance.
     *
     * <p>
     * Replaces the complete list of function inventories assigned to a substance. The request contains the desired
     * final state and is idempotent.
     *
     * @param substanceId the substance ID (path variable)
     * @param request the update request with complete desired list of inventory IDs
     * @return 200 OK with list of final assignment responses
     */
    @PutMapping
    public ResponseEntity<List<SubstanceFunctionInventoryAssignmentResponse>> updateAll(@PathVariable UUID substanceId,
            @Valid @RequestBody UpdateSubstanceFunctionInventoryAssignmentRequest request) {
        List<SubstanceFunctionInventoryAssignmentResponse> response = service.updateAll(substanceId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all function inventory assignments for a substance.
     *
     * @param substanceId the substance ID
     * @return 200 OK with list of function inventory assignments
     */
    @GetMapping
    public ResponseEntity<List<SubstanceFunctionInventoryAssignmentResponse>> getAll(@PathVariable UUID substanceId) {
        return ResponseEntity.ok(service.getAll(substanceId));
    }

    /**
     * Delete a function inventory assignment from a substance.
     *
     * @param substanceId the substance ID
     * @param inventoryId the function inventory ID to remove
     * @return 204 No Content
     */
    @DeleteMapping("/{inventoryId}")
    public ResponseEntity<Void> delete(@PathVariable UUID substanceId, @PathVariable UUID inventoryId) {
        service.delete(substanceId, inventoryId);
        return ResponseEntity.noContent().build();
    }
}
