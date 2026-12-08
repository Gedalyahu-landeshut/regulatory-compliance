package com.genericsoftware.regplatform.core.controller.formula;

import com.genericsoftware.regplatform.core.dto.formula.ChangeFormulaStatusRequest;
import com.genericsoftware.regplatform.core.dto.formula.CreateFormulaRequest;
import com.genericsoftware.regplatform.core.dto.formula.FormulaAuditEventResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCodeAvailabilityResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCodeSuggestionResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaSearchCriteria;
import com.genericsoftware.regplatform.core.dto.formula.PremixCandidateResponse;
import com.genericsoftware.regplatform.core.dto.formula.UnlockFormulaCompositionRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateFormulaRequest;
import com.genericsoftware.regplatform.core.service.formula.FormulaAuditService;
import com.genericsoftware.regplatform.core.service.formula.FormulaCodeService;
import com.genericsoftware.regplatform.core.service.formula.FormulaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for Formula management - level 3 of the Formulation hierarchy
 * ({@code Project &gt; Variant &gt; Formula &gt; Batch}) and the regulatory unit of record (MP-612).
 *
 * <p>
 * There is deliberately no {@code DELETE} endpoint. A Formula is the regulatory unit of record and MP-612 specifies no
 * deletion: a formula leaves circulation by moving to {@code ARCHIVED} (§4.2), which preserves it and its history.
 *
 * @see FormulaService
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/formulas")
@RequiredArgsConstructor
public class FormulaController {

    private final FormulaService formulaService;
    private final FormulaAuditService auditService;
    private final FormulaCodeService codeService;

    /**
     * Suggests the next unused formula code under a Variant, as <code>${variantCode}.${NN}</code> zero-padded to two
     * digits (§2.1). Pure read - does not reserve the code.
     *
     * @param variantId the parent Variant whose code prefixes the suggestion
     * @return 200 OK with the suggested code
     */
    @GetMapping("/suggest-code")
    public ResponseEntity<FormulaCodeSuggestionResponse> suggestCode(@RequestParam UUID variantId) {
        return ResponseEntity.ok(codeService.suggestCode(variantId));
    }

    /**
     * Reports whether a formula code is currently free, case-insensitively. Pure read - reserves nothing, so a code
     * reported available may still be refused by {@code POST /v1/formulas} if another request takes it first.
     *
     * @param code the candidate code
     * @return 200 OK with the availability answer
     */
    @GetMapping("/code-available")
    public ResponseEntity<FormulaCodeAvailabilityResponse> isCodeAvailable(@RequestParam String code) {
        return ResponseEntity.ok(codeService.isCodeAvailable(code));
    }

    /**
     * Creates a formula (§3.2).
     *
     * <p>
     * The status is not accepted from the client: a new formula always starts in {@code DEVELOPMENT}.
     *
     * @param request the create request
     * @return 201 Created with the created formula and a Location header
     */
    @PostMapping
    public ResponseEntity<FormulaResponse> create(@Valid @RequestBody CreateFormulaRequest request) {
        FormulaResponse response = formulaService.create(request);
        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Searches the pre-mix formulas a composition line may reference (MP-691 AC1).
     *
     * <pre>
     * GET /v1/formulas/premix-candidates?q=pmx&amp;siteId=...
     * </pre>
     *
     * <p>
     * Pre-mixes are returned WHATEVER THEIR STATUS, Development included, ranked the way
     * {@code GET /v1/raw-materials/formula-candidates} ranks raw materials so the grid's ingredient search can merge
     * the two lists into one picker. The merge, and the label that tells the two halves apart, are the client's: no
     * line-kind discriminator is served by either endpoint.
     *
     * <p>
     * Declared before {@code GET /{id}} so the literal path is the obvious one to read here, though Spring would prefer
     * it over the template whatever the order.
     *
     * @param q the search term, matched case-insensitively against the formula code and name; blank returns an empty
     * list
     * @param siteId the editing formula's industrial site - taken for symmetry with the raw-material search and to
     * reserve the site the tree is later priced at; it does not restrict the result, because a pre-mix is
     * site-independent
     * @return 200 OK with the ranked pre-mix candidates
     */
    @GetMapping("/premix-candidates")
    public ResponseEntity<List<PremixCandidateResponse>> searchPremixCandidates(
            @RequestParam(required = false) String q, @RequestParam UUID siteId) {
        return ResponseEntity.ok(formulaService.searchPremixCandidates(q, siteId));
    }

    /**
     * Retrieves a formula by id.
     *
     * @param id the formula id
     * @return 200 OK with the formula
     */
    @GetMapping("/{id}")
    public ResponseEntity<FormulaResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(formulaService.findById(id));
    }

