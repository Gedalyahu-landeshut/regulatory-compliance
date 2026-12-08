package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAllergenGroupAssignmentResponse;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceAllergenGroupAssignmentService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing substance allergen group assignments with one-to-one relationship.
 *
 * <p>
 * Provides endpoints for assigning, retrieving, and removing the allergen group assignment for a substance. Each
 * substance can have at most one allergen group assignment. Assigning a new allergen group replaces any existing one.
 *
 * Endpoints: - PUT /v1/substances/{substanceId}/allergen-group/{groupId} - Assign/update allergen group - GET
 * /v1/substances/{substanceId}/allergen-group - Get current allergen group - DELETE
 * /v1/substances/{substanceId}/allergen-group - Remove allergen group assignment
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/substances/{substanceId}/allergen-group")
@RequiredArgsConstructor
@Slf4j
public class SubstanceAllergenGroupAssignmentController {

    private final SubstanceAllergenGroupAssignmentService substanceAllergenGroupAssignmentService;

    /**
     * Assigns or updates an allergen group assignment for a substance (one-to-one relationship). If an assignment
     * already exists, it will be replaced.
     *
     * Request Example:
     *
     * <pre>
     * PUT /v1/substances/550e8400-e29b-41d4-a716-446655440000/allergen-group/660e8400-e29b-41d4-a716-446655440001
     * </pre>
     *
     * @param substanceId the substance ID from path
     * @param groupId the allergen group ID from path
     * @return 200 OK with assignment response
     * @throws ResourceNotFoundException if substance or allergen group not found
     */
    @PutMapping("/{groupId}")
    public ResponseEntity<SubstanceAllergenGroupAssignmentResponse> assignAllergenGroup(@PathVariable UUID substanceId,
            @PathVariable UUID groupId) {
        log.info("PUT /v1/substances/{}/allergen-group/{} - Assigning allergen group", substanceId, groupId);

        SubstanceAllergenGroupAssignmentResponse response =
                substanceAllergenGroupAssignmentService.assignAllergenGroup(substanceId, groupId);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves the allergen group assignment for a substance.
     *
     * Request Example:
     *
     * <pre>
     * GET /v1/substances/550e8400-e29b-41d4-a716-446655440000/allergen-group
     * </pre>
     *
     * Response Example (200 OK):
     *
     * <pre>
     * {
     *   "substanceId": "550e8400-e29b-41d4-a716-446655440000",
     *   "groupId": "660e8400-e29b-41d4-a716-446655440001",
     *   "allergenGroup": {
     *     "id": "660e8400-e29b-41d4-a716-446655440001",
     *     "name": "Citral"
     *   },
     *   "createdDate": "2024-11-11T10:30:00Z",
     *   "modifiedDate": "2024-11-11T10:30:00Z",
     *   "createdBy": "user123",
     *   "modifiedBy": "user123"
     * }
     * </pre>
     *
     * @param substanceId the substance ID
     * @return 200 OK with allergen group assignment
     * @throws ResourceNotFoundException if substance not found or has no allergen group assignment
     */
    @GetMapping
    public ResponseEntity<SubstanceAllergenGroupAssignmentResponse> getAllergenGroup(@PathVariable UUID substanceId) {
        log.debug("GET /v1/substances/{}/allergen-group - Retrieving allergen group assignment", substanceId);

        SubstanceAllergenGroupAssignmentResponse response =
                substanceAllergenGroupAssignmentService.getAllergenGroupBySubstance(substanceId);
        return ResponseEntity.ok(response);
    }

    /**
     * Removes the allergen group assignment from a substance.
     *
     * Request Example:
     *
     * <pre>
     * DELETE /v1/substances/550e8400-e29b-41d4-a716-446655440000/allergen-group
     * </pre>
     *
     * @param substanceId the substance ID
     * @return 204 No Content
     * @throws ResourceNotFoundException if substance not found or has no assignment
     */
    @DeleteMapping
    public ResponseEntity<Void> removeAllergenGroup(@PathVariable UUID substanceId) {
        log.info("DELETE /v1/substances/{}/allergen-group - Removing allergen group assignment", substanceId);

        substanceAllergenGroupAssignmentService.removeAllergenGroup(substanceId);
        return ResponseEntity.noContent().build();
    }
}
