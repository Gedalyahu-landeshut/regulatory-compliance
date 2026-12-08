package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.CarbonFootprintUnit;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.DocumentType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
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
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateUnitTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateUnitTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UnitTypeResponse;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.CarbonFootprintUnitMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.DocumentTypeMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.ProductTypeMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.DocumentTypeMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.CarbonFootprintUnitMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.UnitMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.UnitTypeMapper;
import com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial.CurrencyMapper;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CurrencyResponse;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CurrencyRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialDocumentRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialBatchAnalysisRowRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.DocumentTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ProductTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CarbonFootprintUnitRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitTypeRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing raw material reference data entities.
 *
 * <p>
 * Provides business logic for creating, reading, updating, and deleting product types and document types. Ensures data
 * integrity through validation and handles all domain-specific exceptions.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
public class RawMaterialReferenceDataService {
    private static final Logger logger = LoggerFactory.getLogger(RawMaterialReferenceDataService.class);

    private final ProductTypeRepository repository;
    private final DocumentTypeRepository documentTypeRepository;
    private final RawMaterialDocumentRepository rawMaterialDocumentRepository;
    private final CarbonFootprintUnitRepository carbonFootprintUnitRepository;
    private final UnitRepository unitRepository;
    private final UnitTypeRepository unitTypeRepository;
    private final CurrencyRepository currencyRepository;
    private final RawmaterialBatchAnalysisRowRepository batchAnalysisRowRepository;

    /**
     * Creates a new ProductType.
     *
     * <p>
     * Validates that the name is unique before persisting.
     *
     * @param request the creation request containing the product type name
     * @return the created product type response with audit fields
     * @throws DuplicateResourceException if a product type with this name already exists
     */
    public ProductTypeResponse createProductType(CreateProductTypeRequest request) {
        logger.info("Creating product type with name: {}", request.name());

        if (repository.existsByName(request.name())) {
            logger.warn("Duplicate product type name: {}", request.name());
            throw new DuplicateResourceException("exception.duplicate.product.type.name", request.name());
        }

        ProductType entity = ProductTypeMapper.toEntity(request);
        ProductType saved = repository.save(entity);

        logger.debug("Product type created: {}", saved.getId());
        return ProductTypeMapper.toResponse(saved);
    }

    /**
     * Retrieves a ProductType by ID.
     *
     * @param id the product type ID
     * @return the product type response
     * @throws ResourceNotFoundException if the product type is not found
     */
    @Transactional(readOnly = true)
    public ProductTypeResponse findProductTypeById(UUID id) {
        logger.debug("Retrieving product type with ID: {}", id);
        return repository.findById(id).map(ProductTypeMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.product.type.not.found.by.id", id));
    }

    /**
     * Retrieves all ProductTypes with pagination.
     *
     * @param pageable the pagination parameters
     * @return a page of product type responses
     */
    @Transactional(readOnly = true)
    public Page<ProductTypeResponse> findAllProductType(Pageable pageable) {
        logger.debug("Retrieving product types with pagination: {}", pageable);
        return repository.findAll(pageable).map(ProductTypeMapper::toResponse);
    }

    /**
     * Retrieves all ProductTypes with optional search filter and pagination.
     *
     * @param search optional search term for filtering types by name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of product type responses
     */
    public Page<ProductTypeResponse> findAllProductTypeFiltered(Optional<String> search, Pageable pageable) {
        logger.debug("Retrieving product types with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return repository.findByNameIgnoreCaseContaining(search.get(), pageable).map(ProductTypeMapper::toResponse);
        }
        return repository.findAll(pageable).map(ProductTypeMapper::toResponse);
    }

    /**
     * Updates an existing ProductType.
     *
     * <p>
     * Only fields provided in the request are updated. Validates name uniqueness if a new name is provided.
     *
     * @param id the product type ID to update
     * @param request the update request
     * @return the updated product type response
     * @throws ResourceNotFoundException if the product type is not found
     * @throws DuplicateResourceException if the new name already exists for another product type
     */
    public ProductTypeResponse updateProductType(UUID id, UpdateProductTypeRequest request) {
        logger.info("Updating product type with ID: {}", id);

        ProductType entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.product.type.not.found.by.id", id));

        if (request.name().isPresent()) {
            String newName = request.name().get();
            if (repository.existsByNameAndIdNot(newName, id)) {
                logger.warn("Duplicate name for update: {}", newName);
                throw new DuplicateResourceException("exception.duplicate.product.type.name", newName);
            }
        }

        ProductType updated = ProductTypeMapper.updateEntity(entity, request);
        ProductType saved = repository.saveAndFlush(updated);

        logger.debug("Product type updated: {}", saved.getId());
        return ProductTypeMapper.toResponse(saved);
    }

    /**
     * Deletes a ProductType by ID.
     *
     * @param id the product type ID to delete
     * @throws ResourceNotFoundException if the product type is not found
     */
    public void deleteProductType(UUID id) {
        logger.info("Deleting product type with ID: {}", id);

        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("exception.product.type.not.found.by.id", id);
        }

        repository.deleteById(id);
        logger.debug("Product type deleted: {}", id);
    }