    /**
     * Searches formulas with the §3.1 list filters, paginated.
     *
     * <p>
     * <strong>Sort contract: {@code sort} takes the CLIENT'S column id, not the entity property path.</strong> The
     * server maps it (see {@code FormulaSortKey}), which keeps the entity-shape renames out of the client. Every column
     * below sorts server-side with no row loss - joined columns included:
     *
     * <pre>
     * sort=code            sort=variant     (parent variant's code)
     * sort=externalCode    sort=project     (grandparent project's code)
     * sort=name            sort=brand       (project's brand name)
     * sort=premix          sort=site        (site name)
     * sort=updatedAt       sort=formulator  (formulator display name)
     * sort=status          (status workflow order - see below)
     * </pre>
     *
     * <p>
     * Two notes the client must know. {@code sort=status} orders by the status reference row's {@code displayOrder} - a
     * DELIBERATE visible change from the previous client-side behaviour, which sorted alphabetically by status CODE and
     * so listed {@code ARCHIVED} first and {@code VALIDATED_ACTIVE} last. Because formula statuses are admin-managed
     * reference data, an admin reordering them changes this sort. And an UNKNOWN sort key is ignored rather than
     * rejected: the request falls back to this endpoint's default ordering instead of failing or picking an arbitrary
     * column, so a stale client keeps working.
     *
     * <p>
     * The entity property path is also accepted for each column, so an older client sending {@code modifiedDate} is not
     * broken.
     *
     * @param search free-text term matched against formula code, external code, name, the parent variant code, and the
     * grandparent project's code and name
     * @param variantId restrict to a single Variant
     * @param projectId restrict to the Variants of a single Project
     * @param brandId restrict to the Projects carrying a single Brand
     * @param status restrict to a single status, named by its stable code
     * @param industrialSiteId restrict to a single manufacturing site
     * @param formulatorId restrict to a single formulator
     * @param premixOnly when true, restrict to pre-mix formulas; false imposes no restriction
     * @param pageable pagination and sort, defaulting to newest first
     * @return 200 OK with the matching formulas
     */
    @GetMapping("/search")
    public ResponseEntity<Page<FormulaResponse>> search(@RequestParam(required = false) String search,
            @RequestParam(required = false) UUID variantId, @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) UUID brandId, @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID industrialSiteId, @RequestParam(required = false) UUID formulatorId,
            @RequestParam(required = false) Boolean premixOnly,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        FormulaSearchCriteria criteria = new FormulaSearchCriteria(Optional.ofNullable(search),
                Optional.ofNullable(variantId), Optional.ofNullable(projectId), Optional.ofNullable(brandId),
                Optional.ofNullable(status), Optional.ofNullable(industrialSiteId), Optional.ofNullable(formulatorId),
                Optional.ofNullable(premixOnly));
        return ResponseEntity.ok(formulaService.search(criteria, pageable));
    }

    /**
     * Updates the eight audited attributes of a formula (§2.1, §6.2).
     *
     * @param id the formula id
     * @param request the partial update
     * @return 200 OK with the updated formula
     */
    @PutMapping("/{id}")
    public ResponseEntity<FormulaResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateFormulaRequest request) {
        return ResponseEntity.ok(formulaService.update(id, request));
    }

    /**
     * Applies a status transition (§4.2, §4.3).
     *
     * @param id the formula id
     * @param request the target status and optional reason
     * @return 200 OK with the updated formula
     */
    @PostMapping("/{id}/status")
    public ResponseEntity<FormulaResponse> changeStatus(@PathVariable UUID id,
            @Valid @RequestBody ChangeFormulaStatusRequest request) {
        return ResponseEntity.ok(formulaService.changeStatus(id, request));
    }

    /**
     * Reopens a locked composition and returns the formula to Development (§4.4). The reason is mandatory.
     *
     * <p>
     * Restricted to callers holding the {@code SYSTEM_ADMINISTRATOR} realm role. Any other authenticated caller gets
     * 403 Forbidden (RFC 7807, from {@code GlobalExceptionHandler}) and the service is not invoked, so the formula is
     * unchanged. This is a temporary rule: it is to be replaced by an app-managed "Unlock a formula" permission granted
     * from the admin console.
     *
     * @param id the formula id
     * @param request the mandatory reason
     * @return 200 OK with the updated formula
     */
    @PreAuthorize("hasRole('SYSTEM_ADMINISTRATOR')")
    @PostMapping("/{id}/unlock")
    public ResponseEntity<FormulaResponse> unlockComposition(@PathVariable UUID id,
            @Valid @RequestBody UnlockFormulaCompositionRequest request) {
        return ResponseEntity.ok(formulaService.unlockComposition(id, request));
    }

    /**
     * Reads a formula's History trail, most recent first (§6.3).
     *
     * @param id the formula id
     * @param pageable pagination and sort, defaulting to newest first
     * @return 200 OK with a page of audit entries
     */
    @GetMapping("/{id}/audit-events")
    public ResponseEntity<Page<FormulaAuditEventResponse>> findAuditEvents(@PathVariable UUID id,
            @PageableDefault(size = 20, sort = "eventDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(auditService.findByFormulaId(id, pageable));
    }

    /**
     * Lists the formulas that consume this one as a pre-mix ingredient (§4.5).
     *
     * @param id the pre-mix formula id
     * @return 200 OK with the daughter formulas
     */
    @GetMapping("/{id}/daughters")
    public ResponseEntity<List<FormulaResponse>> findDaughters(@PathVariable UUID id) {
        return ResponseEntity.ok(formulaService.findDaughters(id));
    }
}
