package com.genericsoftware.regplatform.core.controller.milestonelabel;

import com.genericsoftware.regplatform.core.dto.milestonelabel.CreateMilestoneLabelRequest;
import com.genericsoftware.regplatform.core.dto.milestonelabel.MilestoneLabelResponse;
import com.genericsoftware.regplatform.core.dto.milestonelabel.UpdateMilestoneLabelRequest;
import com.genericsoftware.regplatform.core.service.milestonelabel.MilestoneLabelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for MilestoneLabel management (MP-642).
 *
 * <p>
 * There is no permission split enforced server-side between the Admin milestone-labels page and the standard-user
 * autocomplete pickers - both call the same endpoints, matching the frontend mock's structural (not runtime) access
 * distinction.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/milestone-labels")
@RequiredArgsConstructor
public class MilestoneLabelController {

    private final MilestoneLabelService service;

    /**
     * Finds an existing label by case-insensitive name, or creates one.
     *
     * @param request the create request
     * @return 201 Created with the resolved label
     */
    @PostMapping
    public ResponseEntity<MilestoneLabelResponse> findOrCreate(
            @Valid @RequestBody CreateMilestoneLabelRequest request) {
        MilestoneLabelResponse response = service.findOrCreate(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a label by ID.
     *
     * @param id the label ID
     * @return 200 OK with the label response
     */
    @GetMapping("/{id}")
    public ResponseEntity<MilestoneLabelResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    /**
     * Searches labels by name, case-insensitive contains match. Backs both the admin table (all labels) and the
     * autocomplete pickers (active only, via {@code activeOnly=true}).
     *
     * @param search the search text, nullable
     * @param activeOnly if true, only active labels are returned; defaults to false
     * @return 200 OK with the matching labels, ordered by name
     */
    @GetMapping
    public ResponseEntity<List<MilestoneLabelResponse>> search(@RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        return ResponseEntity.ok(service.search(search, activeOnly));
    }

    /**
     * Returns the active-template usage count for every label, keyed by label ID.
     *
     * @return 200 OK with the usage counts
     */
    @GetMapping("/usage")
    public ResponseEntity<Map<UUID, Long>> usage() {
        return ResponseEntity.ok(service.findUsageCounts());
    }

    /**
     * Renames a label, propagating to milestone templates only.
     *
     * @param id the label ID
     * @param request the rename request
     * @return 200 OK with the updated label
     */
    @PatchMapping("/{id}")
    public ResponseEntity<MilestoneLabelResponse> rename(@PathVariable UUID id,
            @Valid @RequestBody UpdateMilestoneLabelRequest request) {
        return ResponseEntity.ok(service.rename(id, request));
    }

    /**
     * Deletes a label, if it is not used by any active milestone template.
     *
     * @param id the label ID
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
