package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.config.KeycloakBatchH2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialCodeHistory;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.GeneratedCodeResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialSiteRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.RawMaterialCodeHistoryRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CurrencyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitTypeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Integration tests for Raw Material code history tracking.
 *
 * <p>
 * Tests that code history is properly captured when raw material codes are updated or generated, using real database
 * context.
 *
 * @since 5.1
 */
@KeycloakBatchH2IntegrationTest
@DisplayName("RawmaterialSite Code History Integration Tests")
class RawmaterialSiteCodeHistoryH2IT {

    @Autowired
    private RawmaterialSiteService service;

    @Autowired
    private RawMaterialRepository rawMaterialRepository;

    @Autowired
    private RawmaterialSiteRepository siteRepository;

    @Autowired
    private RawMaterialCodeHistoryRepository codeHistoryRepository;

    @Autowired
    private SiteReferenceDataRepository siteReferenceDataRepository;

    @Autowired
    private CurrencyRepository currencyRepository;

    @Autowired
    private UnitRepository unitRepository;

    @Autowired
    private UnitTypeRepository unitTypeRepository;

    private RawMaterial createRawMaterial(String commercialName) {
        RawMaterial rawMaterial = RawMaterial.builder().commercialName(commercialName).build();
        return rawMaterialRepository.save(rawMaterial);
    }

    /**
     * Persists a unit of the given {@code unit_type} code, creating the type if this run has not yet needed it.
     *
     * @param unitCode the unit code
     * @param unitName the unit name
     * @param unitTypeCode the {@code unit_type.code}
     * @return the persisted unit
     */
    private Unit createUnit(String unitCode, String unitName, String unitTypeCode) {
        UnitType unitType = unitTypeRepository.findByCode(unitTypeCode).orElseGet(() -> unitTypeRepository
                .save(UnitType.builder().code(unitTypeCode).name(unitTypeCode).active(true).build()));
        return unitRepository.save(
                Unit.builder().code(unitCode).name(unitName).unitType(unitType).active(true).isDefault(false).build());
    }

    @Test
    @DisplayName("update saves code to history when code is changed")
    void update_savesCodeHistory_when_codeIsChanged() {
        // Given
        RawMaterial rawMaterial = createRawMaterial("Test Raw Material");
        Site referenceDataSite = Site.builder().code("SITE001").name("Test Site").build();
        Site savedSite = siteReferenceDataRepository.save(referenceDataSite);

        UUID rawmaterialId = rawMaterial.getId();
        RawmaterialSite entity = RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(savedSite.getId())
                .rawmaterialCode("OLD-CODE-001").build();
        RawmaterialSite saved = siteRepository.save(entity);

        // When - Update with new code
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("NEW-CODE-002"), null, Optional.empty(), Optional.empty(), Optional.empty());
        service.update(rawmaterialId, saved.getId(), request);

        // Then - Verify history was saved
        var histories = codeHistoryRepository.findByRawmaterialIdOrderByCreatedDateDesc(rawmaterialId,
                org.springframework.data.domain.PageRequest.of(0, 10));
        assertThat(histories.getContent()).hasSize(1);

