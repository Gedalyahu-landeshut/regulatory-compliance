package com.genericsoftware.regplatform.core.controller.inventory.substance;

import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceIdentifierRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceIdentifierResponse;
import com.genericsoftware.regplatform.core.service.inventory.substance.SubstanceIdentifierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing substance identifiers (CAS and EINECS numbers). Provides CRUD operations for substance
 * chemical identifiers.
 */
@RestController
@RequestMapping("/v1/substances/{substanceId}/identifiers")
@RequiredArgsConstructor
@Tag(name = "Substance Identifiers", description = "Manage substance chemical identifiers (CAS/EINECS)")
public class SubstanceIdentifierController {

    private final SubstanceIdentifierService identifierService;

    @PostMapping
    @Operation(summary = "Create a new identifier for a substance")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Identifier created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Substance not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate identifier")})
    public ResponseEntity<SubstanceIdentifierResponse> create(@PathVariable UUID substanceId,
            @Valid @RequestBody SubstanceIdentifierRequest request) {
        SubstanceIdentifierResponse response = identifierService.create(substanceId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Get all identifiers for a substance")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Identifiers retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Substance not found")})
    public ResponseEntity<List<SubstanceIdentifierResponse>> getAllForSubstance(@PathVariable UUID substanceId) {
        List<SubstanceIdentifierResponse> identifiers = identifierService.findAllBySubstanceId(substanceId);
        return ResponseEntity.ok(identifiers);
    }

    @GetMapping("/{identifierId}")
    @Operation(summary = "Get a specific identifier by ID")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Identifier retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Identifier not found")})
    public ResponseEntity<SubstanceIdentifierResponse> getById(@PathVariable UUID substanceId,
            @PathVariable UUID identifierId) {
        SubstanceIdentifierResponse response = identifierService.findById(substanceId, identifierId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{identifierId}")
    @Operation(summary = "Update an existing identifier")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Identifier updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Identifier not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate identifier")})
    public ResponseEntity<SubstanceIdentifierResponse> update(@PathVariable UUID substanceId,
            @PathVariable UUID identifierId, @Valid @RequestBody SubstanceIdentifierRequest request) {
        SubstanceIdentifierResponse response = identifierService.update(substanceId, identifierId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{identifierId}")
    @Operation(summary = "Delete an identifier")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Identifier deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Identifier not found")})
    public ResponseEntity<Void> delete(@PathVariable UUID substanceId, @PathVariable UUID identifierId) {
        identifierService.delete(substanceId, identifierId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(summary = "Delete all identifiers for a substance")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "All identifiers deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Substance not found")})
    public ResponseEntity<Void> deleteAll(@PathVariable UUID substanceId) {
        identifierService.deleteAllForSubstance(substanceId);
        return ResponseEntity.noContent().build();
    }
}
