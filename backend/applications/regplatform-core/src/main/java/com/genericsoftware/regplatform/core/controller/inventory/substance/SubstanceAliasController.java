package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.dto.inventory.substance.CreateSubstanceAliasRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAliasResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAliasTypeWithValuesResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.UpdateSubstanceAliasesRequest;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceAliasService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * REST controller for managing substance aliases.
 *
 * <p>
 * Provides endpoints for adding, retrieving, and removing substance aliases. Each alias links a substance to an INCI
 * ingredient through a specific alias type (e.g., Trade Name, ECHA Name). Multiple aliases can be assigned to the same
 * substance (many-to-many relationship).
 *
 * <p>
 * Endpoints:
 * <ul>
 * <li>POST /v1/substances/{substanceId}/aliases - Add an alias
 * <li>GET /v1/substances/{substanceId}/aliases - Get all aliases for a substance
 * <li>DELETE /v1/substances/{substanceId}/aliases/{aliasId} - Remove an alias
 * </ul>
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/substances/{substanceId}/aliases")
@RequiredArgsConstructor
@Slf4j
public class SubstanceAliasController {

    private final SubstanceAliasService substanceAliasService;

    /**
     * Adds an alias to a substance.
     *
     * <p>
     * Links a substance to an INCI ingredient through a specific alias type. Since this is a many-to-many relationship,
     * multiple aliases can be assigned to the same substance.
     *
     * <p>
     * Request Example:
     *
     * <pre>
     * POST /v1/substances/550e8400-e29b-41d4-a716-446655440000/aliases
     * Content-Type: application/json
     * {
     *   "substanceId": "550e8400-e29b-41d4-a716-446655440000",
     *   "aliasTypeId": "660e8400-e29b-41d4-a716-446655440001",
     *   "inciId": "770e8400-e29b-41d4-a716-446655440002"
     * }
     * </pre>
     *
     * @param substanceId the substance ID from path
     * @param request containing substanceId, aliasTypeId, and inciId
     * @return 201 Created with alias response and Location header
     * @throws com.genericsoftware.regplatform.core.exception.ResourceNotFoundException if substance, alias type, or INCI
     * not found
     * @throws com.genericsoftware.regplatform.core.exception.DuplicateResourceException if the alias already exists
     */
    @PostMapping
    public ResponseEntity<SubstanceAliasResponse> addAlias(@PathVariable UUID substanceId,
            @Valid @RequestBody CreateSubstanceAliasRequest request) {
        log.info("POST /v1/substances/{}/aliases - Adding alias: aliasTypeId={}, inciId={}", substanceId,
                request.aliasTypeId(), request.inciId());

        SubstanceAliasResponse response = substanceAliasService.addAlias(substanceId, request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{aliasId}").buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves all alias types with their assigned INCI values for a substance.
     *
     * <p>
     * Returns all alias types from reference data, grouped with their assigned INCI values for the specified substance.
     * Alias types without any assignments will have an empty values list. Results are always sorted by alias type name
     * in ascending order.
     *
     * <p>
     * Request Example:
     *
     * <pre>
     * GET /v1/substances/550e8400-e29b-41d4-a716-446655440000/aliases?page=0&size=20
     * </pre>
     *
     * @param substanceId the substance ID
     * @param pageable pagination parameters (default: page=0, size=20; sorting is always by name ASC)
     * @return 200 OK with paginated alias types and their values (sorted by name)
     * @throws com.genericsoftware.regplatform.core.exception.ResourceNotFoundException if substance not found
     */
    @GetMapping
    public ResponseEntity<Page<SubstanceAliasTypeWithValuesResponse>> getAliases(@PathVariable UUID substanceId,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("GET /v1/substances/{}/aliases - Retrieving alias types with values - page={}, size={}", substanceId,
                pageable.getPageNumber(), pageable.getPageSize());

        Page<SubstanceAliasTypeWithValuesResponse> aliases =
                substanceAliasService.getAllAliasTypesWithSubstanceValues(substanceId, pageable);
        return ResponseEntity.ok(aliases);
    }

    /**
     * Updates all aliases for a substance in bulk.
     *
     * <p>
     * Replaces the complete set of alias assignments for a substance. Each substance can have at most one INCI per
     * alias type. Send null inciId to remove an assignment. Returns the final state in the same format as the GET
     * endpoint.
     *
     * <p>
     * This is an idempotent operation: calling twice with the same request produces the same result.
     *
     * <p>
     * Request Example:
     *
     * <pre>
     * PUT /v1/substances/550e8400-e29b-41d4-a716-446655440000/aliases
     * Content-Type: application/json
     * {
     *   "assignments": [
     *     {"aliasTypeId": "660e8400-e29b-41d4-a716-446655440001", "inciId": "770e8400-e29b-41d4-a716-446655440002"},
     *     {"aliasTypeId": "660e8400-e29b-41d4-a716-446655440003", "inciId": null}
     *   ]
     * }
     * </pre>
     *
     * @param substanceId the substance ID
     * @param request the desired final state of alias assignments
     * @param pageable pagination parameters for the response
     * @return 200 OK with paginated alias types and their values (final state)
     * @throws com.genericsoftware.regplatform.core.exception.ResourceNotFoundException if substance, alias type, or INCI
     * not found
     */
    @PutMapping
    public ResponseEntity<Page<SubstanceAliasTypeWithValuesResponse>> updateAliases(@PathVariable UUID substanceId,
            @Valid @RequestBody UpdateSubstanceAliasesRequest request, @PageableDefault(size = 20) Pageable pageable) {
        log.info("PUT /v1/substances/{}/aliases - Updating {} alias assignments", substanceId,
                request.assignments().size());

        Page<SubstanceAliasTypeWithValuesResponse> aliases =
                substanceAliasService.updateAllAliases(substanceId, request, pageable);
        return ResponseEntity.ok(aliases);
    }

    /**
     * Removes an alias from a substance.
     *
     * <p>
     * Request Example:
     *
     * <pre>
     * DELETE /v1/substances/550e8400-e29b-41d4-a716-446655440000/aliases/660e8400-e29b-41d4-a716-446655440003
     * </pre>
     *
     * @param substanceId the substance ID
     * @param aliasId the alias ID to remove
     * @return 204 No Content
     * @throws com.genericsoftware.regplatform.core.exception.ResourceNotFoundException if substance or alias not found
     */
    @DeleteMapping("/{aliasId}")
    public ResponseEntity<Void> removeAlias(@PathVariable UUID substanceId, @PathVariable UUID aliasId) {
        log.info("DELETE /v1/substances/{}/aliases/{} - Removing alias", substanceId, aliasId);

        substanceAliasService.removeAlias(substanceId, aliasId);
        return ResponseEntity.noContent().build();
    }
}
