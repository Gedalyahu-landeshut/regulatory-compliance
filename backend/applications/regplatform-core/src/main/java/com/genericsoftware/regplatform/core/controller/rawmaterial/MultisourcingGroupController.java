package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateMultisourcingGroupRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.MultisourcingGroupResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateMultisourcingGroupIdentityRequest;
import com.genericsoftware.regplatform.core.service.rawmaterial.MultisourcingGroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.UUID;

/**
 * REST controller for the Multisourcing group resource (MP-701).
 *
 * <p>
 * Carries the routes that are about a group rather than about one raw material's membership: creating a group, the All
 * groups catalog, and the identity edit. The membership routes live on {@link MultisourcingGroupMembershipController}.
 *
 * <p>
 * No method-level authorization annotation: the security chain authenticates every non-actuator, non-swagger request
 * already, and this feature introduces no role.
 *
 * @see MultisourcingGroupMembershipController
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/multisourcing-groups")
@RequiredArgsConstructor
@Slf4j
public class MultisourcingGroupController {

    private final MultisourcingGroupService service;

    /**
     * Creates a Multisourcing group with the request's raw material as its first member.
     *
     * <p>
     * Example:
     *
     * <pre>
     * POST /v1/multisourcing-groups
     * Content-Type: application/json
     *
     * {
     *   "rawMaterialId": "6b1f...",
     *   "code": "MSG-1001",
     *   "name": "Glycerin 99.5%",
     *   "comment": null
     * }
     * </pre>
     *
     * @param request the create request
     * @return 201 Created with a Location header naming the new group, and the group in the body
     */
    @PostMapping
    public ResponseEntity<MultisourcingGroupResponse> create(
            @Valid @RequestBody CreateMultisourcingGroupRequest request) {
        log.debug("POST /v1/multisourcing-groups - raw material: {}", request.rawMaterialId());

        MultisourcingGroupResponse response = service.createGroup(request);
        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri())
                .body(response);
    }

    /**
     * One page of the All groups catalog: <strong>every</strong> group, active and inactive, with members or none.
     *
     * <p>
     * No compatibility, activity or membership filter is applied — this answers "which groups exist", not "which groups
     * may this material join".
     *
     * <p>
     * <strong>The order is fixed at Group Code ascending, case-insensitively, and is not negotiable:</strong> it is
     * spelled {@code ORDER BY LOWER(code)} in the catalog query and the service discards the request's {@code Sort}
     * entirely. The code is unique under that same expression, so the order is total and no row can appear on two pages
     * while another appears on none. A {@code sort} parameter is therefore <strong>ignored</strong> — which is also why
     * {@code @PageableDefault} declares a size only: advertising a sort the endpoint silently drops would promise a
     * knob that does nothing. Only {@code page} and {@code size} are honoured.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/multisourcing-groups?search=glycerin&amp;page=0&amp;size=20
     * </pre>
     *
     * @param search optional case-insensitive substring matched against group code, name and comment, applied to the
     * whole catalog before the page is cut
     * @param pageable the page to read; only its page number and size are used
     * @return 200 OK with one page of groups ordered by {@code LOWER(code)}, each carrying its member count
     */
    @GetMapping
    public ResponseEntity<Page<MultisourcingGroupResponse>> findAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("GET /v1/multisourcing-groups - search: {} pagination: {}", search, pageable);
        return ResponseEntity.ok(service.listGroups(search, pageable));
    }

    /**
     * Edits a group's identity: Group Code, Group Name and Comment, and nothing else.
     *
     * <p>
     * {@code PATCH} rather than the house {@code PUT}, deliberately: the Group Name and the Comment must be clearable,
     * and the request record therefore uses plain nullable components with replacement semantics instead of the house
     * {@code Optional<T>} partial-update shape, which cannot express a clear.
     *
     * <p>
     * Example:
     *
     * <pre>
     * PATCH /v1/multisourcing-groups/d4c2...
     * Content-Type: application/json
     *
     * {
     *   "code": "MSG-1001",
     *   "name": null,
     *   "comment": "Reviewed 2026-10"
     * }
     * </pre>
     *
     * @param groupId the group to edit
     * @param request the new code, name and comment
     * @return 200 OK with the edited group
     */
    @PatchMapping("/{groupId}")
    public ResponseEntity<MultisourcingGroupResponse> updateIdentity(@PathVariable UUID groupId,
            @Valid @RequestBody UpdateMultisourcingGroupIdentityRequest request) {
        log.debug("PATCH /v1/multisourcing-groups/{}", groupId);
        return ResponseEntity.ok(service.updateIdentity(groupId, request));
    }
}
