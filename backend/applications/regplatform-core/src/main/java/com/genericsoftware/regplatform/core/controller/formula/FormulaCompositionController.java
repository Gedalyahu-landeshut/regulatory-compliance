package com.genericsoftware.regplatform.core.controller.formula;

import com.genericsoftware.regplatform.core.dto.formula.AddFormulaLineRequest;
import com.genericsoftware.regplatform.core.dto.formula.AddFormulaLineResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCompositionResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaProceduresResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaScreeningResponse;
import com.genericsoftware.regplatform.core.dto.formula.MoveFormulaLineRequest;
import com.genericsoftware.regplatform.core.dto.formula.PremixTreeResponse;
import com.genericsoftware.regplatform.core.dto.formula.RenameFormulaPhaseRequest;
import com.genericsoftware.regplatform.core.dto.formula.ReorderFormulaLinesRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateFormulaLineRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateProcedureTextRequest;
import com.genericsoftware.regplatform.core.dto.formula.UpdateReferenceWeightRequest;
import com.genericsoftware.regplatform.core.service.formula.FormulaCompositionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

/**
 * REST controller for a formula's composition - its phases and lines, its reference weight (MP-690) and its operating
 * procedures (MP-723).
 *
 * <p>
 * Every write is refused with 400 while the formula's status locks the composition (§4.4), and every write except
 * {@code DELETE} answers with the whole {@link FormulaCompositionResponse} or, for the procedure writes, the whole
 * {@link FormulaProceduresResponse}, so that no write needs a second read after it: one write can renumber other lines,
 * and a rename changes the label every line of the phase carries. What a client DOES with that answer is the client's
 * business and is not asserted here - today's web client adopts the composition a rename answers with, because the
 * label it holds is what the next line write sends back, and applies the text it just sent for the three procedure
 * writes. Every endpoint here is open to any authenticated user. Reopening a locked composition is not done here: it
 * goes through {@code POST /v1/formulas/{id}/unlock} on {@link FormulaController}, which is restricted to
 * {@code SYSTEM_ADMINISTRATOR}.
 *
 * <p>
 * The procedure reads and writes live here rather than in a controller of their own because the three texts hang off
 * the composition's own rows and share this controller's path mapping, authorization and lock refusal.
 *
 * @see FormulaCompositionService
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/formulas/{formulaId}")
@RequiredArgsConstructor
public class FormulaCompositionController {

    private final FormulaCompositionService compositionService;

    /**
     * Reads the composition.
     *
     * @param formulaId the formula id
     * @return 200 OK with the composition, lines ordered by phase then position
     */
    @GetMapping("/composition")
    public ResponseEntity<FormulaCompositionResponse> getComposition(@PathVariable UUID formulaId) {
        return ResponseEntity.ok(compositionService.getComposition(formulaId));
    }

    /**
     * Reads a pre-mix's ingredient tree, priced for one industrial site (MP-691 AC2, AC3, AC8).
     *
     * <pre>
     * GET /v1/formulas/{premixFormulaId}/premix-tree?siteId=...
     * </pre>
     *
     * <p>
     * <strong>{@code formulaId} is the PRE-MIX whose ingredients are read</strong> - the formula a composition line
     * references - while {@code siteId} is the industrial site of the formula being EDITED, because that is where the
     * product is made. The editing formula's own id is not needed: only the site drives the prices, which is why the
     * same pre-mix read for two sites answers with two differently priced trees.
     *
     * <p>
     * It serves figures, not verdicts: the em dash with its reason, the cost footer's excluded count and the "total is
     * not 100 %" warning are the client's one cost calculation. Nothing is refused here either - the walk is capped at
     * five levels and the depth rule is a WRITE rule.
     *
     * @param formulaId the pre-mix formula whose ingredients are read
     * @param siteId the editing formula's industrial site, which the leaf prices are resolved for
     * @return 200 OK with the priced tree
     */
    @GetMapping("/premix-tree")
    public ResponseEntity<PremixTreeResponse> getPremixTree(@PathVariable UUID formulaId, @RequestParam UUID siteId) {
        return ResponseEntity.ok(compositionService.getPremixTree(formulaId, siteId));
    }

    /**
     * Reads the formula's Screening tab in one answer (MP-727): its aggregated raw materials, the active alert labels
     * and each row's warnings.
     *
     * <pre>
     * GET /v1/formulas/{formulaId}/screening/raw-materials
     * </pre>
     *
     * <p>
     * <strong>Deliberately not paginated</strong>: the client computes each alert's verdict and the single-alert
     * summary over every row. Read-only, so it answers whatever the composition lock says.
     *
     * @param formulaId the formula to screen
     * @return 200 OK with the screening, rows sorted by total percentage descending then by commercial name
     */
    @GetMapping("/screening/raw-materials")
    public ResponseEntity<FormulaScreeningResponse> getScreeningRawMaterials(@PathVariable UUID formulaId) {
        return ResponseEntity.ok(compositionService.getScreeningRawMaterials(formulaId));
    }

    /**
     * Adds an EMPTY line after {@code afterLineId}, or at the end of the named phase (AC3).
     *
     * <p>
     * The new line names no ingredient; it is filled by {@code PUT /lines/&#123;lineId&#125;}, which owns every
     * eligibility, lot, pre-mix and exclusion rule. That is the whole product flow - there is no second way to create a
     * line already holding something.
     *
     * @param formulaId the formula id
     * @param request the anchor line and the phase label
     * @return 201 Created with the new line's id and the composition, and a Location header naming the line
     */
    @PostMapping("/lines")
    public ResponseEntity<AddFormulaLineResponse> addLine(@PathVariable UUID formulaId,
            @Valid @RequestBody AddFormulaLineRequest request) {
        AddFormulaLineResponse response = compositionService.addLine(formulaId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{lineId}")
                .buildAndExpand(response.createdLineId()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Replaces one line - full replacement, every field as sent (see {@link UpdateFormulaLineRequest}).
     *
     * @param formulaId the formula id
     * @param lineId the line id
     * @param request the line's new values
     * @return 200 OK with the composition
     */
    @PutMapping("/lines/{lineId}")
    public ResponseEntity<FormulaCompositionResponse> updateLine(@PathVariable UUID formulaId,
            @PathVariable UUID lineId, @Valid @RequestBody UpdateFormulaLineRequest request) {
        return ResponseEntity.ok(compositionService.updateLine(formulaId, lineId, request));
    }

    /**
     * Moves one line into a phase after an anchor line - the drag gesture, as one operation (AC11).
     *
     * @param formulaId the formula id
     * @param lineId the line id
     * @param request the target phase and anchor line
     * @return 200 OK with the composition
     */
    @PatchMapping("/lines/{lineId}/position")
    public ResponseEntity<FormulaCompositionResponse> moveLine(@PathVariable UUID formulaId, @PathVariable UUID lineId,
            @Valid @RequestBody MoveFormulaLineRequest request) {
        return ResponseEntity.ok(compositionService.moveLine(formulaId, lineId, request));
    }

    /**
     * Rewrites the order of the lines (AC11).
     *
     * @param formulaId the formula id
     * @param request the line ids in the wanted order
     * @return 200 OK with the composition
     */
    @PutMapping("/lines/order")
    public ResponseEntity<FormulaCompositionResponse> reorderLines(@PathVariable UUID formulaId,
            @Valid @RequestBody ReorderFormulaLinesRequest request) {
        return ResponseEntity.ok(compositionService.reorderLines(formulaId, request));
    }

    /**
     * Deletes one line (AC14).
     *
     * @param formulaId the formula id
     * @param lineId the line id
     * @return 204 No Content
     */
    @DeleteMapping("/lines/{lineId}")
    public ResponseEntity<Void> deleteLine(@PathVariable UUID formulaId, @PathVariable UUID lineId) {
        compositionService.deleteLine(formulaId, lineId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Sets the reference weight in grams (AC4), bounded to above 0 and at most 1 000 000 g.
     *
     * @param formulaId the formula id
     * @param request the new weight
     * @return 200 OK with the composition
     */
    @PatchMapping("/reference-weight")
    public ResponseEntity<FormulaCompositionResponse> updateReferenceWeight(@PathVariable UUID formulaId,
            @Valid @RequestBody UpdateReferenceWeightRequest request) {
        return ResponseEntity.ok(compositionService.updateReferenceWeight(formulaId, request));
    }

    /**
     * Reads every operating procedure of the formula in one call (MP-723 AC1-AC3). Answers while the composition is
     * locked: the procedures are shown when locked, they just cannot be edited (AC9).
     *
     * @param formulaId the formula id
     * @return 200 OK with the general procedure and the per-phase and per-line texts, keyed by id
     */
    @GetMapping("/procedures")
    public ResponseEntity<FormulaProceduresResponse> getProcedures(@PathVariable UUID formulaId) {
        return ResponseEntity.ok(compositionService.getProcedures(formulaId));
    }

    /**
     * Writes the formula's general operating procedure (AC1).
     *
     * @param formulaId the formula id
     * @param request the new text; blank or {@code null} clears it, and there is no length limit (AC13)
     * @return 200 OK with every procedure of the formula, so no second read is needed
     */
    @PutMapping("/procedures/general")
    public ResponseEntity<FormulaProceduresResponse> updateGeneralProcedure(@PathVariable UUID formulaId,
            @Valid @RequestBody UpdateProcedureTextRequest request) {
        return ResponseEntity.ok(compositionService.updateGeneralProcedure(formulaId, request));
    }

    /**
     * Writes one phase's operating procedure (AC2).
     *
     * @param formulaId the formula id
     * @param phaseId the phase id
     * @param request the new text; blank or {@code null} clears it
     * @return 200 OK with every procedure of the formula
     */
    @PutMapping("/phases/{phaseId}/procedure")
    public ResponseEntity<FormulaProceduresResponse> updatePhaseProcedure(@PathVariable UUID formulaId,
            @PathVariable UUID phaseId, @Valid @RequestBody UpdateProcedureTextRequest request) {
        return ResponseEntity.ok(compositionService.updatePhaseProcedure(formulaId, phaseId, request));
    }

    /**
     * Writes one line's short instruction (AC3). Succeeds on a line that holds no raw material.
     *
     * @param formulaId the formula id
     * @param lineId the line id
     * @param request the new text; blank or {@code null} clears it
     * @return 200 OK with every procedure of the formula
     */
    @PutMapping("/lines/{lineId}/instruction")
    public ResponseEntity<FormulaProceduresResponse> updateLineInstruction(@PathVariable UUID formulaId,
            @PathVariable UUID lineId, @Valid @RequestBody UpdateProcedureTextRequest request) {
        return ResponseEntity.ok(compositionService.updateLineInstruction(formulaId, lineId, request));
    }

    /**
     * Renames one phase in place (AC6), keeping its id, its position, its lines and its procedure. Refused with 400 for
     * a blank name and 409 for a name another phase of the same formula already carries (AC7).
     *
     * @param formulaId the formula id
     * @param phaseId the phase id
     * @param request the phase's new name
     * @return 200 OK with the whole composition, because the rename changes what every line of the phase displays
     */
    @PatchMapping("/phases/{phaseId}")
    public ResponseEntity<FormulaCompositionResponse> renamePhase(@PathVariable UUID formulaId,
            @PathVariable UUID phaseId, @Valid @RequestBody RenameFormulaPhaseRequest request) {
        return ResponseEntity.ok(compositionService.renamePhase(formulaId, phaseId, request));
    }
}
