package com.genericsoftware.regplatform.core.controller.referencedata;

import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialPropertyDefinitionRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialPropertyDefinitionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialPropertyDefinitionRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateProductTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.ProductTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateProductTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateDocumentTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.DocumentTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateDocumentTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateCarbonFootprintUnitRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CarbonFootprintUnitResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateCarbonFootprintUnitRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateUnitRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateUnitRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UnitResponse;
import com.genericsoftware.regplatform.core.service.referencedata.RawMaterialReferenceDataService;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CurrencyResponse;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialPropertyDefinitionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for raw material reference data endpoints.
 *
 * <p>
 * Provides endpoints for managing product types and document types with CRUD operations. All endpoints require
 * authentication via Keycloak.
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/reference-data/raw-materials")
@RequiredArgsConstructor
public class RawMaterialReferenceDataController {
    private static final Logger logger = LoggerFactory.getLogger(RawMaterialReferenceDataController.class);

    private final RawMaterialReferenceDataService rawMaterialReferenceDataService;
    private final RawMaterialPropertyDefinitionService propertyDefinitionService;

    // =====================================
    // PropertyDefinition Endpoints
    // =====================================

    /**
     * Creates a new RawMaterialPropertyDefinition.
     *
     * <p>
     * Example:
     *
     * <pre>
     * POST /v1/reference-data/raw-materials/property-definitions
     * Content-Type: application/json
     *
     * {
     *   "name": "Weight"
     * }
     * </pre>
     *
     * @param request the creation request
     * @return 201 Created with the created property definition and Location header
     */
    @PostMapping("/property-definitions")
    public ResponseEntity<RawMaterialPropertyDefinitionResponse> createPropertyDefinition(
            @Valid @RequestBody CreateRawMaterialPropertyDefinitionRequest request) {
        logger.info("POST /v1/reference-data/raw-materials/property-definitions - Creating property definition: {}",
                request.name());
        RawMaterialPropertyDefinitionResponse response = propertyDefinitionService.create(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a RawMaterialPropertyDefinition by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/raw-materials/property-definitions/{id}
     * </pre>
     *
     * @param id the property definition ID
     * @return 200 OK with the property definition details
     */
    @GetMapping("/property-definitions/{id}")
    public ResponseEntity<RawMaterialPropertyDefinitionResponse> findPropertyDefinitionById(@PathVariable UUID id) {
        logger.debug("GET /v1/reference-data/raw-materials/property-definitions/{} - Retrieving property definition",
                id);
        return ResponseEntity.ok(propertyDefinitionService.findById(id));
    }

    /**
     * Retrieves all RawMaterialPropertyDefinitions with pagination.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/raw-materials/property-definitions?page=0&size=20&sort=createdDate,desc
     * </pre>
     *
     * @param pageable the pagination parameters
     * @return 200 OK with paginated property definitions
     */
    @GetMapping("/property-definitions")
    public ResponseEntity<Page<RawMaterialPropertyDefinitionResponse>> findAllPropertyDefinitions(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        logger.debug("GET /v1/reference-data/raw-materials/property-definitions - Search: {} Pagination: {}", search,
                pageable);
        return ResponseEntity.ok(
                propertyDefinitionService.findAllPropertyDefinitionsFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates an existing RawMaterialPropertyDefinition.
     *
     * <p>
     * Example:
     *
     * <pre>
     * PUT /v1/reference-data/raw-materials/property-definitions/{id}
     * Content-Type: application/json
     *
     * {
     *   "name": "Updated Weight"
     * }
     * </pre>
     *
     * @param id the property definition ID to update
     * @param request the update request
     * @return 200 OK with the updated property definition
     */
    @PutMapping("/property-definitions/{id}")
    public ResponseEntity<RawMaterialPropertyDefinitionResponse> updatePropertyDefinition(@PathVariable UUID id,
            @Valid @RequestBody UpdateRawMaterialPropertyDefinitionRequest request) {
        logger.info("PUT /v1/reference-data/raw-materials/property-definitions/{} - Updating property definition", id);
        return ResponseEntity.ok(propertyDefinitionService.update(id, request));
    }

    /**
     * Deletes a RawMaterialPropertyDefinition by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * DELETE /v1/reference-data/raw-materials/property-definitions/{id}
     * </pre>
     *
     * @param id the property definition ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/property-definitions/{id}")
    public ResponseEntity<Void> deletePropertyDefinition(@PathVariable UUID id) {
        logger.info("DELETE /v1/reference-data/raw-materials/property-definitions/{} - Deleting property definition",
                id);
        propertyDefinitionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // =====================================
    // ProductType Endpoints
    // =====================================

    /**
     * Creates a new ProductType.
     *
     * <p>
     * Example:
     * 
     * <pre>
     * POST /v1/reference-data/raw-materials/product-types
     * Content-Type: application/json
     *
     * {
     *   "name": "Cream"
     * }
     * </pre>
     *
     * @param request the creation request
     * @return 201 Created with the created product type and Location header
     */
    @PostMapping("/product-types")
    public ResponseEntity<ProductTypeResponse> createProductType(@Valid @RequestBody CreateProductTypeRequest request) {
        logger.info("POST /v1/reference-data/raw-materials/product-types - Creating product type: {}", request.name());
        ProductTypeResponse response = rawMaterialReferenceDataService.createProductType(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a ProductType by ID.
     *
     * <p>
     * Example:
     * 
     * <pre>
     * GET /v1/reference-data/raw-materials/product-types/{id}
     * </pre>
     *
     * @param id the product type ID
     * @return 200 OK with the product type details
     */
    @GetMapping("/product-types/{id}")
    public ResponseEntity<ProductTypeResponse> findById(@PathVariable UUID id) {
        logger.debug("GET /v1/reference-data/raw-materials/product-types/{} - Retrieving product type", id);
        return ResponseEntity.ok(rawMaterialReferenceDataService.findProductTypeById(id));
    }

    /**
     * Retrieves all ProductTypes with pagination.
     *
     * <p>
     * Example:
     * 
     * <pre>
     * GET /v1/reference-data/raw-materials/product-types?page=0&size=20&sort=createdDate,desc
     * </pre>
     *
     * @param pageable the pagination parameters
     * @return 200 OK with paginated product types
     */
    @GetMapping("/product-types")
    public ResponseEntity<Page<ProductTypeResponse>> findAll(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        logger.debug("GET /v1/reference-data/raw-materials/product-types - Search: {} Pagination: {}", search,
                pageable);
        return ResponseEntity
                .ok(rawMaterialReferenceDataService.findAllProductTypeFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates an existing ProductType.
     *
     * <p>
     * Example:
     * 
     * <pre>
     * PUT /v1/reference-data/raw-materials/product-types/{id}
     * Content-Type: application/json
     *
     * {
     *   "name": "Updated Cream"
     * }
     * </pre>
     *
     * @param id the product type ID to updateProductType
     * @param request the updateProductType request
     * @return 200 OK with the updated product type
     */
    @PutMapping("/product-types/{id}")
    public ResponseEntity<ProductTypeResponse> update(@PathVariable UUID id,
            @Valid @RequestBody UpdateProductTypeRequest request) {
        logger.info("PUT /v1/reference-data/raw-materials/product-types/{} - Updating product type", id);
        return ResponseEntity.ok(rawMaterialReferenceDataService.updateProductType(id, request));
    }

    /**
     * Deletes a ProductType by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * DELETE /v1/reference-data/raw-materials/product-types/{id}
     * </pre>
     *
     * @param id the product type ID to deleteProductType
     * @return 204 No Content
     */
    @DeleteMapping("/product-types/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        logger.info("DELETE /v1/reference-data/raw-materials/product-types/{} - Deleting product type", id);
        rawMaterialReferenceDataService.deleteProductType(id);
        return ResponseEntity.noContent().build();
    }

    // =====================================
    // DocumentType Endpoints
    // =====================================

    /**
     * Creates a new DocumentType.
     *
     * <p>
     * Example:
     *
     * <pre>
     * POST /v1/reference-data/raw-materials/document-types
     * Content-Type: application/json
     *
     * {
     *   "name": "Safety Data Sheet",
     *   "code": "SDS",
     *   "description": "Safety data sheet document",
     *   "displayOrder": 1,
     *   "active": true
     * }
     * </pre>
     *
     * @param request the creation request
     * @return 201 Created with the created document type and Location header
     */
    @PostMapping("/document-types")
    public ResponseEntity<DocumentTypeResponse> createDocumentType(
            @Valid @RequestBody CreateDocumentTypeRequest request) {
        logger.info("POST /v1/reference-data/raw-materials/document-types - Creating document type: {}",
                request.name());
        DocumentTypeResponse response = rawMaterialReferenceDataService.createDocumentType(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a DocumentType by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/raw-materials/document-types/{id}
     * </pre>
     *
     * @param id the document type ID
     * @return 200 OK with the document type details
     */
    @GetMapping("/document-types/{id}")
    public ResponseEntity<DocumentTypeResponse> findDocumentTypeById(@PathVariable UUID id) {
        logger.debug("GET /v1/reference-data/raw-materials/document-types/{} - Retrieving document type", id);
        return ResponseEntity.ok(rawMaterialReferenceDataService.findDocumentTypeById(id));
    }

    /**
     * Retrieves a DocumentType by code.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/raw-materials/document-types/code/{code}
     * </pre>
     *
     * @param code the document type code
     * @return 200 OK with the document type details
     */
    @GetMapping("/document-types/code/{code}")
    public ResponseEntity<DocumentTypeResponse> findDocumentTypeByCode(@PathVariable String code) {
        logger.debug("GET /v1/reference-data/raw-materials/document-types/code/{} - Retrieving document type", code);
        return ResponseEntity.ok(rawMaterialReferenceDataService.findDocumentTypeByCode(code));
    }

    /**
     * Retrieves all DocumentTypes with pagination.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/raw-materials/document-types?page=0&size=20&sort=displayOrder,asc
     * </pre>
     *
     * @param pageable the pagination parameters
     * @return 200 OK with paginated document types
     */
    @GetMapping("/document-types")
    public ResponseEntity<Page<DocumentTypeResponse>> findAllDocumentTypes(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "displayOrder", direction = Sort.Direction.ASC) Pageable pageable) {
        logger.debug("GET /v1/reference-data/raw-materials/document-types - Search: {} Pagination: {}", search,
                pageable);
        return ResponseEntity
                .ok(rawMaterialReferenceDataService.findAllDocumentTypeFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Retrieves all active DocumentTypes ordered by display order.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET / v1 / reference - data / raw - materials / document - types / active
     * </pre>
     *
     * @return 200 OK with list of active document types
     */
    @GetMapping("/document-types/active")
    public ResponseEntity<List<DocumentTypeResponse>> findActiveDocumentTypes() {
        logger.debug("GET /v1/reference-data/raw-materials/document-types/active - Retrieving active document types");
        return ResponseEntity.ok(rawMaterialReferenceDataService.findAllActiveDocumentTypes());
    }

    /**
     * Updates an existing DocumentType.
     *
     * <p>
     * Example:
     *
     * <pre>
     * PUT /v1/reference-data/raw-materials/document-types/{id}
     * Content-Type: application/json
     *
     * {
     *   "name": "Updated Safety Data Sheet",
     *   "active": false
     * }
     * </pre>
     *
     * @param id the document type ID to update
     * @param request the update request
     * @return 200 OK with the updated document type
     */
    @PutMapping("/document-types/{id}")
    public ResponseEntity<DocumentTypeResponse> updateDocumentType(@PathVariable UUID id,
            @Valid @RequestBody UpdateDocumentTypeRequest request) {
        logger.info("PUT /v1/reference-data/raw-materials/document-types/{} - Updating document type", id);
        return ResponseEntity.ok(rawMaterialReferenceDataService.updateDocumentType(id, request));
    }

    /**
     * Deletes a DocumentType by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * DELETE /v1/reference-data/raw-materials/document-types/{id}
     * </pre>
     *
     * @param id the document type ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/document-types/{id}")
    public ResponseEntity<Void> deleteDocumentType(@PathVariable UUID id) {
        logger.info("DELETE /v1/reference-data/raw-materials/document-types/{} - Deleting document type", id);
        rawMaterialReferenceDataService.deleteDocumentType(id);
        return ResponseEntity.noContent().build();
    }

    // =====================================
    // CarbonFootprintUnit Endpoints
    // =====================================

    /**
     * Creates a new CarbonFootprintUnit.
     *
     * <p>
     * Example:
     *
     * <pre>
     * POST /v1/reference-data/raw-materials/carbon-footprint-units
     * Content-Type: application/json
     *
     * {
     *   "name": "mg CO₂ / kg"
     * }
     * </pre>
     *
     * @param request the creation request
     * @return 201 Created with the created carbon footprint unit and Location header
     */
    @PostMapping("/carbon-footprint-units")
    public ResponseEntity<CarbonFootprintUnitResponse> createCarbonFootprintUnit(
            @Valid @RequestBody CreateCarbonFootprintUnitRequest request) {
        logger.info("POST /v1/reference-data/raw-materials/carbon-footprint-units - Creating carbon footprint unit: {}",
                request.name());
        CarbonFootprintUnitResponse response = rawMaterialReferenceDataService.createCarbonFootprintUnit(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a CarbonFootprintUnit by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/raw-materials/carbon-footprint-units/{id}
     * </pre>
     *
     * @param id the carbon footprint unit ID
     * @return 200 OK with the carbon footprint unit details
     */
    @GetMapping("/carbon-footprint-units/{id}")
    public ResponseEntity<CarbonFootprintUnitResponse> findCarbonFootprintUnitById(@PathVariable UUID id) {
        logger.debug(
                "GET /v1/reference-data/raw-materials/carbon-footprint-units/{} - Retrieving carbon footprint unit",
                id);
        return ResponseEntity.ok(rawMaterialReferenceDataService.findCarbonFootprintUnitById(id));
    }

    /**
     * Retrieves all CarbonFootprintUnits with pagination.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/raw-materials/carbon-footprint-units?page=0&size=20&sort=createdDate,desc
     * </pre>
     *
     * @param pageable the pagination parameters
     * @return 200 OK with paginated carbon footprint units
     */
    @GetMapping("/carbon-footprint-units")
    public ResponseEntity<Page<CarbonFootprintUnitResponse>> findAllCarbonFootprintUnits(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        logger.debug("GET /v1/reference-data/raw-materials/carbon-footprint-units - Search: {} Pagination: {}", search,
                pageable);
        return ResponseEntity.ok(rawMaterialReferenceDataService
                .findAllCarbonFootprintUnitFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates an existing CarbonFootprintUnit.
     *
     * <p>
     * Example:
     *
     * <pre>
     * PUT /v1/reference-data/raw-materials/carbon-footprint-units/{id}
     * Content-Type: application/json
     *
     * {
     *   "name": "kg CO₂ / kg"
     * }
     * </pre>
     *
     * @param id the carbon footprint unit ID to update
     * @param request the update request
     * @return 200 OK with the updated carbon footprint unit
     */
    @PutMapping("/carbon-footprint-units/{id}")
    public ResponseEntity<CarbonFootprintUnitResponse> updateCarbonFootprintUnit(@PathVariable UUID id,
            @Valid @RequestBody UpdateCarbonFootprintUnitRequest request) {
        logger.info("PUT /v1/reference-data/raw-materials/carbon-footprint-units/{} - Updating carbon footprint unit",
                id);
        return ResponseEntity.ok(rawMaterialReferenceDataService.updateCarbonFootprintUnit(id, request));
    }

    /**
     * Deletes a CarbonFootprintUnit by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * DELETE /v1/reference-data/raw-materials/carbon-footprint-units/{id}
     * </pre>
     *
     * @param id the carbon footprint unit ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/carbon-footprint-units/{id}")
    public ResponseEntity<Void> deleteCarbonFootprintUnit(@PathVariable UUID id) {
        logger.info(
                "DELETE /v1/reference-data/raw-materials/carbon-footprint-units/{} - Deleting carbon footprint unit",
                id);
        rawMaterialReferenceDataService.deleteCarbonFootprintUnit(id);
        return ResponseEntity.noContent().build();
    }

    // =====================================
    // Unit Endpoints
    // =====================================

    /**
     * Creates a new Unit.
     *
     * <p>
     * Example:
     *
     * <pre>
     * POST /v1/reference-data/units
     * Content-Type: application/json
     *
     * {
     *   "code": "Kg",
     *   "name": "Kilogram",
     *   "type": "WEIGHT",
     *   "isDefault": true
     * }
     * </pre>
     *
     * @param request the creation request
     * @return 201 Created with the created unit and Location header
     */
    @PostMapping("/units")
    public ResponseEntity<UnitResponse> createUnit(@Valid @RequestBody CreateUnitRequest request) {
        logger.info("POST /v1/reference-data/units - Creating unit: {}", request.code());
        UnitResponse response = rawMaterialReferenceDataService.createUnit(request);

        URI location =
                ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves a Unit by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/units/{id}
     * </pre>
     *
     * @param id the unit ID
     * @return 200 OK with the unit details
     */
    @GetMapping("/units/{id}")
    public ResponseEntity<UnitResponse> findUnitById(@PathVariable UUID id) {
        logger.debug("GET /v1/reference-data/units/{} - Retrieving unit", id);
        return ResponseEntity.ok(rawMaterialReferenceDataService.findUnitById(id));
    }

    /**
     * Retrieves all Units with pagination.
     *
     * <p>
     * Example:
     *
     * <pre>
     * GET /v1/reference-data/units?page=0&size=20&sort=createdDate,desc
     * </pre>
     *
     * @param pageable the pagination parameters
     * @return 200 OK with paginated units
     */
    @GetMapping("/units")
    public ResponseEntity<Page<UnitResponse>> findAllUnits(@RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        logger.debug("GET /v1/reference-data/units - Search: {} Pagination: {}", search, pageable);
        return ResponseEntity
                .ok(rawMaterialReferenceDataService.findAllUnitsFiltered(Optional.ofNullable(search), pageable));
    }

    /**
     * Updates an existing Unit.
     *
     * <p>
     * Example:
     *
     * <pre>
     * PUT /v1/reference-data/units/{id}
     * Content-Type: application/json
     *
     * {
     *   "name": "Updated Kilogram",
     *   "isDefault": false
     * }
     * </pre>
     *
     * @param id the unit ID to update
     * @param request the update request
     * @return 200 OK with the updated unit
     */
    @PutMapping("/units/{id}")
    public ResponseEntity<UnitResponse> updateUnit(@PathVariable UUID id,
            @Valid @RequestBody UpdateUnitRequest request) {
        logger.info("PUT /v1/reference-data/units/{} - Updating unit", id);
        return ResponseEntity.ok(rawMaterialReferenceDataService.updateUnit(id, request));
    }

    /**
     * Deletes a Unit by ID.
     *
     * <p>
     * Example:
     *
     * <pre>
     * DELETE /v1/reference-data/units/{id}
     * </pre>
     *
     * @param id the unit ID to delete
     * @return 204 No Content
     */
    @DeleteMapping("/units/{id}")
    public ResponseEntity<Void> deleteUnit(@PathVariable UUID id) {
        logger.info("DELETE /v1/reference-data/units/{} - Deleting unit", id);
        rawMaterialReferenceDataService.deleteUnit(id);
        return ResponseEntity.noContent().build();
    }

    // ========================================================================
    // Currencies
    // ========================================================================

    /**
     * Retrieves all currencies for dropdown population.
     *
     * <pre>
     * GET / v1 / reference - data / raw - materials / currencies
     * </pre>
     *
     * @return 200 OK with list of currencies
     */
    @GetMapping("/currencies")
    public ResponseEntity<List<CurrencyResponse>> getAllCurrencies() {
        logger.debug("GET /v1/reference-data/raw-materials/currencies");
        return ResponseEntity.ok(rawMaterialReferenceDataService.getAllCurrencies());
    }
}