        RawMaterialCodeHistory history = histories.getContent().getFirst();
        assertThat(history.getRawmaterialId()).isEqualTo(rawmaterialId);
        assertThat(history.getSiteId()).isEqualTo(savedSite.getId());
        assertThat(history.getPreviousCode()).isEqualTo("OLD-CODE-001");
    }

    @Test
    @DisplayName("update does not save history when code is not changed")
    void update_doesNotSaveHistory_when_codeIsNotChanged() {
        // Given
        RawMaterial rawMaterial = createRawMaterial("Test Raw Material 2");
        Site referenceDataSite = Site.builder().code("SITE002").name("Test Site 2").build();
        Site savedSite = siteReferenceDataRepository.save(referenceDataSite);

        UUID rawmaterialId = rawMaterial.getId();
        RawmaterialSite entity = RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(savedSite.getId())
                .rawmaterialCode("CODE-001").build();
        RawmaterialSite saved = siteRepository.save(entity);

        long initialHistoryCount = codeHistoryRepository.count();

        // When - Update without changing code
        UpdateRawmaterialSiteRequest request =
                new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of("CODE-001"), // Same code
                        null, Optional.empty(), Optional.empty(), Optional.empty());
        service.update(rawmaterialId, saved.getId(), request);

        // Then - Verify no history was saved
        assertThat(codeHistoryRepository.count()).isEqualTo(initialHistoryCount);
    }

    @Test
    @DisplayName("generateCode saves previous code to history when code exists")
    void generateCode_savesHistory_when_previousCodeExists() {
        // Given
        RawMaterial rawMaterial = createRawMaterial("Test Raw Material 3");
        Site referenceDataSite = Site.builder().code("SITE003").name("Test Site 3").build();
        Site savedSite = siteReferenceDataRepository.save(referenceDataSite);

        UUID rawmaterialId = rawMaterial.getId();
        RawmaterialSite entity = RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(savedSite.getId())
                .rawmaterialCode("TEMP-CODE-001").build();
        RawmaterialSite saved = siteRepository.save(entity);

        // When - Generate new code
        GeneratedCodeResponse response = service.generateCode(rawmaterialId, savedSite.getId());

        // Then - Verify history was saved
        var histories = codeHistoryRepository.findByRawmaterialIdOrderByCreatedDateDesc(rawmaterialId,
                org.springframework.data.domain.PageRequest.of(0, 10));
        assertThat(histories.getContent()).hasSize(1);

        RawMaterialCodeHistory history = histories.getContent().getFirst();
        assertThat(history.getRawmaterialId()).isEqualTo(rawmaterialId);
        assertThat(history.getSiteId()).isEqualTo(savedSite.getId()); // Should be the reference data site ID
        assertThat(history.getPreviousCode()).isEqualTo("TEMP-CODE-001");

        // Verify new code was generated
        assertThat(response.code()).matches("SAMP-\\d{4}");
    }

    @Test
    @DisplayName("generateCode does not save history when no previous code exists")
    void generateCode_doesNotSaveHistory_when_noPreviousCode() {
        // Given
        RawMaterial rawMaterial = createRawMaterial("Test Raw Material 4");
        Site referenceDataSite = Site.builder().code("SITE004").name("Test Site 4").build();
        Site savedSite = siteReferenceDataRepository.save(referenceDataSite);

        UUID rawmaterialId = rawMaterial.getId();
        RawmaterialSite entity =
                RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(savedSite.getId()).rawmaterialCode(null) // No
                                                                                                                       // previous
                                                                                                                       // code
                        .build();
        RawmaterialSite saved = siteRepository.save(entity);

        long initialHistoryCount = codeHistoryRepository.count();

        // When - Generate code for first time
        service.generateCode(rawmaterialId, savedSite.getId());

        // Then - Verify no history was saved
        assertThat(codeHistoryRepository.count()).isEqualTo(initialHistoryCount);
    }

    @Test
    @DisplayName("update can change code multiple times and each change is tracked")
    void update_tracksMultipleCodeChanges_when_updatedMultipleTimes() {
        // Given
        RawMaterial rawMaterial = createRawMaterial("Test Raw Material 5");
        Site referenceDataSite = Site.builder().code("SITE005").name("Test Site 5").build();
        Site savedSite = siteReferenceDataRepository.save(referenceDataSite);

        UUID rawmaterialId = rawMaterial.getId();
        RawmaterialSite entity = RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(savedSite.getId())
                .rawmaterialCode("CODE-001").build();
        RawmaterialSite saved = siteRepository.save(entity);

        // When - First update
        UpdateRawmaterialSiteRequest request1 = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("CODE-002"), null, Optional.empty(), Optional.empty(), Optional.empty());
        service.update(rawmaterialId, saved.getId(), request1);

        // When - Second update
        UpdateRawmaterialSiteRequest request2 = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("CODE-003"), null, Optional.empty(), Optional.empty(), Optional.empty());
        service.update(rawmaterialId, saved.getId(), request2);

        // Then - Verify both changes were tracked
        var histories = codeHistoryRepository.findByRawmaterialIdOrderByCreatedDateDesc(rawmaterialId,
                org.springframework.data.domain.PageRequest.of(0, 10));
        assertThat(histories.getContent()).hasSize(2);

        // Verify both updates were tracked (exact order depends on timing)
        var codes = histories.getContent().stream().map(RawMaterialCodeHistory::getPreviousCode).toList();
        assertThat(codes).containsExactlyInAnyOrder("CODE-001", "CODE-002");
    }

    // ========================================================================
    // MP-656 — the pricing rule must bite on writes only, and must not orphan history
    // ========================================================================

    @Test
    @DisplayName("reads return a legacy row that carries a price with no currency or unit")
    void reads_returnLegacyIncompleteRow_when_priceHasNoCurrencyOrUnit() {
        // Given - the exact row shape MP-656 promises to leave alone: a price predating the rule,
        // with neither a currency nor a unit. It is persisted directly, bypassing the service,
        // because no write path can create it any more.
        RawMaterial rawMaterial = createRawMaterial("Legacy Priced Raw Material");
        Site referenceDataSite = Site.builder().code("SITE006").name("Test Site 6").build();
        Site savedSite = siteReferenceDataRepository.save(referenceDataSite);

        UUID rawmaterialId = rawMaterial.getId();
        RawmaterialSite legacy = RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(savedSite.getId())
                .rawmaterialCode("LEGACY-001").pricePerUnit(new BigDecimal("10.0000")).currencyCode(null).unitId(null)
                .build();
        RawmaterialSite saved = siteRepository.save(legacy);

        // When & Then - getById must not validate
        var byId = service.getById(rawmaterialId, saved.getId());
        assertThat(byId.pricePerUnit()).isEqualByComparingTo(new BigDecimal("10.0000"));
        assertThat(byId.currencyCode()).isNull();
        assertThat(byId.unitId()).isNull();

        // When & Then - nor must the list read
        var all = service.getAllByRawmaterialId(rawmaterialId);
        assertThat(all).hasSize(1);
        assertThat(all.getFirst().pricePerUnit()).isEqualByComparingTo(new BigDecimal("10.0000"));
        assertThat(all.getFirst().currencyCode()).isNull();
        assertThat(all.getFirst().unitId()).isNull();
    }

    @Test
    @DisplayName("update rejected on the pricing rule writes no history row even when the code changed")
    void update_writesNoHistory_when_rejectedOnPricingRuleAfterCodeChange() {
        // Given - the code-history row is inserted BEFORE the pricing rule runs, so only the
        // service's transaction stops it becoming an orphan referring to a code change that
        // never happened.
        RawMaterial rawMaterial = createRawMaterial("Test Raw Material 7");
        Site referenceDataSite = Site.builder().code("SITE007").name("Test Site 7").build();
        Site savedSite = siteReferenceDataRepository.save(referenceDataSite);

        UUID rawmaterialId = rawMaterial.getId();
        RawmaterialSite entity = RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(savedSite.getId())
                .rawmaterialCode("CODE-KEEP").build();
        RawmaterialSite saved = siteRepository.save(entity);

        long initialHistoryCount = codeHistoryRepository.count();

        // When - change the code AND add a price with no currency or unit
        UpdateRawmaterialSiteRequest request =
                new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of("CODE-REJECTED"),
                        new BigDecimal("10.0000"), Optional.empty(), Optional.empty(), Optional.empty());

        assertThatThrownBy(() -> service.update(rawmaterialId, saved.getId(), request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exception.rawmaterial.site.price.requires.currency.and.unit");

        // Then - neither the history row nor the code change survived
        assertThat(codeHistoryRepository.count()).isEqualTo(initialHistoryCount);
        assertThat(siteRepository.findById(saved.getId())).get()
                .extracting(RawmaterialSite::getRawmaterialCode, RawmaterialSite::getPricePerUnit)
                .containsExactly("CODE-KEEP", null);
    }

    @Test
    @DisplayName("reads return a row whose currency has since been deactivated")
    void reads_returnRowWithDeactivatedCurrency_when_currencyIsNoLongerActive() {
        // Given - the active check binds on WRITE only. A row referencing a currency that was
        // active when it was saved and has since been deactivated must still load and display,
        // otherwise deactivating a currency would break every raw material that ever used it.
        RawMaterial rawMaterial = createRawMaterial("Deactivated Currency Raw Material");
        Site referenceDataSite = Site.builder().code("SITE008").name("Test Site 8").build();
        Site savedSite = siteReferenceDataRepository.save(referenceDataSite);
        currencyRepository.save(Currency.builder().code("ZWD").name("Zimbabwean Dollar").active(false).build());

        UUID rawmaterialId = rawMaterial.getId();
        RawmaterialSite priced = RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(savedSite.getId())
                .rawmaterialCode("LEGACY-002").pricePerUnit(new BigDecimal("25.0000")).currencyCode("ZWD").build();
        RawmaterialSite saved = siteRepository.save(priced);

        // When & Then - the single read carries the deactivated currency through untouched
        var byId = service.getById(rawmaterialId, saved.getId());
        assertThat(byId.currencyCode()).isEqualTo("ZWD");
        assertThat(byId.pricePerUnit()).isEqualByComparingTo(new BigDecimal("25.0000"));

        // When & Then - so does the list read
        var all = service.getAllByRawmaterialId(rawmaterialId);
        assertThat(all).hasSize(1);
        assertThat(all.getFirst().currencyCode()).isEqualTo("ZWD");
    }

    @Test
    @DisplayName("update rejects a PRICED write that re-states a currency which has since been deactivated")
    void update_throwsBusinessRuleException_when_pricedWriteRestatesDeactivatedCurrency() {
        // Given - the write-side counterpart of the read guarantee above: the row loads fine, but
        // saving it again WITH ITS PRICE and the same now-inactive currency must be refused with a
        // localized business rule rather than accepted silently. The price is what brings the
        // currency under the rule; see the unpriced arm below for the other half.
        RawMaterial rawMaterial = createRawMaterial("Deactivated Currency Raw Material 2");
        Site referenceDataSite = Site.builder().code("SITE009").name("Test Site 9").build();
        Site savedSite = siteReferenceDataRepository.save(referenceDataSite);
        currencyRepository.save(Currency.builder().code("ZWL").name("Zimbabwean Dollar 2").active(false).build());
        Unit kilogram = createUnit("KG9", "Kilogram 9", "WEIGHT");

        UUID rawmaterialId = rawMaterial.getId();
        RawmaterialSite priced = RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(savedSite.getId())
                .rawmaterialCode("LEGACY-003").pricePerUnit(new BigDecimal("25.0000")).unitId(kilogram.getId())
                .currencyCode("ZWL").build();
        RawmaterialSite saved = siteRepository.save(priced);

        // The write re-states price, unit and currency. The triplet rule is therefore satisfied
        // and the unit is a live WEIGHT unit, so the active check on the currency is the only
        // thing left that can reject this.
        UpdateRawmaterialSiteRequest request =
                new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of("LEGACY-003"), new BigDecimal("25.0000"),
                        Optional.of(kilogram.getId()), Optional.empty(), Optional.of("ZWL"));

        // When & Then - pinned on the key AND its parameter: the site, the currency and the unit
        // all throw exception.reference.data.inactive, and only the name says which one did.
        Throwable thrown = catchThrowable(() -> service.update(rawmaterialId, saved.getId(), request));
        assertThat(thrown).isInstanceOf(BusinessRuleException.class).hasMessage("exception.reference.data.inactive");
        assertThat(((BusinessRuleException) thrown).getParameters()).containsExactly("Zimbabwean Dollar 2");

        // Then - and nothing was written
        assertThat(siteRepository.findById(saved.getId())).get().extracting(RawmaterialSite::getRawmaterialCode)
                .isEqualTo("LEGACY-003");
    }

    @Test
    @DisplayName("update saves an UNPRICED row whose currency has since been deactivated")
    void update_savesRow_when_unpricedRowStoresDeactivatedCurrency() {
        // Given - the decision this round implements. A currency qualifies a price and means
        // nothing beside one, so an unpriced row carrying a since-deactivated currency must stay
        // editable. It has to: neither the currency nor the unit is clearable through
        // UpdateRawmaterialSiteRequest, so an ungated active check would refuse every later save
        // of this row - down to renaming its RM code - with no repair reachable from the UI.
        RawMaterial rawMaterial = createRawMaterial("Unpriced Deactivated Currency Raw Material");
        Site savedSite = siteReferenceDataRepository.save(Site.builder().code("SITE018").name("Test Site 18").build());
        currencyRepository.save(Currency.builder().code("ZWA").name("Zimbabwean Dollar 3").active(false).build());

        UUID rawmaterialId = rawMaterial.getId();
        RawmaterialSite unpriced = RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(savedSite.getId())
                .rawmaterialCode("STALE-001").currencyCode("ZWA").build();
        RawmaterialSite saved = siteRepository.save(unpriced);

        // When - a plain rename, mentioning neither the price nor the currency
        var response = service.update(rawmaterialId, saved.getId(), new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("STALE-001-B"), null, Optional.empty(), Optional.empty(), Optional.empty()));

        // Then - the write landed and the stale currency is still on the row, untouched
        assertThat(response.rawmaterialCode()).isEqualTo("STALE-001-B");
        assertThat(response.currencyCode()).isEqualTo("ZWA");
        assertThat(response.pricePerUnit()).isNull();
        assertThat(siteRepository.findById(saved.getId())).get()
                .extracting(RawmaterialSite::getRawmaterialCode, RawmaterialSite::getCurrencyCode)
                .containsExactly("STALE-001-B", "ZWA");
    }

    @Test
    @DisplayName("update saves an UNPRICED row whose unit has since been deactivated")
    void update_savesRow_when_unpricedRowStoresDeactivatedUnit() {
        // Given - the same gate for the unit, against real unit and unit_type rows. The unit is a
        // WEIGHT unit, so the weight/volume rule has nothing to say about it and the active check
        // is the only thing that could refuse this write.
        RawMaterial rawMaterial = createRawMaterial("Unpriced Deactivated Unit Raw Material");
        Site savedSite = siteReferenceDataRepository.save(Site.builder().code("SITE019").name("Test Site 19").build());
        UnitType weight = unitTypeRepository.findByCode("WEIGHT").orElseGet(
                () -> unitTypeRepository.save(UnitType.builder().code("WEIGHT").name("WEIGHT").active(true).build()));
        Unit retired = unitRepository.save(Unit.builder().code("KG19").name("Retired Kilogram").unitType(weight)
                .active(false).isDefault(false).build());

        UUID rawmaterialId = rawMaterial.getId();
        RawmaterialSite unpriced = RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(savedSite.getId())
                .rawmaterialCode("STALE-002").unitId(retired.getId()).build();
        RawmaterialSite saved = siteRepository.save(unpriced);

        // When
        var response = service.update(rawmaterialId, saved.getId(), new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("STALE-002-B"), null, Optional.empty(), Optional.empty(), Optional.empty()));

        // Then
        assertThat(response.rawmaterialCode()).isEqualTo("STALE-002-B");
        assertThat(response.unitId()).isEqualTo(retired.getId());
        assertThat(response.pricePerUnit()).isNull();
    }

    @Test
    @DisplayName("update repairs a priced row whose currency was deactivated, by clearing the price")
    void update_repairsPricedRow_when_deactivatedCurrencyRowClearsItsPrice() {
        // Given - the repair path the forcing function has to leave open. The stored row is priced
        // in a currency that has since been retired, so re-saving it as-is is refused (see the
        // priced arm above); dropping the price takes it out of the rule's scope and must succeed.
        RawMaterial rawMaterial = createRawMaterial("Repairable Deactivated Currency Raw Material");
        Site savedSite = siteReferenceDataRepository.save(Site.builder().code("SITE020").name("Test Site 20").build());
        currencyRepository.save(Currency.builder().code("ZWB").name("Zimbabwean Dollar 4").active(false).build());
        Unit kilogram = createUnit("KG20", "Kilogram 20", "WEIGHT");

        UUID rawmaterialId = rawMaterial.getId();
        RawmaterialSite priced = RawmaterialSite.builder().rawmaterialId(rawmaterialId).siteId(savedSite.getId())
                .rawmaterialCode("REPAIR-001").pricePerUnit(new BigDecimal("25.0000")).unitId(kilogram.getId())
                .currencyCode("ZWB").build();
        RawmaterialSite saved = siteRepository.save(priced);

        // When - pricePerUnit alone has replacement semantics, so omitting it clears the column
        var response = service.update(rawmaterialId, saved.getId(), new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("REPAIR-001"), null, Optional.empty(), Optional.empty(), Optional.empty()));

        // Then - the price is gone and the row is out of the rule's scope
        assertThat(response.pricePerUnit()).isNull();
        assertThat(response.currencyCode()).isEqualTo("ZWB");
        assertThat(siteRepository.findById(saved.getId())).get().extracting(RawmaterialSite::getPricePerUnit).isNull();
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when the association belongs to another raw material")
    void update_throwsNotFound_when_associationBelongsToAnotherRawMaterial() {
        // Given - two raw materials, one association. The nested URL must not let the wrong parent
        // address it: before the ownership check, any raw material ID mutated the same row.
        RawMaterial owner = createRawMaterial("Owning Raw Material");
        RawMaterial stranger = createRawMaterial("Unrelated Raw Material");
        Site referenceDataSite = Site.builder().code("SITE010").name("Test Site 10").build();
        Site savedSite = siteReferenceDataRepository.save(referenceDataSite);

        RawmaterialSite entity = RawmaterialSite.builder().rawmaterialId(owner.getId()).siteId(savedSite.getId())
                .rawmaterialCode("OWNED-001").build();
        RawmaterialSite saved = siteRepository.save(entity);

        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("HIJACKED-001"), null, Optional.empty(), Optional.empty(), Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(stranger.getId(), saved.getId(), request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.rawmaterial.site.not.found.by.id");

        // Then - and the row is untouched
        assertThat(siteRepository.findById(saved.getId())).get().extracting(RawmaterialSite::getRawmaterialCode)
                .isEqualTo("OWNED-001");
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when the association belongs to another raw material")
    void delete_throwsNotFound_when_associationBelongsToAnotherRawMaterial() {
        // Given
        RawMaterial owner = createRawMaterial("Owning Raw Material 2");
        RawMaterial stranger = createRawMaterial("Unrelated Raw Material 2");
        Site referenceDataSite = Site.builder().code("SITE011").name("Test Site 11").build();
        Site savedSite = siteReferenceDataRepository.save(referenceDataSite);

        RawmaterialSite entity = RawmaterialSite.builder().rawmaterialId(owner.getId()).siteId(savedSite.getId())
                .rawmaterialCode("OWNED-002").build();
        RawmaterialSite saved = siteRepository.save(entity);

        // When & Then
        assertThatThrownBy(() -> service.delete(stranger.getId(), saved.getId()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.rawmaterial.site.not.found.by.id");

        // Then - the association survives
        assertThat(siteRepository.findById(saved.getId())).isPresent();
    }

    @Test
    @DisplayName("getById throws ResourceNotFoundException when the association belongs to another raw material")
    void getById_throwsNotFound_when_associationBelongsToAnotherRawMaterial() {
        // Given - the read was the one verb left out of the ownership sweep, so the nested URL's
        // parent was decoration on GET while it was load-bearing on PUT and DELETE.
        RawMaterial owner = createRawMaterial("Owning Raw Material 3");
        RawMaterial stranger = createRawMaterial("Unrelated Raw Material 3");
        Site referenceDataSite = Site.builder().code("SITE012").name("Test Site 12").build();
        Site savedSite = siteReferenceDataRepository.save(referenceDataSite);

        RawmaterialSite entity = RawmaterialSite.builder().rawmaterialId(owner.getId()).siteId(savedSite.getId())
                .rawmaterialCode("OWNED-003").build();
        RawmaterialSite saved = siteRepository.save(entity);

        // When & Then
        assertThatThrownBy(() -> service.getById(stranger.getId(), saved.getId()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.rawmaterial.site.not.found.by.id");

        // Then - the owner still reaches it
        assertThat(service.getById(owner.getId(), saved.getId()).rawmaterialCode()).isEqualTo("OWNED-003");
    }

    // ========================================================================
    // MP-656 PO follow-up — a Standard Price may only use a unit of weight or volume
    // ========================================================================

    @Test
    @DisplayName("update rejects a price expressed in a unit that is neither weight nor volume")
    void update_throwsBusinessRuleException_when_pricedUnitIsNotWeightOrVolume() {
        // Given - real unit and unit_type rows, so the rule is exercised against the FK it reads
        // rather than against a fabricated entity.
        RawMaterial rawMaterial = createRawMaterial("Length Priced Raw Material");
        Site savedSite = siteReferenceDataRepository.save(Site.builder().code("SITE013").name("Test Site 13").build());
        currencyRepository.save(Currency.builder().code("GBP").name("Pound Sterling").active(true).build());
        Unit metre = createUnit("M", "Metre", "LENGTH");

        RawmaterialSite entity = RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(savedSite.getId())
                .rawmaterialCode("LEN-001").build();
        RawmaterialSite saved = siteRepository.save(entity);

        UpdateRawmaterialSiteRequest request =
                new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of("LEN-001"), new BigDecimal("9.0000"),
                        Optional.of(metre.getId()), Optional.empty(), Optional.of("GBP"));

        // When & Then - the currency and the unit are both present, so the triplet rule is
        // satisfied and only the unit-type rule can be what rejects this.
        assertThatThrownBy(() -> service.update(rawMaterial.getId(), saved.getId(), request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exception.rawmaterial.site.price.unit.type.not.allowed");
    }

    @Test
    @DisplayName("update repairs a legacy row priced in a disallowed unit, by clearing the price and by switching unit")
    void update_repairsLegacyRow_when_pricedInDisallowedUnit() {
        // Given - the row the rule must not strand: a price in metres, written before the rule
        // existed. Both documented repairs have to succeed against a real database.
        RawMaterial rawMaterial = createRawMaterial("Legacy Length Priced Raw Material");
        Site savedSite = siteReferenceDataRepository.save(Site.builder().code("SITE014").name("Test Site 14").build());
        currencyRepository.save(Currency.builder().code("CHF").name("Swiss Franc").active(true).build());
        Unit metre = createUnit("M2", "Metre 2", "LENGTH");
        Unit kilogram = createUnit("KG2", "Kilogram 2", "WEIGHT");

        RawmaterialSite legacy = RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(savedSite.getId())
                .rawmaterialCode("LEGACY-004").pricePerUnit(new BigDecimal("12.0000")).unitId(metre.getId())
                .currencyCode("CHF").build();
        RawmaterialSite saved = siteRepository.save(legacy);

        // When - repair 1: clear the price, renaming the code in the same request
        var cleared =
                service.update(rawMaterial.getId(), saved.getId(), new UpdateRawmaterialSiteRequest(Optional.empty(),
                        Optional.of("LEGACY-004-B"), null, Optional.empty(), Optional.empty(), Optional.empty()));

        // Then - the write landed and the disallowed unit is still there, now unpriced
        assertThat(cleared.pricePerUnit()).isNull();
        assertThat(cleared.rawmaterialCode()).isEqualTo("LEGACY-004-B");
        assertThat(cleared.unitId()).isEqualTo(metre.getId());

        // When - repair 2: put the price back against a unit of weight
        var repriced = service.update(rawMaterial.getId(), saved.getId(),
                new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of("LEGACY-004-B"),
                        new BigDecimal("12.0000"), Optional.of(kilogram.getId()), Optional.empty(),
                        Optional.of("CHF")));

        // Then
        assertThat(repriced.pricePerUnit()).isEqualByComparingTo(new BigDecimal("12.0000"));
        assertThat(repriced.unitId()).isEqualTo(kilogram.getId());
        assertThat(repriced.unitCode()).isEqualTo("KG2");
    }

    @Test
    @DisplayName("update returns the newly resolved currency and unit names, not the previous ones")
    void update_returnsFreshResolvedNames_when_currencyAndUnitChange() {
        // Given - currency and unit are insertable=false/updatable=false mirrors, so Hibernate
        // does not refresh them when the id columns change: the 200 body used to carry the old
        // currency's name and no unit name at all. Only a real persistence context shows that.
        RawMaterial rawMaterial = createRawMaterial("Resolved Names Raw Material");
        Site savedSite = siteReferenceDataRepository.save(Site.builder().code("SITE015").name("Test Site 15").build());
        currencyRepository.save(Currency.builder().code("SEK").name("Swedish Krona").active(true).build());
        currencyRepository.save(Currency.builder().code("NOK").name("Norwegian Krone").active(true).build());
        Unit gram = createUnit("G3", "Gram 3", "WEIGHT");
        Unit litre = createUnit("L3", "Litre 3", "VOLUME");

        RawmaterialSite entity = RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(savedSite.getId())
                .rawmaterialCode("FRESH-001").pricePerUnit(new BigDecimal("1.0000")).unitId(gram.getId())
                .currencyCode("SEK").build();
        RawmaterialSite saved = siteRepository.save(entity);

        // When - swap both references in one write
        var response = service.update(rawMaterial.getId(), saved.getId(),
                new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of("FRESH-001"), new BigDecimal("2.0000"),
                        Optional.of(litre.getId()), Optional.empty(), Optional.of("NOK")));

        // Then - names belong to the ids just written
        assertThat(response.currencyCode()).isEqualTo("NOK");
        assertThat(response.currencyName()).isEqualTo("Norwegian Krone");
        assertThat(response.unitId()).isEqualTo(litre.getId());
        assertThat(response.unitCode()).isEqualTo("L3");
        assertThat(response.unitName()).isEqualTo("Litre 3");
    }

    @Test
    @DisplayName("update rejects an unknown supplier company with a 404 instead of a foreign-key failure")
    void update_throwsNotFound_when_supplierCompanyIsUnknown() {
        // Given - supplierCompanyId was the one FK the hardening sweep missed: an unknown ID
        // reached fk_rawmaterial_site_supplier_company and surfaced as an opaque 500.
        RawMaterial rawMaterial = createRawMaterial("Unknown Supplier Raw Material");
        Site savedSite = siteReferenceDataRepository.save(Site.builder().code("SITE016").name("Test Site 16").build());

        RawmaterialSite entity = RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(savedSite.getId())
                .rawmaterialCode("SUP-001").build();
        RawmaterialSite saved = siteRepository.save(entity);

        UpdateRawmaterialSiteRequest request =
                new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(), null, Optional.empty(),
                        Optional.of(UUID.fromString("00000000-0000-0000-0000-000000000000")), Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(rawMaterial.getId(), saved.getId(), request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.company.not.found.by.id");
    }

    @Test
    @DisplayName("update rejects a blank currency code with a 404 instead of a foreign-key failure")
    void update_throwsNotFound_when_currencyCodeIsBlankAndNoPriceIsSet() {
        // Given - a blank code with no price skipped every guard and was written into
        // currency_code varchar(3), where the FK turned it into an opaque 500.
        RawMaterial rawMaterial = createRawMaterial("Blank Currency Raw Material");
        Site savedSite = siteReferenceDataRepository.save(Site.builder().code("SITE017").name("Test Site 17").build());

        RawmaterialSite entity = RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(savedSite.getId())
                .rawmaterialCode("BLANK-001").build();
        RawmaterialSite saved = siteRepository.save(entity);

        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(),
                null, Optional.empty(), Optional.empty(), Optional.of(""));

        // When & Then
        assertThatThrownBy(() -> service.update(rawMaterial.getId(), saved.getId(), request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.currency.not.found.by.code");
    }
}