    // =====================================
    // DocumentType Methods
    // =====================================

    /**
     * Creates a new document type.
     *
     * <p>
     * Validates that both name and code are unique before persisting.
     *
     * @param request the creation request containing the document type details
     * @return the created document type response with audit fields
     * @throws DuplicateResourceException if a document type with this name or code already exists
     */
    public DocumentTypeResponse createDocumentType(CreateDocumentTypeRequest request) {
        logger.info("Creating document type with name: {}", request.name());

        if (documentTypeRepository.existsByName(request.name())) {
            logger.warn("Duplicate document type name: {}", request.name());
            throw new DuplicateResourceException("exception.duplicate.document.type.name", request.name());
        }

        if (documentTypeRepository.existsByCode(request.code())) {
            logger.warn("Duplicate document type code: {}", request.code());
            throw new DuplicateResourceException("exception.duplicate.document.type.code", request.code());
        }

        DocumentType entity = DocumentTypeMapper.toEntity(request);
        DocumentType saved = documentTypeRepository.save(entity);

        logger.debug("Document type created: {}", saved.getId());
        return DocumentTypeMapper.toResponse(saved);
    }

    /**
     * Retrieves a DocumentType by ID.
     *
     * @param id the document type ID
     * @return the document type response
     * @throws ResourceNotFoundException if the document type is not found
     */
    @Transactional(readOnly = true)
    public DocumentTypeResponse findDocumentTypeById(UUID id) {
        logger.debug("Retrieving document type with ID: {}", id);
        return documentTypeRepository.findById(id).map(DocumentTypeMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.document.type.not.found.by.id", id));
    }

    /**
     * Retrieves a DocumentType by code.
     *
     * @param code the document type code
     * @return the document type response
     * @throws ResourceNotFoundException if the document type is not found
     */
    @Transactional(readOnly = true)
    public DocumentTypeResponse findDocumentTypeByCode(String code) {
        logger.debug("Retrieving document type with code: {}", code);
        return documentTypeRepository.findByCode(code).map(DocumentTypeMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.document.type.not.found.by.code", code));
    }

    /**
     * Retrieves all DocumentTypes with pagination.
     *
     * @param pageable the pagination parameters
     * @return a page of document type responses
     */
    @Transactional(readOnly = true)
    public Page<DocumentTypeResponse> findAllDocumentType(Pageable pageable) {
        logger.debug("Retrieving document types with pagination: {}", pageable);
        return documentTypeRepository.findAll(pageable).map(DocumentTypeMapper::toResponse);
    }

    /**
     * Retrieves all DocumentTypes with optional search filter and pagination.
     *
     * @param search optional search term for filtering types by code or name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of document type responses
     */
    @Transactional(readOnly = true)
    public Page<DocumentTypeResponse> findAllDocumentTypeFiltered(Optional<String> search, Pageable pageable) {
        logger.debug("Retrieving document types with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return documentTypeRepository.searchByCodeOrName(search.get(), pageable)
                    .map(DocumentTypeMapper::toResponse);
        }
        return documentTypeRepository.findAll(pageable).map(DocumentTypeMapper::toResponse);
    }

    /**
     * Retrieves all active DocumentTypes ordered by display order.
     *
     * @return a list of active document type responses
     */
    @Transactional(readOnly = true)
    public List<DocumentTypeResponse> findAllActiveDocumentTypes() {
        logger.debug("Retrieving all active document types");
        List<DocumentType> documentTypes = documentTypeRepository.findByActiveOrderByDisplayOrderAsc(true);
        return DocumentTypeMapper.toResponseList(documentTypes);
    }

    /**
     * Updates an existing DocumentType.
     *
     * <p>
     * Only fields provided in the request are updated. Validates name and code uniqueness if new values are provided.
     *
     * @param id the document type ID to update
     * @param request the update request
     * @return the updated document type response
     * @throws ResourceNotFoundException if the document type is not found
     * @throws DuplicateResourceException if the new name or code already exists for another document type
     */
    public DocumentTypeResponse updateDocumentType(UUID id, UpdateDocumentTypeRequest request) {
        logger.info("Updating document type with ID: {}", id);

        DocumentType entity = documentTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.document.type.not.found.by.id", id));

        request.name().ifPresent(name -> {
            if (!name.equals(entity.getName()) && documentTypeRepository.existsByName(name)) {
                logger.warn("Duplicate name for update: {}", name);
                throw new DuplicateResourceException("exception.duplicate.document.type.name", name);
            }
        });

        request.code().ifPresent(code -> {
            if (!code.equals(entity.getCode()) && documentTypeRepository.existsByCode(code)) {
                logger.warn("Duplicate code for update: {}", code);
                throw new DuplicateResourceException("exception.duplicate.document.type.code", code);
            }
        });

        DocumentType updated = DocumentTypeMapper.updateEntity(entity, request);
        DocumentType saved = documentTypeRepository.saveAndFlush(updated);

        logger.debug("Document type updated: {}", saved.getId());
        return DocumentTypeMapper.toResponse(saved);
    }

    /**
     * Deletes a DocumentType by ID.
     *
     * <p>
     * Validates that the document type is not in use before deletion.
     *
     * @param id the document type ID to delete
     * @throws ResourceNotFoundException if the document type is not found
     * @throws BusinessRuleException if the document type is in use by raw material documents
     */
    public void deleteDocumentType(UUID id) {
        logger.info("Deleting document type with ID: {}", id);

        DocumentType documentType = documentTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.document.type.not.found.by.id", id));

        if (rawMaterialDocumentRepository.existsByDocumentTypeId(id)) {
            long usageCount = rawMaterialDocumentRepository.countByDocumentTypeId(id);
            logger.warn("Document type in use, cannot delete: {} (used by {} documents)", id, usageCount);
            throw new BusinessRuleException("exception.document.type.in.use.cannot.delete", documentType.getName(),
                    usageCount);
        }

        documentTypeRepository.delete(documentType);
        logger.debug("Document type deleted: {}", id);
    }

    // =====================================
    // CarbonFootprintUnit Methods
    // =====================================

    /**
     * Creates a new CarbonFootprintUnit.
     *
     * <p>
     * Validates that the name is unique before persisting.
     *
     * @param request the creation request containing the carbon footprint unit name
     * @return the created carbon footprint unit response with audit fields
     * @throws DuplicateResourceException if a carbon footprint unit with this name already exists
     */
    public CarbonFootprintUnitResponse createCarbonFootprintUnit(CreateCarbonFootprintUnitRequest request) {
        logger.info("Creating carbon footprint unit with name: {}", request.name());

        if (carbonFootprintUnitRepository.existsByName(request.name())) {
            logger.warn("Duplicate carbon footprint unit name: {}", request.name());
            throw new DuplicateResourceException("exception.duplicate.carbon.footprint.unit.name", request.name());
        }

        CarbonFootprintUnit entity = CarbonFootprintUnitMapper.toEntity(request);
        CarbonFootprintUnit saved = carbonFootprintUnitRepository.save(entity);

        logger.debug("Carbon footprint unit created: {}", saved.getId());
        return CarbonFootprintUnitMapper.toResponse(saved);
    }

    /**
     * Retrieves a CarbonFootprintUnit by ID.
     *
     * @param id the carbon footprint unit ID
     * @return the carbon footprint unit response
     * @throws ResourceNotFoundException if the carbon footprint unit is not found
     */
    @Transactional(readOnly = true)
    public CarbonFootprintUnitResponse findCarbonFootprintUnitById(UUID id) {
        logger.debug("Retrieving carbon footprint unit with ID: {}", id);
        return carbonFootprintUnitRepository.findById(id).map(CarbonFootprintUnitMapper::toResponse).orElseThrow(
                () -> new ResourceNotFoundException("exception.carbon.footprint.unit.not.found.by.id", id));
    }

    /**
     * Retrieves all CarbonFootprintUnits with pagination.
     *
     * @param pageable the pagination parameters
     * @return a page of carbon footprint unit responses
     */
    @Transactional(readOnly = true)
    public Page<CarbonFootprintUnitResponse> findAllCarbonFootprintUnit(Pageable pageable) {
        logger.debug("Retrieving carbon footprint units with pagination: {}", pageable);
        return carbonFootprintUnitRepository.findAll(pageable).map(CarbonFootprintUnitMapper::toResponse);
    }

    /**
     * Retrieves all CarbonFootprintUnits with optional search filter and pagination.
     *
     * @param search optional search term for filtering units by name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of carbon footprint unit responses
     */
    @Transactional(readOnly = true)
    public Page<CarbonFootprintUnitResponse> findAllCarbonFootprintUnitFiltered(Optional<String> search,
            Pageable pageable) {
        logger.debug("Retrieving carbon footprint units with search: {} and pagination: {}", search.orElse(null),
                pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return carbonFootprintUnitRepository.findByNameIgnoreCaseContaining(search.get(), pageable)
                    .map(CarbonFootprintUnitMapper::toResponse);
        }
        return carbonFootprintUnitRepository.findAll(pageable).map(CarbonFootprintUnitMapper::toResponse);
    }

    /**
     * Updates an existing CarbonFootprintUnit.
     *
     * <p>
     * Only fields provided in the request are updated. Validates name uniqueness if a new name is provided.
     *
     * @param id the carbon footprint unit ID to update
     * @param request the update request
     * @return the updated carbon footprint unit response
     * @throws ResourceNotFoundException if the carbon footprint unit is not found
     * @throws DuplicateResourceException if the new name already exists for another carbon footprint unit
     */
    public CarbonFootprintUnitResponse updateCarbonFootprintUnit(UUID id, UpdateCarbonFootprintUnitRequest request) {
        logger.info("Updating carbon footprint unit with ID: {}", id);

        CarbonFootprintUnit entity = carbonFootprintUnitRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("exception.carbon.footprint.unit.not.found.by.id", id));

        if (request.name().isPresent()) {
            String newName = request.name().get();
            if (carbonFootprintUnitRepository.existsByNameAndIdNot(newName, id)) {
                logger.warn("Duplicate name for update: {}", newName);
                throw new DuplicateResourceException("exception.duplicate.carbon.footprint.unit.name", newName);
            }
        }

        CarbonFootprintUnit updated = CarbonFootprintUnitMapper.updateEntity(entity, request);
        CarbonFootprintUnit saved = carbonFootprintUnitRepository.saveAndFlush(updated);

        logger.debug("Carbon footprint unit updated: {}", saved.getId());
        return CarbonFootprintUnitMapper.toResponse(saved);
    }

    /**
     * Deletes a CarbonFootprintUnit by ID.
     *
     * @param id the carbon footprint unit ID to delete
     * @throws ResourceNotFoundException if the carbon footprint unit is not found
     */
    public void deleteCarbonFootprintUnit(UUID id) {
        logger.info("Deleting carbon footprint unit with ID: {}", id);

        if (!carbonFootprintUnitRepository.existsById(id)) {
            throw new ResourceNotFoundException("exception.carbon.footprint.unit.not.found.by.id", id);
        }

        carbonFootprintUnitRepository.deleteById(id);
        logger.debug("Carbon footprint unit deleted: {}", id);
    }

    // =====================================
    // Unit Methods
    // =====================================

    /**
     * Creates a new Unit.
     *
     * <p>
     * Validates that the code is unique before persisting. If the unit is marked as default for its type, ensures only
     * one default unit exists per type.
     *
     * @param request the creation request containing the unit details
     * @return the created unit response with audit fields
     * @throws ResourceNotFoundException if the referenced unit type does not exist
     * @throws DuplicateResourceException if a unit with this code already exists or if setting isDefault=true and
     * another default already exists for that type
     */
    public UnitResponse createUnit(CreateUnitRequest request) {
        logger.info("Creating unit with code: {}", request.code());

        if (unitRepository.existsByCode(request.code())) {
            logger.warn("Duplicate unit code: {}", request.code());
            throw new DuplicateResourceException("exception.duplicate.unit.code", request.code());
        }

        UnitType unitType = findUnitTypeOrThrow(request.unitTypeId());

        // If this unit is being set as default, unset any existing default for the same type
        if (request.isDefault() != null && request.isDefault()) {
            unitRepository.findByUnitTypeIdAndIsDefaultTrue(unitType.getId()).ifPresent(existing -> {
                logger.debug("Unsetting previous default unit for type: {}", unitType.getCode());
                existing.setIsDefault(false);
                unitRepository.save(existing);
            });
        }

        Unit entity = UnitMapper.toEntity(request, unitType);
        Unit saved = unitRepository.save(entity);

        logger.debug("Unit created: {}", saved.getId());
        return UnitMapper.toResponse(saved);
    }

    /**
     * Retrieves a Unit by ID.
     *
     * @param id the unit ID
     * @return the unit response
     * @throws ResourceNotFoundException if the unit is not found
     */
    @Transactional(readOnly = true)
    public UnitResponse findUnitById(UUID id) {
        logger.debug("Retrieving unit with ID: {}", id);
        return unitRepository.findById(id).map(UnitMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.unit.not.found.by.id", id));
    }

    /**
     * Retrieves all Units with pagination.
     *
     * @param pageable the pagination parameters
     * @return a page of unit responses
     */
    @Transactional(readOnly = true)
    public Page<UnitResponse> findAllUnits(Pageable pageable) {
        logger.debug("Retrieving units with pagination: {}", pageable);
        return unitRepository.findAll(pageable).map(UnitMapper::toResponse);
    }

    /**
     * Retrieves all Units with optional search filter and pagination.
     *
     * @param search optional search term for filtering units by code or name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of unit responses
     */
    @Transactional(readOnly = true)
    public Page<UnitResponse> findAllUnitsFiltered(Optional<String> search, Pageable pageable) {
        logger.debug("Retrieving units with search: {} and pagination: {}", search.orElse(null), pageable);
        if (search.isPresent() && !search.get().isBlank()) {
            return unitRepository.searchByCodeOrName(search.get(), pageable).map(UnitMapper::toResponse);
        }
        return unitRepository.findAll(pageable).map(UnitMapper::toResponse);
    }

    /**
     * Updates an existing Unit.
     *
     * <p>
     * Only fields provided in the request are updated. Validates code uniqueness if a new code is provided. If
     * isDefault is set to true, ensures only one default unit exists per type.
     *
     * @param id the unit ID to update
     * @param request the update request
     * @return the updated unit response
     * @throws ResourceNotFoundException if the unit, or a newly referenced unit type, is not found
     * @throws DuplicateResourceException if the new code already exists for another unit
     */
    public UnitResponse updateUnit(UUID id, UpdateUnitRequest request) {
        logger.info("Updating unit with ID: {}", id);

        Unit entity = unitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.unit.not.found.by.id", id));

        if (request.code().isPresent()) {
            String newCode = request.code().get();
            if (unitRepository.existsByCodeAndIdNot(newCode, id)) {
                logger.warn("Duplicate code for update: {}", newCode);
                throw new DuplicateResourceException("exception.duplicate.unit.code", newCode);
            }
        }

        UnitType newUnitType = request.unitTypeId().map(this::findUnitTypeOrThrow).orElse(null);

        // If setting isDefault to true, unset any existing default for the same type
        if (request.isDefault().isPresent() && request.isDefault().get()) {
            UnitType typeToCheck = newUnitType != null ? newUnitType : entity.getUnitType();
            unitRepository.findByUnitTypeIdAndIsDefaultTrue(typeToCheck.getId()).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    logger.debug("Unsetting previous default unit for type: {}", typeToCheck.getCode());
                    existing.setIsDefault(false);
                    unitRepository.save(existing);
                }
            });
        }

