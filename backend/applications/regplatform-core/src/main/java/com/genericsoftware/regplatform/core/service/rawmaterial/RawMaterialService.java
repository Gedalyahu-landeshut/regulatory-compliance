package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDescription;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialInternalStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ChemicalCategory;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.InternalStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawMaterialRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSearchCriteria;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSearchResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawMaterialRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawMaterialMapper;
import com.genericsoftware.regplatform.core.repository.RawMaterialCodeHistoryRepository;
import com.genericsoftware.regplatform.core.repository.RawMaterialRegulatoryNotesRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseLineRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.AlternativeSupplierRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCountryOriginRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialDescriptionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialDocumentRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialFavoriteRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialNaturalIndexRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialOriginRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialOriginTypeRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialPropertyRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpmStatusRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSustainabilityComponentRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialTestingStatusRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialViewHistoryRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialInternalStatusRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSupplierRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.UsageAndStorageConditionsRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ChemicalCategoryRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.InternalStatusReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ProductTypeRepository;
import com.genericsoftware.regplatform.core.repository.warning.RawMaterialFTORepository;
import com.genericsoftware.regplatform.core.repository.warning.RawMaterialNoteRepository;
import com.genericsoftware.regplatform.core.repository.warning.RawMaterialWarningRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing raw materials with CRUD operations.
 *
 * <p>
 * Handles business logic for raw material creation, retrieval, updates, and deletion. Enforces uniqueness constraints
 * on commercial names.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialService {

    private final RawMaterialRepository repository;
    private final FormulaPhaseLineRepository formulaPhaseLineRepository;
    private final RawMaterialDescriptionRepository descriptionRepository;
    private final ProductTypeRepository productTypeRepository;
    private final ChemicalCategoryRepository chemicalCategoryRepository;

    // Repositories for cascade deletion
    private final RawMaterialPropertyRepository propertyRepository;
    private final RawMaterialOriginRepository originRepository;
    private final RawMaterialCountryOriginRepository countryOriginRepository;
    private final RawMaterialOriginTypeRepository originTypeRepository;
    private final RawMaterialSustainabilityComponentRepository sustainabilityComponentRepository;
    private final RawMaterialNaturalIndexRepository naturalIndexRepository;
    private final RawMaterialSpmStatusRepository spmStatusRepository;
    private final RawMaterialDocumentRepository documentRepository;
    private final RawMaterialTestingStatusRepository testingStatusRepository;
    private final RawMaterialFavoriteRepository favoriteRepository;
    private final RawMaterialViewHistoryRepository viewHistoryRepository;
    private final RawMaterialWarningRepository warningRepository;
    private final RawMaterialNoteRepository noteRepository;
    private final RawMaterialFTORepository ftoRepository;
    private final AlternativeSupplierRepository alternativeSupplierRepository;
    private final RawMaterialCompositionRepository compositionRepository;
    private final RawMaterialCodeHistoryRepository codeHistoryRepository;
    private final RawMaterialRegulatoryNotesRepository regulatoryNotesRepository;
    private final UsageAndStorageConditionsRepository usageAndStorageConditionsRepository;
    private final RawmaterialSiteRepository siteRepository;
    private final RawmaterialSupplierRepository supplierRepository;
    private final RawmaterialInternalStatusRepository internalStatusRepository;
    private final InternalStatusReferenceDataRepository internalStatusRefRepository;

    /**
     * Owns the Multisourcing membership step of {@link #delete(UUID)}: the rule that a group losing its last member
     * becomes inactive lives in one place, and that place is not here.
     */
    private final MultisourcingGroupService multisourcingGroupService;

    /**
     * Creates a new raw material with the provided details.
     *
     * <p>
     * Validates that the commercial name is unique across the system. Throws DuplicateResourceException if the name
     * already exists.
     *
     * <p>
     * The new raw material gets exactly one internal status, in the same transaction: the one named by
     * {@code internalStatusId} when given (it must exist and be active), otherwise the one flagged as the default for
     * new raw materials (MP-706). All checks run before anything is written, so a refused request creates nothing.
     *
     * <p>
     * Example:
     *
     * <pre>
     * var request = new CreateRawMaterialRequest("Glycerin USP", null, null, null, null); // default status
     * RawMaterialResponse response = service.create(request);
     * </pre>
     *
     * @param request the creation request
     * @return the created raw material response with generated ID and audit fields
     * @throws DuplicateResourceException if the commercial name already exists
     * @throws ResourceNotFoundException if the product type or the requested internal status does not exist
     * @throws BusinessRuleException if the product type or the requested internal status is inactive, or no status is
     * requested and none is the default for new raw materials
     * @see CreateRawMaterialRequest
     * @see RawMaterialResponse
     */
    public RawMaterialResponse create(CreateRawMaterialRequest request) {
        log.info("Creating raw material with commercial name: {}", request.commercialName());

        if (repository.existsByCommercialName(request.commercialName())) {
            log.warn("Duplicate commercial name: {}", request.commercialName());
            throw new DuplicateResourceException("exception.duplicate.commercial.name", request.commercialName());
        }

        // Validate product type if provided (before creating anything)
        ProductType productType = null;
        if (request.productTypeId() != null) {
            productType = productTypeRepository.findById(request.productTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("exception.product.type.not.found.by.id",
                            request.productTypeId()));
            if (!productType.getActive()) {
                throw new BusinessRuleException("exception.reference.data.inactive", productType.getName());
            }
        }

        InternalStatus internalStatus = resolveInternalStatus(request);

        RawMaterial entity = RawMaterialMapper.toEntity(request);
        RawMaterial saved = repository.save(entity);

        // Create RawMaterialDescription if any description fields are provided
        if (hasDescriptionFields(request)) {
            log.debug("Creating description for raw material: {}", saved.getId());
            RawMaterialDescription description =
                    RawMaterialDescription.builder().rawMaterialId(saved.getId()).description(request.description())
                            .productType(productType).launchDate(request.launchDate()).build();
            descriptionRepository.save(description);
        }

        // Every new raw material gets exactly one status: the requested one, or the default (MP-706)
        RawmaterialInternalStatus statusAssociation = RawmaterialInternalStatus.builder().rawmaterialId(saved.getId())
                .internalStatusId(internalStatus.getId()).internalStatus(internalStatus).build();
        internalStatusRepository.save(statusAssociation);
        log.debug("Assigned internal status {} to raw material: {}", internalStatus.getId(), saved.getId());

        log.debug("Raw material created with ID: {}", saved.getId());
        return RawMaterialMapper.toResponse(saved);
    }

    /**
     * Resolves the internal status a new raw material gets, without writing anything.
     *
     * <p>
     * When the request names a status, that status is used and must exist and be active. When it does not, the status
     * flagged as the default for new raw materials is used (MP-706); the default is not looked up in the first case.
     *
     * @param request the creation request
     * @return the internal status to assign
     * @throws ResourceNotFoundException if the requested internal status does not exist
     * @throws BusinessRuleException if the requested internal status is inactive, or none was requested and no status
     * is the default for new raw materials
     */
    private InternalStatus resolveInternalStatus(CreateRawMaterialRequest request) {
        if (request.internalStatusId() == null) {
            return internalStatusRefRepository.findByDefaultForNewRawMaterialTrue().orElseThrow(() -> {
                log.warn("Refusing to create raw material: no default internal status is set");
                return new BusinessRuleException("exception.raw.material.no.default.internal.status");
            });
        }
        InternalStatus requested = internalStatusRefRepository.findById(request.internalStatusId())
                .orElseThrow(() -> new ResourceNotFoundException("exception.internal.status.not.found.by.id",
                        request.internalStatusId()));
        if (!requested.getActive()) {
            log.warn("Refusing to create raw material: internal status {} is inactive", requested.getCode());
            throw new BusinessRuleException("exception.reference.data.inactive", requested.getCode());
        }
        return requested;
    }

    /**
     * Checks if any description fields are provided in the request.
     *
     * @param request the creation request
     * @return true if description, productTypeId, or launchDate is provided
     */
    private boolean hasDescriptionFields(CreateRawMaterialRequest request) {
        return request.description() != null || request.productTypeId() != null || request.launchDate() != null;
    }

    /**
     * Retrieves a raw material by its unique ID.
     *
     * @param id the unique identifier of the raw material
     * @return the raw material response
     * @throws ResourceNotFoundException if no raw material with the given ID exists
     */
    @Transactional(readOnly = true)
    public RawMaterialResponse findById(UUID id) {
        log.debug("Retrieving raw material with ID: {}", id);
        return repository.findById(id).map(RawMaterialMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("exception.raw.material.not.found.by.id", id));
    }

    /**
     * Retrieves a paginated list of all raw materials.
     *
     * <p>
     * Results are sorted and paginated according to the provided Pageable. Default sorting is by createdDate in
     * descending order.
     *
     * @param pageable the pagination parameters (page, size, sort)
     * @return a page of raw material responses
     */
    @Transactional(readOnly = true)
    public Page<RawMaterialResponse> findAll(Pageable pageable) {
        log.debug("Retrieving all raw materials - Pagination: {}", pageable);
        Page<RawMaterial> page = repository.findAll(pageable);
        return new PageImpl<>(RawMaterialMapper.toResponseList(page.getContent()), pageable, page.getTotalElements());
    }

    /**
     * Searches for raw materials using the provided criteria.
     *
     * <p>
     * Supports filtering by commercial name, site code, supplier code, internal status code, and raw material code. All
     * filters support partial matching (case-insensitive). Uses JPQL with LEFT JOINs to include raw materials even if
     * they don't have site, supplier, or internal status associations.
     *
     * <p>
     * When a raw material has multiple sites, it will appear as multiple rows in the result (one per site). If a raw
     * material has no site associations, it will appear once with null site-related fields.
     *
     * <p>
     * Example:
     *
     * <pre>
     * var criteria = new RawMaterialSearchCriteria(Optional.of("Glycerin"), Optional.of("SITE-A"), Optional.empty(),
     *         Optional.empty(), Optional.empty());
     * var page = service.search(criteria, PageRequest.of(0, 20));
     * </pre>
     *
     * @param criteria the search criteria containing optional filters
     * @param pageable the pagination parameters
     * @return a page of raw material search results with site-specific information
     */
    @Transactional(readOnly = true)
    public Page<RawMaterialSearchResponse> search(RawMaterialSearchCriteria criteria, Pageable pageable) {
        log.debug("Searching raw materials with criteria: {}", criteria);

        return repository.searchRawMaterials(criteria.commercialName().orElse(null), criteria.siteCode().orElse(null),
                criteria.supplierCode().orElse(null), criteria.internalStatusCode().orElse(null),
                criteria.rawMaterialCode().orElse(null), pageable);
    }

    /**
     * Updates an existing raw material with new values.
     *
     * <p>
     * Performs a partial update: only fields present in the request are updated, all other fields retain their existing
     * values. Validates that the new commercial name (if provided) is unique.
     *
     * <p>
     * Example:
     * 
     * <pre>
     * var request = new UpdateRawMaterialRequest(Optional.of("Glycerin USP Grade"));
     * RawMaterialResponse response = service.update(rawMaterialId, request);
     * </pre>
     *
     * @param id the ID of the raw material to update
     * @param request the update request with optional fields
     * @return the updated raw material response
     * @throws ResourceNotFoundException if no raw material with the given ID exists
     * @throws DuplicateResourceException if the new commercial name already exists
     * @see UpdateRawMaterialRequest
     */
    public RawMaterialResponse update(UUID id, UpdateRawMaterialRequest request) {
        log.info("Updating raw material with ID: {}", id);

        RawMaterial entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("exception.raw.material.not.found.by.id", id));

        if (request.commercialName().isPresent()) {
            String newName = request.commercialName().get();
            if (repository.existsByCommercialNameAndIdNot(newName, id)) {
                log.warn("Commercial name already in use: {}", newName);
                throw new DuplicateResourceException("exception.duplicate.commercial.name", newName);
            }
        }

        // Resolve chemical category if provided
        if (request.chemicalCategoryId().isPresent()) {
            if (request.chemicalCategoryId().get() != null) {
                ChemicalCategory chemicalCategory =
                        chemicalCategoryRepository.findById(request.chemicalCategoryId().get())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                        "exception.chemical.category.not.found.by.id",
                                        request.chemicalCategoryId().get()));
                if (!chemicalCategory.getActive()) {
                    throw new BusinessRuleException("exception.reference.data.inactive", chemicalCategory.getName());
                }
                entity.setChemicalCategory(chemicalCategory);
            } else {
                // Explicit null means clear the category
                entity.setChemicalCategory(null);
            }
        }

        RawMaterial updated = RawMaterialMapper.updateEntity(entity, request);
        RawMaterial saved = repository.save(updated);

        log.debug("Raw material updated: {}", saved.getId());
        return RawMaterialMapper.toResponse(saved);
    }

    /**
     * Deletes a raw material by its ID, cascading deletion to all related child entities.
     *
     * <p>
     * This method performs cascade deletion at the service layer, removing all child entities before deleting the raw
     * material itself. The deletion order ensures referential integrity without database-level cascade constraints.
     *
     * <p>
     * Deleted child entities include:
     * <ul>
     * <li>RawMaterialDescription</li>
     * <li>RawMaterialProperty (junction table)</li>
     * <li>RawMaterialOrigin</li>
     * <li>RawMaterialCountryOrigin</li>
     * <li>RawMaterialOriginType</li>
     * <li>RawMaterialSustainabilityComponent</li>
     * <li>RawMaterialNaturalIndex</li>
     * <li>RawMaterialSpmStatus</li>
     * <li>RawMaterialDocument</li>
     * <li>RawMaterialTestingStatus</li>
     * <li>RawMaterialFavorite</li>
     * <li>RawMaterialViewHistory</li>
     * <li>RawMaterialWarning</li>
     * <li>RawMaterialNote</li>
     * <li>RawMaterialFTO</li>
     * <li>AlternativeSupplier</li>
     * <li>RawMaterialComposition</li>
     * <li>RawMaterialCodeHistory</li>
     * <li>RawMaterialRegulatoryNotes</li>
     * <li>UsageAndStorageConditions</li>
     * <li>RawmaterialSite</li>
     * <li>RawmaterialSupplier</li>
     * <li>RawmaterialInternalStatus</li>
     * <li>MultisourcingGroupMember — removed through {@link MultisourcingGroupService#removeMembership(UUID)}, which
     * also deactivates a group that drops to zero members (MP-701 AC8)</li>
     * </ul>
     *
     * <p>
     * The Multisourcing membership is removed <strong>first</strong>, and not by a repository call of its own.
     * {@code fk_multisourcing_group_member_rawmaterial} is {@code ON DELETE RESTRICT}, so the delete would abort while
     * a member row existed; and a database cascade would have removed that row with no service code running, leaving an
     * active group with zero members — a state the contract declares impossible, the catalog cannot hide and the
     * candidate query would offer as a join target. Routing it through the group service is what keeps one owner of the
     * deactivation rule.
     *
     * @param id the ID of the raw material to delete
     * @throws ResourceNotFoundException if no raw material with the given ID exists
     * @throws ResourceInUseException if a formula line still holds the raw material (MP-690)
     */
    public void delete(UUID id) {
        log.info("Deleting raw material with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Raw material not found for deletion: {}", id);
            throw new ResourceNotFoundException("exception.raw.material.not.found.by.id", id);
        }

        refuseIfUsedByFormulas(id);

        // Before any child delete: the member row must go, and an emptied group must be deactivated (MP-701 AC8).
        multisourcingGroupService.removeMembership(id);
        log.debug("Removed Multisourcing membership for raw material: {}", id);

        log.debug("Cascading deletion for raw material ID: {}", id);

        // Delete all child entities in proper order (children before parent)
        propertyRepository.deleteByRawMaterialId(id);
        log.debug("Deleted properties for raw material: {}", id);

        originRepository.deleteByRawMaterialId(id);
        log.debug("Deleted origins for raw material: {}", id);

        countryOriginRepository.deleteByRawMaterialId(id);
        log.debug("Deleted country origins for raw material: {}", id);

        originTypeRepository.deleteByRawMaterialId(id);
        log.debug("Deleted origin types for raw material: {}", id);

        sustainabilityComponentRepository.deleteByRawMaterialId(id);
        log.debug("Deleted sustainability components for raw material: {}", id);

        naturalIndexRepository.deleteByRawMaterialId(id);
        log.debug("Deleted natural indices for raw material: {}", id);

        spmStatusRepository.deleteByRawMaterialId(id);
        log.debug("Deleted SPM statuses for raw material: {}", id);

        // Delete description (one-to-one relationship, uses rawMaterialId as primary key)
        descriptionRepository.deleteById(id);
        log.debug("Deleted description for raw material: {}", id);

        // Delete documents (may have associated DocumentCore entities)
        documentRepository.findByRawMaterialId(id, org.springframework.data.domain.Pageable.unpaged()).getContent()
                .forEach(doc -> documentRepository.deleteById(doc.getId()));
        log.debug("Deleted documents for raw material: {}", id);

        // Delete testing status (one-to-one relationship)
        testingStatusRepository.findByRawMaterialId(id)
                .ifPresent(status -> testingStatusRepository.deleteById(status.getId()));
        log.debug("Deleted testing status for raw material: {}", id);

        // Delete user-related data
        favoriteRepository.findByRawMaterialId(id).forEach(favorite -> favoriteRepository.deleteById(favorite.getId()));
        log.debug("Deleted favorites for raw material: {}", id);

        viewHistoryRepository.findByRawMaterialId(id)
                .forEach(history -> viewHistoryRepository.deleteById(history.getId()));
        log.debug("Deleted view history for raw material: {}", id);

        // Delete warnings (junction table with alert labels)
        warningRepository.findByRawMaterialId(id).forEach(warning -> warningRepository.deleteById(warning.getId()));
        log.debug("Deleted warnings for raw material: {}", id);

        // Delete note (one-to-one relationship)
        noteRepository.findByRawMaterialId(id).ifPresent(note -> noteRepository.deleteById(note.getId()));
        log.debug("Deleted note for raw material: {}", id);

        // Delete FTO (one-to-one relationship)
        ftoRepository.findByRawMaterialId(id).ifPresent(fto -> ftoRepository.deleteById(fto.getId()));
        log.debug("Deleted FTO for raw material: {}", id);

        // Delete alternative suppliers
        alternativeSupplierRepository.deleteByRawMaterialId(id);
        log.debug("Deleted alternative suppliers for raw material: {}", id);

        // Delete compositions (including all child ingredient/allergen/impurity compositions)
        compositionRepository.findByRawMaterialIdOrderByVersionNumberDesc(id)
                .forEach(composition -> compositionRepository.deleteById(composition.getId()));
        log.debug("Deleted compositions for raw material: {}", id);

        // Delete code history records
        codeHistoryRepository
                .findByRawmaterialIdOrderByCreatedDateDesc(id, org.springframework.data.domain.Pageable.unpaged())
                .forEach(history -> codeHistoryRepository.deleteById(history.getId()));
        log.debug("Deleted code history for raw material: {}", id);

        // Delete regulatory notes (one-to-one relationship)
        repository.findById(id).ifPresent(rm -> regulatoryNotesRepository.deleteByRawmaterial(rm));
        log.debug("Deleted regulatory notes for raw material: {}", id);

        // Delete usage and storage conditions (one-to-one relationship, uses rawMaterialId)
        usageAndStorageConditionsRepository.deleteById(id);
        log.debug("Deleted usage and storage conditions for raw material: {}", id);

        // Delete site associations (one-to-many relationship)
        siteRepository.findAllByRawmaterialId(id).forEach(site -> siteRepository.deleteById(site.getId()));
        log.debug("Deleted site associations for raw material: {}", id);

        // Delete supplier association (one-to-one relationship)
        supplierRepository.findByRawmaterialId(id)
                .ifPresent(supplier -> supplierRepository.deleteById(supplier.getId()));
        log.debug("Deleted supplier association for raw material: {}", id);

        // Delete internal status association (one-to-one relationship)
        internalStatusRepository.findByRawmaterialId(id)
                .ifPresent(status -> internalStatusRepository.deleteById(status.getId()));
        log.debug("Deleted internal status association for raw material: {}", id);

        // Finally, delete the raw material itself
        repository.deleteById(id);
        log.info("Raw material deleted successfully: {}", id);
    }

    /**
     * Refuses to delete a raw material that a formula line still holds (MP-690), naming the formulas so the user can
     * act on them. The {@code ON DELETE RESTRICT} foreign key on {@code formula_phase_line.rawmaterial_id} is the
     * backstop; this check turns its opaque refusal into a precise 409.
     *
     * @param id the raw material id
     * @throws ResourceInUseException if any formula line holds the raw material
     */
    private void refuseIfUsedByFormulas(UUID id) {
        List<String> formulaCodes = formulaPhaseLineRepository.findFormulaCodesByRawMaterialId(id);
        if (!formulaCodes.isEmpty()) {
            log.warn("Refusing to delete raw material {}: used by formulas {}", id, formulaCodes);
            throw new ResourceInUseException("exception.raw.material.in.use.by.formulas", formulaCodes.size(),
                    String.join(", ", formulaCodes));
        }
    }
}
