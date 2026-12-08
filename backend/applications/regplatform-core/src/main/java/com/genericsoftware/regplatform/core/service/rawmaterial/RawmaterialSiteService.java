package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialCodeHistory;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialSiteRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.GeneratedCodeResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialSiteRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawmaterialSiteMapper;
import com.genericsoftware.regplatform.core.repository.RawMaterialCodeHistoryRepository;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.CodeGenerationSettingRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CurrencyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing RawmaterialSite entities.
 *
 * <p>
 * Provides CRUD operations for raw material and site associations.
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawmaterialSiteService {

    /**
     * The {@code unit_type.code} values a Standard Price may be expressed in (MP-656 PO follow-up).
     *
     * <p>
     * Kept as a constant here rather than as a column on {@code unit_type} because the set is a business rule about
     * pricing, not admin-managed data: {@code unit_type} rows are editable and an admin may add more categories, but
     * which of them can qualify a price is a decision this service owns. Matched on {@code code} and not on
     * {@code name}, because a type can be renamed in the admin console while its code stays stable, and matched
     * case-sensitively so the rule is exactly the one the Sites &amp; Suppliers row editor applies client-side (see
     * {@code PRICE_UNIT_TYPE_CODES} in {@code site-codes-card.tsx}) — a unit the API accepted but the dropdown hid
     * would be unrepairable through the UI.
     */
    private static final Set<String> PRICE_UNIT_TYPE_CODES = Set.of("WEIGHT", "VOLUME");

    private final RawmaterialSiteRepository repository;
    private final SiteReferenceDataRepository siteRepository;
    private final CodeGenerationSettingRepository codeGenerationSettingRepository;
    private final RawMaterialCodeHistoryRepository codeHistoryRepository;
    private final CurrencyRepository currencyRepository;
    private final UnitRepository unitRepository;
    private final CompanyRepository companyRepository;

    /**
     * Creates a new raw material site association.
     *
     * @param request the create request
     * @param rawmaterialId the owning raw material ID
     * @return the created raw material site response
     * @throws DuplicateResourceException if the raw material is already associated with the site
     * @throws ResourceNotFoundException if the site, currency, unit or supplier company referenced by the request does
     * not exist
     * @throws BusinessRuleException if the site is inactive, if the row carries a price and its currency or unit is
     * inactive, if a price is set without a currency and a unit, or if a price is expressed in a unit that is not a
     * unit of weight or volume
     */
    public RawmaterialSiteResponse create(CreateRawmaterialSiteRequest request, UUID rawmaterialId) {
        log.info("Creating new raw material site for rawmaterial ID: {} and site ID: {}", rawmaterialId,
                request.siteId());

        // Check for duplicate composite key (rawmaterialId + siteId)
        if (repository.existsByRawmaterialIdAndSiteId(rawmaterialId, request.siteId())) {
            log.warn("Raw material site association already exists: rawmaterial={}, site={}", rawmaterialId,
                    request.siteId());
            throw new DuplicateResourceException("exception.rawmaterial.site.already.exists", rawmaterialId,
                    request.siteId());
        }

        // Fetch the Site entity to populate the relationship
        Site site = loadActiveSite(request.siteId());

        RawmaterialSite entity = RawmaterialSiteMapper.toEntity(request, rawmaterialId);
        entity.setSite(site);
        validatePricingTriplet(entity);
        resolveReferences(entity);
        RawmaterialSite saved = repository.save(entity);

        log.info("Raw material site created with ID: {}", saved.getId());
        return RawmaterialSiteMapper.toResponse(saved);
    }

    /**
     * Retrieves a raw material site by ID.
     *
     * <p>
     * The association must belong to {@code rawmaterialId}: the endpoint is nested under a raw material, so an
     * association owned by a different one is not reachable through this URL and is reported as a 404 rather than
     * returned. No privilege boundary is crossed by returning it — tenants are isolated by schema, so every row
     * reachable here already belongs to the caller's tenant — but a nested URL that ignores its parent makes the
     * nesting meaningless and lets a client cache or link a row under a raw material that does not own it.
     *
     * @param rawmaterialId the raw material ID the association must belong to
     * @param id the raw material site (association) ID
     * @return the raw material site response
     * @throws ResourceNotFoundException if the raw material site is not found or belongs to another raw material
     */
    @Transactional(readOnly = true)
    public RawmaterialSiteResponse getById(UUID rawmaterialId, UUID id) {
        log.debug("Fetching raw material site with ID: {} for raw material ID: {}", id, rawmaterialId);

        RawmaterialSite entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material site not found with ID: {}", id);
            return new ResourceNotFoundException("exception.rawmaterial.site.not.found.by.id", id);
        });
        verifyBelongsToRawmaterial(entity, rawmaterialId);

        return RawmaterialSiteMapper.toResponse(entity);
    }

    /**
     * Retrieves all raw material sites with pagination.
     *
     * @param pageable the pagination information
     * @return a page of raw material site responses
     */
    @Transactional(readOnly = true)
    public Page<RawmaterialSiteResponse> getAll(Pageable pageable) {
        log.debug("Fetching raw material sites with pagination: {}", pageable);
        return repository.findAll(pageable).map(RawmaterialSiteMapper::toResponse);
    }

    /**
     * Updates a raw material site.
     *
     * <p>
     * The association must belong to {@code rawmaterialId}: the endpoint is nested under a raw material, so an
     * association owned by a different one is not reachable through this URL and is reported as a 404 rather than
     * silently mutated.
     *
     * @param rawmaterialId the raw material ID the association must belong to
     * @param id the raw material site (association) ID
     * @param request the update request
     * @return the updated raw material site response
     * @throws ResourceNotFoundException if the raw material site is not found, belongs to another raw material, or
     * references a site, currency, unit or supplier company that does not exist
     * @throws DuplicateResourceException if updating the siteId would create a duplicate association
     * @throws BusinessRuleException if the target site is inactive, if the merged row carries a price and its currency
     * or unit is inactive, if a price is set without a currency and a unit, or if a price is expressed in a unit that
     * is not a unit of weight or volume
     */
    public RawmaterialSiteResponse update(UUID rawmaterialId, UUID id, UpdateRawmaterialSiteRequest request) {
        log.info("Updating raw material site with ID: {} for raw material ID: {}", id, rawmaterialId);

        RawmaterialSite entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material site not found with ID: {}", id);
            return new ResourceNotFoundException("exception.rawmaterial.site.not.found.by.id", id);
        });
        verifyBelongsToRawmaterial(entity, rawmaterialId);

        // Check if siteId is being updated
        if (request.siteId().isPresent() && !request.siteId().get().equals(entity.getSiteId())) {
            UUID newSiteId = request.siteId().get();

            // Check if the new combination would create a duplicate
            if (repository.existsByRawmaterialIdAndSiteIdAndIdNot(rawmaterialId, newSiteId, id)) {
                log.warn("Duplicate raw material site: rawmaterial={}, site={}, excludingId={}", rawmaterialId,
                        newSiteId, id);
                throw new DuplicateResourceException("exception.rawmaterial.site.already.exists", rawmaterialId,
                        newSiteId);
            }

            // Re-pointing the association: the target site gets the same existence and active checks create
            // applies, so a PUT cannot reach a site that create would have refused.
            entity.setSite(loadActiveSite(newSiteId));
        }

        // Capture code change for history
        String oldCode = entity.getRawmaterialCode();
        // Capture the original date: use modifiedDate if available, otherwise createdDate
        var previousCodeDate = entity.getModifiedDate() != null ? entity.getModifiedDate() : entity.getCreatedDate();
        RawmaterialSiteMapper.updateEntity(request, entity);
        String newCode = entity.getRawmaterialCode();

        // If code changed, save to history
        if (oldCode != null && newCode != null && !oldCode.equals(newCode)) {
            RawMaterialCodeHistory history = RawMaterialCodeHistory.builder().rawmaterialId(entity.getRawmaterialId())
                    .siteId(entity.getSiteId()).previousCode(oldCode).previousCodeDate(previousCodeDate).build();
            codeHistoryRepository.save(history);
            log.debug("Code history saved: rawmaterial={}, site={}, previousCode={}, previousCodeDate={}",
                    entity.getRawmaterialId(), entity.getSiteId(), oldCode, previousCodeDate);
        }

        validatePricingTriplet(entity);
        resolveReferences(entity);
        RawmaterialSite updated = repository.save(entity);

        log.info("Raw material site updated with ID: {}", id);
        return RawmaterialSiteMapper.toResponse(updated);
    }

    /**
     * Retrieves all raw material sites for a given raw material ID.
     *
     * @param rawmaterialId the raw material ID
     * @return list of raw material site responses
     */
    @Transactional(readOnly = true)
    public List<RawmaterialSiteResponse> getAllByRawmaterialId(UUID rawmaterialId) {
        log.debug("Fetching all raw material sites for rawmaterial ID: {}", rawmaterialId);
        return repository.findAllByRawmaterialId(rawmaterialId).stream().map(RawmaterialSiteMapper::toResponse)
                .toList();
    }

    /**
     * Deletes a raw material site by ID.
     *
     * <p>
     * The association must belong to {@code rawmaterialId}; one owned by a different raw material is not reachable
     * through this nested URL and is reported as a 404 rather than silently deleted.
     *
     * @param rawmaterialId the raw material ID the association must belong to
     * @param id the raw material site (association) ID
     * @throws ResourceNotFoundException if the raw material site is not found or belongs to another raw material
     */
    public void delete(UUID rawmaterialId, UUID id) {
        log.info("Deleting raw material site with ID: {} for raw material ID: {}", id, rawmaterialId);

        RawmaterialSite entity = repository.findById(id).orElseThrow(() -> {
            log.warn("Raw material site not found with ID: {}", id);
            return new ResourceNotFoundException("exception.rawmaterial.site.not.found.by.id", id);
        });
        verifyBelongsToRawmaterial(entity, rawmaterialId);

        repository.delete(entity);
        log.info("Raw material site deleted with ID: {}", id);
    }

    /**
     * Generates a new temporary code for a raw material site.
     *
     * <p>
     * Generates a code with the format PREFIX-XXXX where PREFIX is retrieved from the code_generation_setting table
     * (defaults to "SAMP-" if not configured) and XXXX is a 4-digit incremental number. The generated code is
     * automatically saved to the rawmaterialCode field. If a code previously existed, it is saved to code history.
     *
     * <p>
     * If the raw material site association does not exist, it will be automatically created before code generation.
     *
     * @param rawmaterialId the raw material ID
     * @param siteId the site reference ID (not the association ID)
     * @return the generated code response containing the generated code
     * @throws ResourceNotFoundException if the site reference is not found
     */
    public GeneratedCodeResponse generateCode(UUID rawmaterialId, UUID siteId) {
        log.info("Generating code for raw material ID: {} and site ID: {}", rawmaterialId, siteId);

        // Find or create the raw material site association
        RawmaterialSite site = repository.findByRawmaterialIdAndSiteId(rawmaterialId, siteId).orElseGet(() -> {
            log.info("Creating new raw material site association for rawmaterialId: {} and siteId: {}", rawmaterialId,
                    siteId);

            // Fetch the Site entity to populate the relationship
            Site siteRef = loadActiveSite(siteId);

            // Create new association without a code yet
            RawmaterialSite newSite =
                    RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(siteId).site(siteRef).build();

            return repository.save(newSite);
        });

        // Get the code prefix from database settings (default to "SAMP-" if not configured)
        String prefix = codeGenerationSettingRepository.findByCodeType("RAW_MATERIAL")
                .map(setting -> setting.getPrefix()).orElse("SAMP-");

        log.debug("Using code prefix: {}", prefix);

        // Find the highest code number currently in use
        int nextNumber = repository.findHighestCodeNumber(prefix).map(highest -> highest + 1).orElse(1);

        // Format the code as PREFIX-XXXX (4 digits with leading zeros)
        String generatedCode = String.format("%s%04d", prefix, nextNumber);

        log.debug("Generated code: {} for raw material site ID: {}", generatedCode, siteId);

        // If a code previously existed, save it to history
        String oldCode = site.getRawmaterialCode();
        if (oldCode != null && !oldCode.isBlank()) {
            // Capture the original date: use modifiedDate if available, otherwise createdDate
            var previousCodeDate = site.getModifiedDate() != null ? site.getModifiedDate() : site.getCreatedDate();
            RawMaterialCodeHistory history = RawMaterialCodeHistory.builder().rawmaterialId(rawmaterialId)
                    .siteId(site.getSiteId()).previousCode(oldCode).previousCodeDate(previousCodeDate).build();
            codeHistoryRepository.save(history);
            log.debug("Code history saved: rawmaterial={}, site={}, previousCode={}, previousCodeDate={}",
                    rawmaterialId, site.getSiteId(), oldCode, previousCodeDate);
        }

        // Update the raw material site with the generated code
        site.setRawmaterialCode(generatedCode);
        repository.save(site);

        log.info("Code generated and saved: {} for raw material site ID: {}", generatedCode, siteId);
        return new GeneratedCodeResponse(generatedCode);
    }

    /**
     * Generates a new temporary code without creating or saving it to the database.
     *
     * <p>
     * Generates a code with the format PREFIX-XXXX where PREFIX is retrieved from the code_generation_setting table
     * (defaults to "SAMP-" if not configured) and XXXX is a 4-digit incremental number.
     *
     * <p>
     * This method is useful for suggesting a code to the user during raw material creation without actually creating
     * the association or persisting the code. The code can be used as-is or modified by the user.
     *
     * @return the generated code response containing the suggested code
     */
    public GeneratedCodeResponse generateCodePreview() {
        log.info("Generating code preview (no persistence)");

        // Get the code prefix from database settings (default to "SAMP-" if not configured)
        String prefix = codeGenerationSettingRepository.findByCodeType("RAW_MATERIAL")
                .map(setting -> setting.getPrefix()).orElse("SAMP-");

        log.debug("Using code prefix: {}", prefix);

        // Find the highest code number currently in use
        int nextNumber = repository.findHighestCodeNumber(prefix).map(highest -> highest + 1).orElse(1);

        // Format the code as PREFIX-XXXX (4 digits with leading zeros)
        String generatedCode = String.format("%s%04d", prefix, nextNumber);

        log.debug("Generated code preview: {} (not persisted)", generatedCode);
        return new GeneratedCodeResponse(generatedCode);
    }

    /**
     * Enforces MP-656: a standard price has no business meaning without a currency and a unit.
     *
     * <p>
     * Runs against the MERGED entity rather than the request DTO. {@link UpdateRawmaterialSiteRequest} carries the
     * currency and the unit as {@code Optional} partial updates, so a request that sets only {@code pricePerUnit} says
     * nothing about the currency and unit already stored on the row: a DTO-level constraint would see two absent
     * components and could not tell a complete row from an incomplete one. Only the merged entity carries the state the
     * rule is about.
     *
     * <p>
     * Deliberately enforced here and not as a database {@code NOT NULL}: rows predating this rule keep a price without
     * a currency or a unit and continue to read back normally. The check runs on {@code create} and {@code update} only
     * — the two write paths through which the pricing fields can change. The other writers of this table
     * ({@code generateCode} in this class, and {@code RawmaterialBatchService}) touch no pricing field and do not run
     * it, so generating a code on a legacy incomplete row still succeeds and leaves its pricing exactly as it was.
     *
     * <p>
     * A legacy incomplete row is repaired through {@code update}, either by supplying the missing currency and unit —
     * which must then be active and satisfy {@link #requirePriceUnitType(Unit)} like any other priced row — or by
     * clearing the price. {@link UpdateRawmaterialSiteRequest} gives {@code pricePerUnit}, and only
     * {@code pricePerUnit}, replacement semantics precisely so the second option exists.
     *
     * <p>
     * A blank currency code counts as absent for <em>this</em> rule, so a price sent with {@code ""} is rejected here
     * rather than a few lines later. A blank is never persisted either way: the request records reject anything that is
     * not three letters, and {@link #resolveCurrency(RawmaterialSite)} looks a blank code up like any other and fails
     * to find it — nothing merely skips it through to the {@code fk_rawmaterial_site_currency} constraint.
     *
     * @param entity the association as it would be persisted
     * @throws BusinessRuleException if a price is present without a currency or without a unit
     */
    private void validatePricingTriplet(RawmaterialSite entity) {
        if (entity.getPricePerUnit() == null) {
            return;
        }
        if (entity.getCurrencyCode() == null || entity.getCurrencyCode().isBlank() || entity.getUnitId() == null) {
            log.warn("Rejected raw material site pricing: id={}, price={}, currencyCode={}, unitId={}", entity.getId(),
                    entity.getPricePerUnit(), entity.getCurrencyCode(), entity.getUnitId());
            throw new BusinessRuleException("exception.rawmaterial.site.price.requires.currency.and.unit");
        }
    }

    /**
     * Validates every reference the write points at, and re-points the entity's read-only association mirrors at what
     * it loaded.
     *
     * <p>
     * The reference-data convention requires the service, not the client, to enforce existence and {@code active}: the
     * dropdowns hiding a deactivated currency or unit are a convenience, not a control, and a raw foreign-key violation
     * would reach the caller as an opaque 500 rather than a localized message naming the offending value. The
     * {@code active} half of that is scoped to the priced case, which is the only case it protects — see the
     * {@code @implNote} below.
     *
     * <p>
     * Binds on write only, exactly like {@link #validatePricingTriplet(RawmaterialSite)}, and reads the MERGED row —
     * not just the components the request carried. {@code update} keeps the references as partial updates, so an
     * omitted component means "keep what is stored", and what is stored is what gets checked. <b>Existence</b> is
     * therefore re-checked on every save, for every reference the merged row names; a row referencing a since-deleted
     * id can never be written back. <b>{@code active} is checked more narrowly</b> — see the {@code @implNote} below.
     *
     * <p>
     * <b>Why it also writes.</b> {@code currency}, {@code unit} and {@code supplierCompany} are
     * {@code insertable = false, updatable = false} mirrors of the three id columns, so Hibernate never refreshes them
     * after {@code update} changes an id — {@code toResponse} would then read a resolved name belonging to the previous
     * value, or {@code null} for a value just set. Assigning the rows loaded here costs no extra query, is ignored by
     * the persister (the join columns are not writable), and makes the 200 body agree with what was written.
     * {@code create} already did the same for {@code site}.
     *
     * @implNote <b>The {@code active} check on the currency and on the unit fires only while the merged row carries a
     * price</b>, sharing the gate {@link #requirePriceUnitType(Unit)} already used. One rule, stated once: a rule whose
     * subject is the price fires only when there is a price. A currency and a unit qualify a price and mean nothing
     * beside it, so a stale reference on an unpriced row harms nothing — while a priced row must still point at live
     * reference data, and one naming a deactivated currency or unit is still refused. Two properties follow that are
     * worth knowing before deactivating reference data. First, the forcing function is intact where it matters: repair
     * a priced row by picking a live reference, or by clearing the price ({@code pricePerUnit} alone has replacement
     * semantics in {@link UpdateRawmaterialSiteRequest} precisely so that path exists). Second, the gate is what keeps
     * such a row repairable at all: neither the currency nor the unit is clearable, so an ungated check would refuse
     * <em>every</em> later save of the row — including a plain rename of its RM code — leaving the UI no way back short
     * of reactivating the reference row. The site check is deliberately not gated this way; see
     * {@link #loadActiveSite(UUID)} for why it needs no gate.
     *
     * @param entity the association as it would be persisted
     * @throws ResourceNotFoundException if the currency code, unit ID or supplier company ID does not exist
     * @throws BusinessRuleException if the row carries a price and its currency or unit is inactive, or if a price is
     * expressed in a unit that is not a unit of weight or volume
     */
    private void resolveReferences(RawmaterialSite entity) {
        resolveCurrency(entity);
        resolveUnit(entity);
        resolveSupplierCompany(entity);
    }

    /**
     * Loads the merged row's currency, rejects it when it is unknown — or, while the row carries a price, inactive —
     * and binds it to the entity.
     *
     * <p>
     * Existence is checked unconditionally; {@code active} only while {@code pricePerUnit} is set. A currency qualifies
     * a price and says nothing on its own, so a row that carries no price has no currency to judge, and refusing one
     * there would permanently lock a row whose currency was deactivated after the fact — the currency is not clearable
     * through {@link UpdateRawmaterialSiteRequest}, so there would be no way back. See the {@code @implNote} on
     * {@link #resolveReferences(RawmaterialSite)}.
     *
     * <p>
     * A blank code is looked up like any other value rather than skipped, so {@code ""} produces a 404 naming it
     * instead of reaching {@code fk_rawmaterial_site_currency} as an opaque integrity error. Real clients never get
     * that far: both request records constrain the code to three letters.
     *
     * @param entity the association as it would be persisted
     * @throws ResourceNotFoundException if the currency code does not exist
     * @throws BusinessRuleException if the row carries a price and the currency exists but is inactive
     */
    private void resolveCurrency(RawmaterialSite entity) {
        String currencyCode = entity.getCurrencyCode();
        if (currencyCode == null) {
            entity.setCurrency(null);
            return;
        }
        Currency currency = currencyRepository.findById(currencyCode).orElseThrow(() -> {
            log.warn("Currency not found with code: {}", currencyCode);
            return new ResourceNotFoundException("exception.currency.not.found.by.code", currencyCode);
        });
        if (entity.getPricePerUnit() != null) {
            requireActive(currency.getActive(), currency.getName());
        }
        entity.setCurrency(currency);
    }

    /**
     * Loads the merged row's unit, rejects it when it is unknown — or, while the row carries a price, inactive or not a
     * price unit — and binds it to the entity.
     *
     * <p>
     * Both price-subject rules share one gate, for the reason spelled out on {@link #requirePriceUnitType(Unit)}: the
     * column is the <em>Price</em> Unit, so a row with no price has no price unit to judge. Existence is checked
     * unconditionally, so a dangling {@code unit_id} can never be written back whatever the price is.
     *
     * @param entity the association as it would be persisted
     * @throws ResourceNotFoundException if the unit ID does not exist
     * @throws BusinessRuleException if the row carries a price and the unit is inactive, or if a price is expressed in
     * a unit that is not a unit of weight or volume
     */
    private void resolveUnit(RawmaterialSite entity) {
        UUID unitId = entity.getUnitId();
        if (unitId == null) {
            entity.setUnit(null);
            return;
        }
        Unit unit = unitRepository.findById(unitId).orElseThrow(() -> {
            log.warn("Unit not found with ID: {}", unitId);
            return new ResourceNotFoundException("exception.unit.not.found.by.id", unitId);
        });
        if (entity.getPricePerUnit() != null) {
            requireActive(unit.getActive(), unit.getName());
            requirePriceUnitType(unit);
        }
        entity.setUnit(unit);
    }

    /**
     * Loads the merged row's supplier company and binds it to the entity.
     *
     * <p>
     * Existence only, with no {@code active} check: {@code supplier_company_id} follows the MP-600 convention that any
     * company — active or not — may be named as a supplier, which {@code RawmaterialBatchService} applies to the same
     * column. The lookup exists so an unknown ID becomes a 404 naming it instead of reaching
     * {@code fk_rawmaterial_site_supplier_company} as an opaque integrity error.
     *
     * @param entity the association as it would be persisted
     * @throws ResourceNotFoundException if the supplier company ID does not exist
     */
    private void resolveSupplierCompany(RawmaterialSite entity) {
        UUID supplierCompanyId = entity.getSupplierCompanyId();
        if (supplierCompanyId == null) {
            entity.setSupplierCompany(null);
            return;
        }
        Company company = companyRepository.findById(supplierCompanyId).orElseThrow(() -> {
            log.warn("Supplier company not found with ID: {}", supplierCompanyId);
            return new ResourceNotFoundException("exception.company.not.found.by.id", supplierCompanyId);
        });
        entity.setSupplierCompany(company);
    }

    /**
     * Enforces the MP-656 PO follow-up: a Standard Price may only be expressed in a unit of weight or volume.
     *
     * <p>
     * Called only when the merged row carries a price, and that gate is the whole design. The rule is about the
     * <em>Price</em> Unit, so a row with no price has no price unit to judge; gating it this way keeps the forcing
     * function on every priced write while leaving two repair paths open on a row that already stores, say, a unit of
     * length — change the unit, or clear the price. An ungated check would read the merged row's stored unit on every
     * save and make such a row permanently un-updatable, including a rename of its code, which is precisely what MP-656
     * promises not to do to pre-existing rows.
     *
     * <p>
     * The {@code active} checks on the currency and the unit share this gate, for the same reason and with the same two
     * repair paths; see the {@code @implNote} on {@link #resolveReferences(RawmaterialSite)}.
     *
     * @param unit the unit the price is expressed in
     * @throws BusinessRuleException if the unit's type is not one of {@link #PRICE_UNIT_TYPE_CODES}
     */
    private void requirePriceUnitType(Unit unit) {
        UnitType unitType = unit.getUnitType();
        String unitTypeCode = unitType != null ? unitType.getCode() : null;
        if (unitTypeCode == null || !PRICE_UNIT_TYPE_CODES.contains(unitTypeCode)) {
            log.warn("Rejected raw material site pricing: unit '{}' has unit type '{}', which is not a price unit type",
                    unit.getCode(), unitTypeCode);
            throw new BusinessRuleException("exception.rawmaterial.site.price.unit.type.not.allowed", unit.getName());
        }
    }

    /**
     * Loads a site reference and rejects it when it is inactive.
     *
     * <p>
     * <b>Ungated, unlike the {@code active} check on the currency and the unit</b>, and for two independent reasons.
     * First, a site is not a price field: there is no price for the check to key off, and the association is meaningful
     * with or without one. Second — the reason the gate exists elsewhere does not arise here — this method runs only
     * where the caller <em>names</em> a site: {@code create}, {@code generateCode}'s create-if-absent path, and an
     * {@code update} that re-points {@code siteId}. It is never a re-validation of the site already stored on the row,
     * so a plain update of a row whose site was later deactivated does not reach it and is not blocked by it. There is
     * consequently no dead-end to gate away; refusing an inactive site here only stops a caller newly pointing at one.
     *
     * @param siteId the site reference ID
     * @return the site, guaranteed active
     * @throws ResourceNotFoundException if no site exists with that ID
     * @throws BusinessRuleException if the site is inactive
     */
    private Site loadActiveSite(UUID siteId) {
        Site site = siteRepository.findById(siteId).orElseThrow(() -> {
            log.warn("Site not found with ID: {}", siteId);
            return new ResourceNotFoundException("exception.site.not.found.by.id", siteId);
        });
        requireActive(site.getActive(), site.getName());
        return site;
    }

    /**
     * Rejects a reference-data row that is not active.
     *
     * <p>
     * Deliberately one helper for both policies: it is a predicate plus a throw, and it means exactly the same thing at
     * every call site. <b>Deciding when the check applies belongs to the caller, not here</b> —
     * {@link #loadActiveSite(UUID)} calls it unconditionally, while {@link #resolveCurrency(RawmaterialSite)} and
     * {@link #resolveUnit(RawmaterialSite)} call it only while the merged row carries a price. Splitting this into two
     * helpers would give one behaviour two names and push each caller's condition out of the caller, where it is read,
     * and into a method name, where it is not.
     *
     * @param active the row's active flag; a null flag is treated as inactive
     * @param name the row's display name, used as the message parameter
     * @throws BusinessRuleException if the row is not active
     */
    private void requireActive(Boolean active, String name) {
        if (!Boolean.TRUE.equals(active)) {
            log.warn("Rejected raw material site write: reference data '{}' is inactive", name);
            throw new BusinessRuleException("exception.reference.data.inactive", name);
        }
    }

    /**
     * Verifies that an association belongs to the raw material named in the request path.
     *
     * <p>
     * {@code /v1/raw-materials/{rawmaterialId}/sites/{id}} is a nested resource, so an association owned by a different
     * raw material simply does not exist at this URL. Reporting a mismatch as a 404 keeps the nesting meaningful
     * instead of letting any raw material ID address any association.
     *
     * @param entity the association loaded by ID
     * @param rawmaterialId the raw material ID taken from the request path
     * @throws ResourceNotFoundException if the association belongs to a different raw material
     */
    private void verifyBelongsToRawmaterial(RawmaterialSite entity, UUID rawmaterialId) {
        if (!entity.getRawmaterialId().equals(rawmaterialId)) {
            log.warn("Raw material site {} belongs to raw material {}, not {}", entity.getId(),
                    entity.getRawmaterialId(), rawmaterialId);
            throw new ResourceNotFoundException("exception.rawmaterial.site.not.found.by.id", entity.getId());
        }
    }
}
