package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.dto.inventory.substance.CreateSubstanceFamilyAssignmentRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFamilyAssignmentResponse;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceFamilyAssignmentService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing substance family assignments.
 *
 * <p>
 * Provides endpoints for retrieving, updating, and removing family assignments. Supports many-to-many relationship:
 * each substance can have multiple family assignments.
 *
 * Endpoints: - PUT /v1/substances/{substanceId}/family - Update assignments (with diff logic) - GET
 * /v1/substances/{substanceId}/family - Get all assignments - DELETE /v1/substances/{substanceId}/family - Remove all
 * assignments
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/substances/{substanceId}/family")
@RequiredArgsConstructor
@Slf4j
public class SubstanceFamilyAssignmentController {

    private final SubstanceFamilyAssignmentService substanceFamilyAssignmentService;

    /**
     * Retrieves all family assignments for a substance.
     *
     * Request Example:
     *
     * <pre>
     * GET /v1/substances/550e8400-e29b-41d4-a716-446655440000/family
     * </pre>
     *
     * Response Example (200 OK):
     *
     * <pre>
     * [
     *   {
     *     "id": "770e8400-e29b-41d4-a716-446655440002",
     *     "substanceId": "550e8400-e29b-41d4-a716-446655440000",
     *     "familyId": "660e8400-e29b-41d4-a716-446655440001",
     *     "substanceFamily": {
     *       "id": "660e8400-e29b-41d4-a716-446655440001",
     *       "name": "Emollients"
     *     },
     *     "createdDate": "2024-11-11T10:30:00Z",
     *     "modifiedDate": "2024-11-11T10:30:00Z",
     *     "createdBy": "user123",
     *     "modifiedBy": "user123"
     *   }
     * ]
     * </pre>
     *
     * @param substanceId the substance ID
     * @return 200 OK with list of assignment responses (may be empty)
     * @throws ResourceNotFoundException if substance not found
     */
    @GetMapping
    public ResponseEntity<List<SubstanceFamilyAssignmentResponse>> getFamilyAssignments(
            @PathVariable UUID substanceId) {
        log.debug("GET /v1/substances/{}/family - Retrieving family assignments", substanceId);

        List<SubstanceFamilyAssignmentResponse> responses =
                substanceFamilyAssignmentService.getFamiliesBySubstance(substanceId);
        return ResponseEntity.ok(responses);
    }

    /**
     * Updates family assignments for a substance using diff logic.
     *
     * <p>
     * Receives the complete list of family IDs that should be assigned. The service calculates the diff to determine
     * which assignments to add and which to delete.
     *
     * Request Example:
     *
     * <pre>
     * PUT /v1/substances/550e8400-e29b-41d4-a716-446655440000/family
     * Content-Type: application/json
     * {
     *   "familyIds": [
     *     "660e8400-e29b-41d4-a716-446655440001",
     *     "660e8400-e29b-41d4-a716-446655440002"
     *   ]
     * }
     * </pre>
     *
     * @param substanceId the substance ID from path
     * @param request containing complete list of familyIds
     * @return 200 OK with list of updated assignment responses
     * @throws ResourceNotFoundException if substance or any family not found
     */
    @PutMapping
    public ResponseEntity<List<SubstanceFamilyAssignmentResponse>> updateFamilyAssignments(
            @PathVariable UUID substanceId, @Valid @RequestBody CreateSubstanceFamilyAssignmentRequest request) {
        log.info("PUT /v1/substances/{}/family - Updating family assignments with {} families", substanceId,
                request.familyIds().size());

        List<SubstanceFamilyAssignmentResponse> responses =
                substanceFamilyAssignmentService.updateFamilyAssignments(substanceId, request.familyIds());

        return ResponseEntity.ok(responses);
    }

    /**
     * Removes all family assignments from a substance.
     *
     * Request Example:
     *
     * <pre>
     * DELETE /v1/substances/550e8400-e29b-41d4-a716-446655440000/family
     * </pre>
     *
     * @param substanceId the substance ID
     * @return 204 No Content
     * @throws ResourceNotFoundException if substance not found
     */
    @DeleteMapping
    public ResponseEntity<Void> removeFamilyAssignments(@PathVariable UUID substanceId) {
        log.info("DELETE /v1/substances/{}/family - Removing all family assignments", substanceId);

        substanceFamilyAssignmentService.removeFamilies(substanceId);
        return ResponseEntity.noContent().build();
    }
}
