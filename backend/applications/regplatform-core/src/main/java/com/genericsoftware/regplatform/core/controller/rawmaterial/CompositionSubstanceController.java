package com.genericsoftware.regplatform.core.controller.rawmaterial;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AddSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AllergenCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.IngredientCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateAllergenRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateIngredientRequest;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;
import com.genericsoftware.regplatform.core.util.SecurityContextHelper;
import com.genericsoftware.regplatform.core.service.rawmaterial.AllergenCompositionService;
import com.genericsoftware.regplatform.core.service.rawmaterial.IngredientCompositionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing substance entries in compositions (ingredients and allergens).
 *
 * <p>
 * Endpoints:
 * <ul>
 * <li>POST /v1/raw-materials/{rawMaterialId}/composition/substances - Add substance (auto-routes to
 * ingredient/allergen)</li>
 * <li>GET /v1/raw-materials/{rawMaterialId}/composition/ingredients - List all ingredients</li>
 * <li>PUT /v1/raw-materials/{rawMaterialId}/composition/ingredients/{ingredientId} - Update ingredient</li>
 * <li>DELETE /v1/raw-materials/{rawMaterialId}/composition/ingredients/{ingredientId} - Delete ingredient</li>
 * <li>GET /v1/raw-materials/{rawMaterialId}/composition/allergens - List all allergens</li>
 * <li>PUT /v1/raw-materials/{rawMaterialId}/composition/allergens/{allergenId} - Update allergen (with override
 * toggle)</li>
 * <li>DELETE /v1/raw-materials/{rawMaterialId}/composition/allergens/{allergenId} - Delete allergen</li>
 * <li>GET /v1/substances/search - Search substances for autocomplete</li>
 * </ul>
 *
 * @since 1.0
 */
@RestController
@RequiredArgsConstructor
@Slf4j
public class CompositionSubstanceController {

    private final IngredientCompositionService ingredientService;
    private final AllergenCompositionService allergenService;
    private final SubstanceRepository substanceRepository;
    private final SubstanceClassAssignmentRepository classAssignmentRepository;

    /**
     * Add a substance to composition (auto-routes to ingredient or allergen table).
     *
     * <p>
     * Routes based on substance class assignment:
     * <ul>
     * <li>substance has class "ALLERGEN" = false → ingredient table</li>
     * <li>substance has class "ALLERGEN" = true AND includeInMainIngredients = true → ingredient table</li>
     * <li>substance has class "ALLERGEN" = true AND includeInMainIngredients = false/null → allergen table</li>
     * </ul>
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param compositionId the composition ID
     * @param request the add substance request
     * @return 201 Created with ingredient or allergen response
     */
    @PostMapping("/v1/raw-materials/{rawMaterialId}/composition/{compositionId}/substances")
    public ResponseEntity<?> addSubstance(@PathVariable UUID rawMaterialId, @PathVariable UUID compositionId,
            @Valid @RequestBody AddSubstanceRequest request) {
        log.info("Adding substance {} to composition {}", request.substanceId(), compositionId);

        String createdBy = SecurityContextHelper.getCurrentUsername();

        // Fetch substance to check allergen class
        Substance substance = substanceRepository.findById(request.substanceId())
                .orElseThrow(() -> new com.genericsoftware.regplatform.core.exception.ResourceNotFoundException(
                        "exception.substance.not.found.by.id", request.substanceId()));

        boolean isAllergen = isSubstanceAllergen(substance);
        boolean includeInMain = request.includeInMainIngredients() != null && request.includeInMainIngredients();

        // Route to appropriate table
        if (!isAllergen || includeInMain) {
            // Add to ingredient table
            IngredientCompositionResponse response = ingredientService.addIngredient(compositionId, request, createdBy);

            URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                    .replacePath("/v1/raw-materials/{rawMaterialId}/composition/ingredients/{ingredientId}")
                    .buildAndExpand(rawMaterialId, response.id()).toUri();

            return ResponseEntity.created(location).body(response);
        } else {
            // Add to allergen table
            AllergenCompositionResponse response = allergenService.addAllergen(compositionId, request, createdBy);

            URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                    .replacePath("/v1/raw-materials/{rawMaterialId}/composition/allergens/{allergenId}")
                    .buildAndExpand(rawMaterialId, response.id()).toUri();

            return ResponseEntity.created(location).body(response);
        }
    }

    /**
     * Get all ingredients in a composition.
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param compositionId the composition ID
     * @return 200 OK with list of ingredients
     */
    @GetMapping("/v1/raw-materials/{rawMaterialId}/composition/{compositionId}/ingredients")
    public ResponseEntity<List<IngredientCompositionResponse>> getIngredients(
            @PathVariable(value = "rawMaterialId") UUID rawMaterialId,
            @PathVariable(value = "compositionId") UUID compositionId) {
        log.info("Fetching ingredients for composition {}", compositionId);

        List<IngredientCompositionResponse> responses = ingredientService.getIngredientsByComposition(compositionId);
        return ResponseEntity.ok(responses);
    }