        Unit updated = UnitMapper.updateEntity(entity, request, newUnitType);
        Unit saved = unitRepository.saveAndFlush(updated);

        logger.debug("Unit updated: {}", saved.getId());
        return UnitMapper.toResponse(saved);
    }

    /**
     * Deletes a Unit by ID.
     *
     * <p>
     * A unit pinned onto a recorded batch analysis row cannot be deleted (MP-689): that foreign key is
     * {@code ON DELETE RESTRICT}, so without this pre-check the violation would reach the caller as an opaque integrity
     * error — a 500 — instead of a 409 naming the unit. Deactivate the unit instead.
     *
     * @param id the unit ID to delete
     * @throws ResourceNotFoundException if the unit is not found
     * @throws ResourceInUseException if a recorded batch analysis row pins this unit
     */
    public void deleteUnit(UUID id) {
        logger.info("Deleting unit with ID: {}", id);

        Unit unit = unitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.unit.not.found.by.id", id));

        if (batchAnalysisRowRepository.existsByUnitId(id)) {
            logger.warn("Unit '{}' is pinned by a recorded batch analysis and cannot be deleted", unit.getCode());
            throw new ResourceInUseException("exception.unit.in.use", unit.getName());
        }

        unitRepository.deleteById(id);
        logger.debug("Unit deleted: {}", id);
    }

    // =====================================
    // Unit Type Methods
    // =====================================

    /**
     * Creates a new UnitType.
     *
     * @param request the creation request containing the unit type details
     * @return the created unit type response with audit fields
     * @throws DuplicateResourceException if a unit type with this code already exists
     */
    public UnitTypeResponse createUnitType(CreateUnitTypeRequest request) {
        logger.info("Creating unit type with code: {}", request.code());

        if (unitTypeRepository.existsByCode(request.code())) {
            logger.warn("Duplicate unit type code: {}", request.code());
            throw new DuplicateResourceException("exception.duplicate.unit.type.code", request.code());
        }

        UnitType saved = unitTypeRepository.save(UnitTypeMapper.toEntity(request));

        logger.debug("Unit type created: {}", saved.getId());
        return UnitTypeMapper.toResponse(saved);
    }

    /**
     * Retrieves a UnitType by ID.
     *
     * @param id the unit type ID
     * @return the unit type response
     * @throws ResourceNotFoundException if the unit type is not found
     */
    @Transactional(readOnly = true)
    public UnitTypeResponse findUnitTypeById(UUID id) {
        logger.debug("Retrieving unit type with ID: {}", id);
        return UnitTypeMapper.toResponse(findUnitTypeOrThrow(id));
    }

    /**
     * Retrieves all UnitTypes with optional search filter and pagination.
     *
     * @param search optional search term for filtering by code or name (case-insensitive)
     * @param pageable the pagination information
     * @return a page of unit type responses
     */
    @Transactional(readOnly = true)
    public Page<UnitTypeResponse> findAllUnitTypesFiltered(Optional<String> search, Pageable pageable) {
        return findAllUnitTypesFiltered(search, Optional.empty(), pageable);
    }

    /**
     * Retrieves unit types, optionally narrowed by a fuzzy search term or by an exact set of codes.
     *
     * <p>
     * The two filters are mutually exclusive and {@code codes} wins: it is the precise one, used by callers that know
     * which types they want (the pricing screens ask for weight and volume only). Comparison is case-insensitive, so
     * callers need not match the stored casing. An empty-but-present {@code codes} returns an empty page rather than
     * falling back to everything — asking for no codes and getting every type would be a surprising widening.
     *
     * @param search optional case-insensitive term matched against code or name
     * @param codes optional exact set of unit type codes
     * @param pageable the pagination parameters
     * @return a page of matching unit types
     */
    public Page<UnitTypeResponse> findAllUnitTypesFiltered(Optional<String> search, Optional<List<String>> codes,
            Pageable pageable) {
        logger.debug("Retrieving unit types with search: {} codes: {} and pagination: {}", search.orElse(null),
                codes.orElse(null), pageable);

        if (codes.isPresent()) {
            List<String> normalised = codes.get().stream().filter(code -> code != null && !code.isBlank())
                    .map(code -> code.toLowerCase(Locale.ROOT)).toList();
            if (normalised.isEmpty()) {
                return Page.empty(pageable);
            }
            return unitTypeRepository.findByCodeIn(normalised, pageable).map(UnitTypeMapper::toResponse);
        }

        if (search.isPresent() && !search.get().isBlank()) {
            return unitTypeRepository.searchByCodeOrName(search.get(), pageable).map(UnitTypeMapper::toResponse);
        }
        return unitTypeRepository.findAll(pageable).map(UnitTypeMapper::toResponse);
    }

    /**
     * Updates an existing UnitType.
     *
     * <p>
     * Only fields provided in the request are updated. Validates code uniqueness if a new code is provided.
     *
     * @param id the unit type ID to update
     * @param request the update request
     * @return the updated unit type response
     * @throws ResourceNotFoundException if the unit type is not found
     * @throws DuplicateResourceException if the new code already exists for another unit type
     */
    public UnitTypeResponse updateUnitType(UUID id, UpdateUnitTypeRequest request) {
        logger.info("Updating unit type with ID: {}", id);

        UnitType entity = findUnitTypeOrThrow(id);

        if (request.code().isPresent() && unitTypeRepository.existsByCodeAndIdNot(request.code().get(), id)) {
            logger.warn("Duplicate code for update: {}", request.code().get());
            throw new DuplicateResourceException("exception.duplicate.unit.type.code", request.code().get());
        }

        UnitType saved = unitTypeRepository.saveAndFlush(UnitTypeMapper.updateEntity(entity, request));

        logger.debug("Unit type updated: {}", saved.getId());
        return UnitTypeMapper.toResponse(saved);
    }

    /**
     * Deletes a UnitType by ID.
     *
     * <p>
     * A unit type referenced by any unit cannot be deleted (the FK is {@code ON DELETE RESTRICT}); this is pre-checked
     * so the caller gets a business error instead of a raw constraint violation. Deactivate the type instead.
     *
     * @param id the unit type ID to delete
     * @throws ResourceNotFoundException if the unit type is not found
     * @throws BusinessRuleException if any unit still references this type
     */
    public void deleteUnitType(UUID id) {
        logger.info("Deleting unit type with ID: {}", id);

        UnitType entity = findUnitTypeOrThrow(id);

        if (unitRepository.existsByUnitTypeId(id)) {
            logger.warn("Unit type is in use and cannot be deleted: {}", id);
            throw new BusinessRuleException("exception.unit.type.in.use", entity.getName());
        }

        unitTypeRepository.deleteById(id);
        logger.debug("Unit type deleted: {}", id);
    }

    private UnitType findUnitTypeOrThrow(UUID id) {
        return unitTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.unit.type.not.found.by.id", id));
    }

    // ========================================================================
    // Currency
    // ========================================================================

    /**
     * Retrieves all currencies ordered by code.
     *
     * @return list of currency responses
     */
    @Transactional(readOnly = true)
    public List<CurrencyResponse> getAllCurrencies() {
        logger.debug("Retrieving all currencies");
        return CurrencyMapper.toResponseList(currencyRepository.findAllByOrderByCodeAsc());
    }
}
