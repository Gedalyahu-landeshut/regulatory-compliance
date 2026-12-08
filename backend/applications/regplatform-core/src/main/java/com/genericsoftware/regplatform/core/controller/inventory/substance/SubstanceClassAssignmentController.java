package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceClassAssignmentResponse;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceClassAssignmentService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing substance class assignments.
 *
 * <p>
 * Provides endpoints for CRUD operations on substance-class assignments. Each substance can have at most one class
 * assignment (one-to-one relationship). The class ID is provided as a path parameter.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/substances/{substanceId}/class")
@RequiredArgsConstructor
public class SubstanceClassAssignmentController {

    private final SubstanceClassAssignmentService service;

    /**
     * Assigns a class to a substance.
     *
     * <p>
     * If the substance already has a class assignment, it will be replaced with the new one.
     *
     * Request Example:
     *
     * <pre>
     * PUT /v1/substances/550e8400-e29b-41d4-a716-446655440000/class/660e8400-e29b-41d4-a716-446655440001
     * </pre>
     *
     * @param substanceId the substance ID
     * @param classId the class ID to assign
     * @return 200 OK with the assigned class assignment response
     */
    @PutMapping("/{classId}")
    public ResponseEntity<SubstanceClassAssignmentResponse> assignClass(@PathVariable UUID substanceId,
            @PathVariable UUID classId) {
        SubstanceClassAssignmentResponse response = service.assignClass(substanceId, classId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves the current class assignment for a substance.
     *
     * @param substanceId the substance ID
     * @return 200 OK with the class assignment response
     */
    @GetMapping
    public ResponseEntity<SubstanceClassAssignmentResponse> getClass(@PathVariable UUID substanceId) {
        return ResponseEntity.ok(service.getClassBySubstance(substanceId));
    }

    /**
     * Removes the class assignment from a substance.
     *
     * @param substanceId the substance ID
     * @return 204 No Content
     */
    @DeleteMapping
    public ResponseEntity<Void> removeClass(@PathVariable UUID substanceId) {
        service.removeClass(substanceId);
        return ResponseEntity.noContent().build();
    }
}
