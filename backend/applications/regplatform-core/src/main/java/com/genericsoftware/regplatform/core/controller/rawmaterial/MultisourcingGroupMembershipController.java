package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.JoinMultisourcingGroupRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.MultisourcingGroupResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.MultisourcingGroupSummaryResponse;
import com.genericsoftware.regplatform.core.service.rawmaterial.MultisourcingGroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for one raw material's Multisourcing-group <strong>membership</strong> (MP-701).
 *
 * <p>
 * A nested single-resource junction, in the shape {@code RawmaterialManufacturerController} already serves: one base
 * path, a GET, a PUT and a DELETE for the at-most-one relationship, plus the candidate list that feeds the assign
 * dialog. Creating a group is a write to the group resource and lives on {@link MultisourcingGroupController}.
 *
 * <p>
 * No method-level authorization annotation: the security chain authenticates every non-actuator, non-swagger request
 * already, and this feature introduces no role.
 *
 * @see MultisourcingGroupController
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/raw-materials/{rawMaterialId}/multisourcing-group")
@RequiredArgsConstructor
@Slf4j
public class MultisourcingGroupMembershipController {

    private final MultisourcingGroupService service;

    /**
     * The group this raw material belongs to.
     *
     * <p>
     * A material in no group is a <strong>404</strong>, which the client reads as "not in a group yet" rather than as
     * an error.
     *
     * @param rawMaterialId the raw material ID
     * @return 200 OK with the group, or 404 when the material belongs to none
     */
    @GetMapping
    public ResponseEntity<MultisourcingGroupResponse> getGroup(@PathVariable UUID rawMaterialId) {
        log.debug("GET /v1/raw-materials/{}/multisourcing-group", rawMaterialId);
        return ResponseEntity.ok(service.getGroupForRawMaterial(rawMaterialId));
    }

    /**
     * The groups this raw material may join: identical composition, active, and not already holding it.
     *
     * <p>
     * A plain array, bounded server-side at <strong>50</strong> rows — the assign dialog has no page controls by
     * design, so the contract is a stated cap rather than a page. An incompatible group is absent from the result,
     * never flagged. A composition the server does not consider groupable yields an empty array, not an error.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/raw-materials/6b1f.../multisourcing-group/candidates?search=MSG-20
     * </pre>
     *
     * @param rawMaterialId the raw material ID
     * @param search optional case-insensitive substring matched against group code and name — not the comment, which is
     * the catalog's wider match — applied over the whole candidate set before the cap
     * @return 200 OK with at most 50 candidate groups
     */
    @GetMapping("/candidates")
    public ResponseEntity<List<MultisourcingGroupSummaryResponse>> findCandidates(@PathVariable UUID rawMaterialId,
            @RequestParam(required = false) String search) {
        log.debug("GET /v1/raw-materials/{}/multisourcing-group/candidates - search: {}", rawMaterialId, search);
        return ResponseEntity.ok(service.listCompatibleGroups(rawMaterialId, search));
    }

    /**
     * Adds this raw material to an existing group.
     *
     * <p>
     * The identity rule is re-checked server-side for the target, because the candidate list is a read and can go
     * stale, and an inactive target is refused — a retired group is never resurrected under its historical code.
     *
     * <p>
     * Example:
     *
     * <pre>
     * PUT /v1/raw-materials/6b1f.../multisourcing-group
     * Content-Type: application/json
     *
     * {
     *   "groupId": "d4c2..."
     * }
     * </pre>
     *
     * @param rawMaterialId the raw material ID
     * @param request the target group
     * @return 200 OK with the joined group
     */
    @PutMapping
    public ResponseEntity<MultisourcingGroupResponse> joinGroup(@PathVariable UUID rawMaterialId,
            @Valid @RequestBody JoinMultisourcingGroupRequest request) {
        log.debug("PUT /v1/raw-materials/{}/multisourcing-group - group: {}", rawMaterialId, request.groupId());
        return ResponseEntity.ok(service.joinGroup(rawMaterialId, request));
    }

    /**
     * Removes this raw material from its group. Touches no pricing data, and a group that loses its last member becomes
     * inactive rather than being deleted.
     *
     * <p>
     * <strong>Idempotent:</strong> a material that belongs to no group answers the same 204 a real leave does — the
     * caller asked for a state that already holds. 404 is reserved for a {@code rawMaterialId} naming no raw material
     * at all.
     *
     * @param rawMaterialId the raw material ID
     * @return 204 No Content
     */
    @DeleteMapping
    public ResponseEntity<Void> leaveGroup(@PathVariable UUID rawMaterialId) {
        log.debug("DELETE /v1/raw-materials/{}/multisourcing-group", rawMaterialId);
        service.leaveGroup(rawMaterialId);
        return ResponseEntity.noContent().build();
    }
}