    /**
     * Update an ingredient entry (partial update).
     *
     * <p>
     * If the ingredient is moved to the allergen table, returns 200 OK with an empty body.
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param ingredientId the ingredient ID
     * @param request the update request
     * @return 200 OK with updated ingredient response, or empty response if moved to allergen table
     */
    @PutMapping("/v1/raw-materials/{rawMaterialId}/composition/{compositionId}/ingredients/{ingredientId}")
    public ResponseEntity<?> updateIngredient(@PathVariable UUID rawMaterialId, @PathVariable UUID compositionId,
            @PathVariable UUID ingredientId, @Valid @RequestBody UpdateIngredientRequest request) {
        log.info("Updating ingredient {}", ingredientId);

        String updatedBy = SecurityContextHelper.getCurrentUsername();
        IngredientCompositionResponse response = ingredientService.updateIngredient(ingredientId, request, updatedBy);

        // If response is null, ingredient was moved to allergen table
        if (response == null) {
            log.info("Ingredient {} was moved to allergen table", ingredientId);
            return ResponseEntity.ok().build();
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Delete an ingredient from composition.
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param ingredientId the ingredient ID
     * @return 204 No Content
     */
    @DeleteMapping("/v1/raw-materials/{rawMaterialId}/composition/{compositionId}/ingredients/{ingredientId}")
    public ResponseEntity<Void> deleteIngredient(@PathVariable UUID rawMaterialId, @PathVariable UUID compositionId,
            @PathVariable UUID ingredientId) {
        log.info("Deleting ingredient {}", ingredientId);

        ingredientService.deleteIngredient(ingredientId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get all allergens in a composition.
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param compositionId the composition ID
     * @return 200 OK with list of allergens
     */
    @GetMapping("/v1/raw-materials/{rawMaterialId}/composition/{compositionId}/allergens")
    public ResponseEntity<List<AllergenCompositionResponse>> getAllergens(@PathVariable UUID rawMaterialId,
            @PathVariable UUID compositionId) {
        log.info("Fetching allergens for composition {}", compositionId);

        List<AllergenCompositionResponse> responses = allergenService.getAllergensByComposition(compositionId);
        return ResponseEntity.ok(responses);
    }

    /**
     * Update an allergen entry (partial update with override toggle support).
     *
     * <p>
     * If includeInMainIngredients is toggled, the entry is moved between tables.
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param allergenId the allergen ID
     * @param request the update request
     * @return 200 OK with updated allergen response
     */
    @PutMapping("/v1/raw-materials/{rawMaterialId}/composition/{compositionId}/allergens/{allergenId}")
    public ResponseEntity<?> updateAllergen(@PathVariable UUID rawMaterialId, @PathVariable UUID compositionId,
            @PathVariable UUID allergenId, @Valid @RequestBody UpdateAllergenRequest request) {
        log.info("Updating allergen {}", allergenId);

        String updatedBy = SecurityContextHelper.getCurrentUsername();

        // Check if override toggle is being changed
        if (request.includeInMainIngredients().isPresent() && request.includeInMainIngredients().get()) {
            // Move to ingredient table - service returns null, need to fetch the moved ingredient
            allergenService.updateAllergen(allergenId, request, updatedBy);

            // Note: In a production system, you might want to also fetch and return the new ingredient response
            // For now, return 200 OK
            return ResponseEntity.ok().build();
        }

        AllergenCompositionResponse response = allergenService.updateAllergen(allergenId, request, updatedBy);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete an allergen from composition.
     *
     * @param rawMaterialId the raw material ID (for context)
     * @param allergenId the allergen ID
     * @return 204 No Content
     */
    @DeleteMapping("/v1/raw-materials/{rawMaterialId}/composition/{compositionId}/allergens/{allergenId}")
    public ResponseEntity<Void> deleteAllergen(@PathVariable UUID rawMaterialId, @PathVariable UUID compositionId,
            @PathVariable UUID allergenId) {
        log.info("Deleting allergen {}", allergenId);

        allergenService.deleteAllergen(allergenId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Check if a substance has the "ALLERGEN" class assignment.
     *
     * @param substance the substance to check
     * @return true if the substance has a class assignment with name "ALLERGEN", false otherwise
     */
    private boolean isSubstanceAllergen(Substance substance) {
        return classAssignmentRepository.findBySubstanceId(substance.getId())
                .map(assignment -> assignment.getSubstanceClass() != null
                        && "ALLERGEN".equals(assignment.getSubstanceClass().getName()))
                .orElse(false);
    }

}
