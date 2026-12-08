package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceFunctionResponse;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceFunctionAssignmentService;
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
 * REST controller for managing substance function assignments (one-to-one).
 *
 * <p>
 * Provides endpoints for managing the primary function assignment of a substance. Each substance can have exactly one
 * function assigned to it from a defined list.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/substances/{substanceId}/function")
@RequiredArgsConstructor
public class SubstanceFunctionAssignmentController {

    private final SubstanceFunctionAssignmentService service;

    /**
     * Assign or update the primary function for a substance.
     *
     * @param substanceId the substance ID (path variable)
     * @param functionId the function ID to assign (path variable)
     * @return 200 OK with the function assignment response
     */
    @PutMapping("/{functionId}")
    public ResponseEntity<SubstanceFunctionResponse> assignFunction(@PathVariable UUID substanceId,
            @PathVariable UUID functionId) {
        SubstanceFunctionResponse response = service.assignFunction(substanceId, functionId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get the primary function assignment for a substance.
     *
     * @param substanceId the substance ID
     * @return 200 OK with function assignment response
     */
    @GetMapping
    public ResponseEntity<SubstanceFunctionResponse> getFunction(@PathVariable UUID substanceId) {
        return ResponseEntity.ok(service.getFunction(substanceId));
    }

    /**
     * Delete the primary function assignment from a substance.
     *
     * @param substanceId the substance ID
     * @return 204 No Content
     */
    @DeleteMapping
    public ResponseEntity<Void> deleteFunction(@PathVariable UUID substanceId) {
        service.deleteFunction(substanceId);
        return ResponseEntity.noContent().build();
    }
}
