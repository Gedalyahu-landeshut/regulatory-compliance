package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateRawmaterialSiteRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateRawmaterialSiteRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.RawMaterialCodeHistoryRepository;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.CodeGenerationSettingRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CurrencyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for RawmaterialSiteService.
 *
 * <p>
 * Tests CRUD operations with proper exception handling for not found scenarios.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RawmaterialSiteService Unit Tests")
class RawmaterialSiteServiceTest {

    @Mock
    private RawmaterialSiteRepository repository;

    @Mock
    private SiteReferenceDataRepository siteRepository;

    @Mock
    private CodeGenerationSettingRepository codeGenerationSettingRepository;

    @Mock
    private RawMaterialCodeHistoryRepository codeHistoryRepository;

    @Mock
    private CurrencyRepository currencyRepository;

    @Mock
    private UnitRepository unitRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private RawmaterialSiteService service;

    private UUID testId;
    private UUID testRawmaterialId;
    private UUID testSiteId;
    private String testRawmaterialCode;
    private RawmaterialSite testEntity;
    private Site testSite;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testRawmaterialId = UUID.randomUUID();
        testSiteId = UUID.randomUUID();
        testRawmaterialCode = "RM001";

        // Create mock Site entity
        testSite = Site.builder().id(testSiteId).code("SITE001").name("Test Site").build();

        testEntity = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId).siteId(testSiteId)
                .rawmaterialCode(testRawmaterialCode).site(testSite).build();
    }

    /**
     * Builds a currency reference row. The service loads it on every write that carries a currency code.
     *
     * @param code the ISO 4217 code
     * @param active the active flag
     * @return the currency
     */
    private Currency currency(String code, boolean active) {
        return currency(code, "Euro", active);
    }

    /**
     * Builds a currency reference row with an explicit display name.
     *
     * <p>
     * The name is the single parameter {@code exception.reference.data.inactive} carries, and that key is shared by the
     * site, the currency and the unit. A test that asserts only the key cannot tell which of the three refused the
     * write; asserting the name alongside it can.
     *
     * @param code the ISO 4217 code
     * @param name the display name
     * @param active the active flag
     * @return the currency
     */
    private Currency currency(String code, String name, boolean active) {
        return Currency.builder().code(code).name(name).active(active).build();
    }

    /**
     * Builds a unit reference row of a type a standard price may use. The service loads it on every write that carries
     * a unit ID.
     *
     * @param id the unit ID
     * @param active the active flag
     * @return the unit, typed WEIGHT
     */
    private Unit unit(UUID id, boolean active) {
        return unitOfType(id, active, "KG", "Kilogram", "WEIGHT");
    }

    /**
     * Builds a unit reference row of an arbitrary {@code unit_type}.
     *
     * <p>
     * The unit type is what the MP-656 PO follow-up keys off, so a fixture that omitted it could never distinguish an
     * accepted price unit from a rejected one.
     *
     * @param id the unit ID
     * @param active the active flag
     * @param code the unit code
     * @param name the unit name
     * @param unitTypeCode the {@code unit_type.code} the unit belongs to
     * @return the unit
     */
    private Unit unitOfType(UUID id, boolean active, String code, String name, String unitTypeCode) {
        UnitType unitType = UnitType.builder().id(UUID.randomUUID()).code(unitTypeCode).name(unitTypeCode).build();
        return Unit.builder().id(id).code(code).name(name).unitType(unitType).active(active).build();
    }

    /**
     * Asserts that a thrown error is the inactive-reference-data rule refusing the named row.
     *
     * <p>
     * {@code exception.reference.data.inactive} is thrown for the site, the currency and the unit alike, so the key on
     * its own does not identify which check fired. The name is the key's only parameter and does identify it, which is
     * what stops these tests passing for the wrong reason.
     *
     * @param thrown the error the service threw
     * @param referenceDataName the display name the rule must have named
     */
    private void assertInactiveReferenceData(Throwable thrown, String referenceDataName) {
        assertThat(thrown).isInstanceOf(BusinessRuleException.class).hasMessage("exception.reference.data.inactive");
        assertThat(((BusinessRuleException) thrown).getParameters()).containsExactly(referenceDataName);
    }

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns RawmaterialSiteResponse when association is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        BigDecimal pricePerUnit = new BigDecimal("10.5000");
        UUID unitId = UUID.randomUUID();
        // MP-656: a price must be accompanied by a unit AND a currency, so the happy-path
        // fixture carries all three.
        CreateRawmaterialSiteRequest request =
                new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode, pricePerUnit, unitId, null, "EUR");
        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(testSite));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unit(unitId, true)));
        when(repository.save(any(RawmaterialSite.class))).thenReturn(testEntity);

        // When
        RawmaterialSiteResponse result = service.create(request, testRawmaterialId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.rawmaterialId()).isEqualTo(testRawmaterialId);
        assertThat(result.siteId()).isEqualTo(testSiteId);
        assertThat(result.rawmaterialCode()).isEqualTo(testRawmaterialCode);
        verify(siteRepository).findById(testSiteId);
        verify(repository).save(any(RawmaterialSite.class));
    }

    // ==================== Get By ID Tests ====================

    @Test
    @DisplayName("getById returns RawmaterialSiteResponse when association exists")
    void getById_returnsResponse_when_associationExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        RawmaterialSiteResponse result = service.getById(testRawmaterialId, testId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(testId);
        assertThat(result.rawmaterialId()).isEqualTo(testRawmaterialId);
        assertThat(result.siteId()).isEqualTo(testSiteId);
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("getById throws ResourceNotFoundException when association not found")
    void getById_throwsNotFoundException_when_associationNotFound() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getById(testRawmaterialId, testId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("getById throws ResourceNotFoundException when the association belongs to another raw material")
    void getById_throwsNotFoundException_when_associationBelongsToAnotherRawMaterial() {
        // Given - the read was left out of the ownership sweep that covered PUT and DELETE, so
        // GET /v1/raw-materials/{anyRmId}/sites/{assocId} returned another raw material's row.
        UUID otherRawmaterialId = UUID.randomUUID();
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When & Then
        assertThatThrownBy(() -> service.getById(otherRawmaterialId, testId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.rawmaterial.site.not.found.by.id");
    }

    // ==================== Get All Tests ====================

    @Test
    @DisplayName("getAll returns Page of RawmaterialSiteResponse when associations exist")
    void getAll_returnsPage_when_associationsExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<RawmaterialSite> page = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        // When
        Page<RawmaterialSiteResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("getAll returns empty Page when no associations exist")
    void getAll_returnsEmptyPage_when_noAssociationsExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<RawmaterialSite> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(emptyPage);

        // When
        Page<RawmaterialSiteResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getContent()).isEmpty();
        verify(repository).findAll(pageable);
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns RawmaterialSiteResponse when association is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        UUID newSiteId = UUID.randomUUID();
        String newRawmaterialCode = "RM002";
        BigDecimal newPrice = new BigDecimal("12.7500");
        UUID newUnitId = UUID.randomUUID();
        // MP-656: the merged entity must carry a currency alongside the new price and unit.
        UpdateRawmaterialSiteRequest request =
                new UpdateRawmaterialSiteRequest(Optional.of(newSiteId), Optional.of(newRawmaterialCode), newPrice,
                        Optional.of(newUnitId), Optional.empty(), Optional.of("EUR"));

        Site newSite = Site.builder().id(newSiteId).code("SITE002").name("Updated Site").build();
        RawmaterialSite updatedEntity = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(newSiteId).rawmaterialCode(newRawmaterialCode).site(newSite).build();

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(siteRepository.findById(newSiteId)).thenReturn(Optional.of(newSite));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(newUnitId)).thenReturn(Optional.of(unit(newUnitId, true)));
        when(repository.save(any(RawmaterialSite.class))).thenReturn(updatedEntity);

        // When
        RawmaterialSiteResponse result = service.update(testRawmaterialId, testId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.siteId()).isEqualTo(newSiteId);
        assertThat(result.rawmaterialCode()).isEqualTo(newRawmaterialCode);
        verify(repository).findById(testId);
        verify(repository).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when association not found")
    void update_throwsNotFoundException_when_associationNotFound() {
        // Given
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.of(UUID.randomUUID()),
                Optional.empty(), null, Optional.empty(), Optional.empty(), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testRawmaterialId, testId, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
        verify(repository, never()).save(any());
    }

    // ==================== Get All By RawmaterialId Tests ====================

    @Test
    @DisplayName("getAllByRawmaterialId returns list of RawmaterialSiteResponse when associations exist")
    void getAllByRawmaterialId_returnsList_when_associationsExist() {
        // Given
        when(repository.findAllByRawmaterialId(testRawmaterialId)).thenReturn(List.of(testEntity));

        // When
        List<RawmaterialSiteResponse> result = service.getAllByRawmaterialId(testRawmaterialId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().rawmaterialId()).isEqualTo(testRawmaterialId);
        verify(repository).findAllByRawmaterialId(testRawmaterialId);
    }

    @Test
    @DisplayName("getAllByRawmaterialId returns empty list when no associations exist")
    void getAllByRawmaterialId_returnsEmptyList_when_noAssociationsExist() {
        // Given
        when(repository.findAllByRawmaterialId(testRawmaterialId)).thenReturn(List.of());

        // When
        List<RawmaterialSiteResponse> result = service.getAllByRawmaterialId(testRawmaterialId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verify(repository).findAllByRawmaterialId(testRawmaterialId);
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("delete succeeds when association exists")
    void delete_succeeds_when_associationExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        service.delete(testRawmaterialId, testId);

        // Then
        verify(repository).findById(testId);
        verify(repository).delete(testEntity);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when association not found")
    void delete_throwsNotFoundException_when_associationNotFound() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.delete(testRawmaterialId, testId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
        verify(repository, never()).delete(any(RawmaterialSite.class));
    }

    // ========================================================================
    // MP-656 — Currency and Price Unit are mandatory when a Standard Price is set
    // ========================================================================

    @Test
    @DisplayName("create throws BusinessRuleException when a price is set without a currency")
    void createRejectsPriceWithoutCurrency() {
        UUID unitId = UUID.randomUUID();
        CreateRawmaterialSiteRequest request = new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode,
                new BigDecimal("10.0000"), unitId, null, null);

        Site site = Site.builder().id(testSiteId).active(true).build();

        when(repository.existsByRawmaterialIdAndSiteId(testRawmaterialId, testSiteId)).thenReturn(false);
        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(site));

        assertThatThrownBy(() -> service.create(request, testRawmaterialId)).isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exception.rawmaterial.site.price.requires.currency.and.unit");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("create throws BusinessRuleException when a price is set without a unit")
    void createRejectsPriceWithoutUnit() {
        CreateRawmaterialSiteRequest request = new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode,
                new BigDecimal("10.0000"), null, null, "EUR");

        Site site = Site.builder().id(testSiteId).active(true).build();

        when(repository.existsByRawmaterialIdAndSiteId(testRawmaterialId, testSiteId)).thenReturn(false);
        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(site));

        assertThatThrownBy(() -> service.create(request, testRawmaterialId)).isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exception.rawmaterial.site.price.requires.currency.and.unit");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("create accepts a row with no price even when currency and unit are absent")
    void createAcceptsRowWithoutPrice() {
        CreateRawmaterialSiteRequest request =
                new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode, null, null, null, null);

        Site site = Site.builder().id(testSiteId).active(true).build();

        RawmaterialSite saved = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId).siteId(testSiteId)
                .rawmaterialCode(testRawmaterialCode).build();

        when(repository.existsByRawmaterialIdAndSiteId(testRawmaterialId, testSiteId)).thenReturn(false);
        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(site));
        when(repository.save(any(RawmaterialSite.class))).thenReturn(saved);

        RawmaterialSiteResponse result = service.create(request, testRawmaterialId);

        assertThat(result).isNotNull();
        verify(repository).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update rejects a partial request that adds a price to a legacy row with no currency or unit")
    void updateRejectsPriceAddedToIncompleteLegacyRow() {
        // The forcing function: the row already exists with nothing but a code. A PATCH carrying
        // ONLY pricePerUnit is blind at the DTO level — the rule must see the MERGED entity.
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).build();

        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(),
                new BigDecimal("10.0000"), Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.update(testRawmaterialId, testId, request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exception.rawmaterial.site.price.requires.currency.and.unit");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("create throws BusinessRuleException when a price is set with a blank currency code")
    void create_throwsBusinessRuleException_when_priceSetWithBlankCurrency() {
        // Given - currencyCode is a 3-character FK onto currency.code. A blank string is not a
        // currency; without this guard it reaches the database and surfaces as an opaque 500.
        UUID unitId = UUID.randomUUID();
        CreateRawmaterialSiteRequest request = new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode,
                new BigDecimal("10.0000"), unitId, null, "   ");

        Site site = Site.builder().id(testSiteId).active(true).build();

        when(repository.existsByRawmaterialIdAndSiteId(testRawmaterialId, testSiteId)).thenReturn(false);
        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(site));

        // When & Then
        assertThatThrownBy(() -> service.create(request, testRawmaterialId)).isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exception.rawmaterial.site.price.requires.currency.and.unit");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("create accepts a currency and unit with no price, proving the guard keys off the price alone")
    void create_savesRow_when_currencyAndUnitSetWithoutPrice() {
        // Given - the sentinel case for the guard's shape. An all-null fixture cannot tell
        // "no price so skip" apart from "nothing set so skip"; this row has two of the three
        // fields populated and must still be accepted, because the rule is conditional on the PRICE.
        UUID unitId = UUID.randomUUID();
        CreateRawmaterialSiteRequest request =
                new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode, null, unitId, null, "EUR");

        Site site = Site.builder().id(testSiteId).active(true).build();

        RawmaterialSite saved = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId).siteId(testSiteId)
                .rawmaterialCode(testRawmaterialCode).unitId(unitId).currencyCode("EUR").build();

        when(repository.existsByRawmaterialIdAndSiteId(testRawmaterialId, testSiteId)).thenReturn(false);
        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(site));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unit(unitId, true)));
        when(repository.save(any(RawmaterialSite.class))).thenReturn(saved);

        // When
        RawmaterialSiteResponse result = service.create(request, testRawmaterialId);

        // Then
        assertThat(result).isNotNull();
        verify(repository).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update accepts a new price on a complete row when currency and unit are sent back")
    void update_savesRow_when_priceChangedOnCompleteRow() {
        // Given - MP-656's primary flow: an already-complete row gets a new price. A rule
        // reimplemented on the DTO instead of the merged entity would still pass the rejection
        // tests above while breaking this one.
        UUID unitId = UUID.randomUUID();
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).pricePerUnit(new BigDecimal("10.0000"))
                .unitId(unitId).currencyCode("EUR").build();

        BigDecimal newPrice = new BigDecimal("12.5000");
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(),
                newPrice, Optional.of(unitId), Optional.empty(), Optional.of("EUR"));

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unit(unitId, true)));
        when(repository.save(any(RawmaterialSite.class))).thenReturn(existing);

        // When
        RawmaterialSiteResponse result = service.update(testRawmaterialId, testId, request);

        // Then
        assertThat(result).isNotNull();
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPricePerUnit()).isEqualByComparingTo(newPrice);
        assertThat(captor.getValue().getCurrencyCode()).isEqualTo("EUR");
        assertThat(captor.getValue().getUnitId()).isEqualTo(unitId);
    }

    @Test
    @DisplayName("update clears the price on a legacy row that has a price but no currency or unit")
    void update_clearsPrice_when_legacyIncompleteRowIsEmptied() {
        // Given - the row MP-656 must not dead-end on: price with no currency and no unit.
        // Emptying the price box is the user's only lawful escape, so it has to succeed AND
        // actually null the column.
        RawmaterialSite existing =
                RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId).siteId(testSiteId)
                        .rawmaterialCode(testRawmaterialCode).pricePerUnit(new BigDecimal("10.0000")).build();

        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of(testRawmaterialCode), null, Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(repository.save(any(RawmaterialSite.class))).thenReturn(existing);

        // When
        service.update(testRawmaterialId, testId, request);

        // Then
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPricePerUnit()).isNull();
    }

    @Test
    @DisplayName("update clears the price on a complete row while keeping its currency and unit")
    void update_clearsPrice_when_priceRemovedFromCompleteRow() {
        // Given - the silent-failed-write arm: a complete row whose price the user deletes. The
        // save must land as a real clear, not be discarded and reported as success.
        UUID unitId = UUID.randomUUID();
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).pricePerUnit(new BigDecimal("10.0000"))
                .unitId(unitId).currencyCode("EUR").build();

        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of(testRawmaterialCode), null, Optional.of(unitId), Optional.empty(), Optional.of("EUR"));

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unit(unitId, true)));
        when(repository.save(any(RawmaterialSite.class))).thenReturn(existing);

        // When
        service.update(testRawmaterialId, testId, request);

        // Then
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPricePerUnit()).isNull();
        assertThat(captor.getValue().getCurrencyCode()).isEqualTo("EUR");
        assertThat(captor.getValue().getUnitId()).isEqualTo(unitId);
    }

    @Test
    @DisplayName("update keeps the stored currency and unit when they are omitted from the request")
    void update_keepsCurrencyAndUnit_when_omittedFromRequest() {
        // Given - only pricePerUnit is a replacement. The currency and the unit stay on the house
        // partial-update contract, so omitting them leaves the stored values alone; widening them
        // would mean any partial body silently wiped a row's unit and currency. Asserted here so
        // the contract cannot drift back to replacement semantics unnoticed.
        UUID unitId = UUID.randomUUID();
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).pricePerUnit(new BigDecimal("10.0000"))
                .unitId(unitId).currencyCode("EUR").build();

        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of(testRawmaterialCode), null, Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unit(unitId, true)));
        when(repository.save(any(RawmaterialSite.class))).thenReturn(existing);

        // When
        service.update(testRawmaterialId, testId, request);

        // Then - the price is cleared (replacement) while the pair it qualified survives
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPricePerUnit()).isNull();
        assertThat(captor.getValue().getCurrencyCode()).isEqualTo("EUR");
        assertThat(captor.getValue().getUnitId()).isEqualTo(unitId);
    }

    @Test
    @DisplayName("update sets the unit and currency when the request carries them")
    void update_setsCurrencyAndUnit_when_presentInRequest() {
        // Given - the other arm of the partial-update contract: present means set. Without this
        // the test above would also pass on a mapper that ignored the two components entirely.
        UUID newUnitId = UUID.randomUUID();
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).build();

        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(),
                new BigDecimal("7.5000"), Optional.of(newUnitId), Optional.empty(), Optional.of("USD"));

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(currencyRepository.findById("USD")).thenReturn(Optional.of(currency("USD", true)));
        when(unitRepository.findById(newUnitId)).thenReturn(Optional.of(unit(newUnitId, true)));
        when(repository.save(any(RawmaterialSite.class))).thenReturn(existing);

        // When
        service.update(testRawmaterialId, testId, request);

        // Then
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPricePerUnit()).isEqualByComparingTo(new BigDecimal("7.5000"));
        assertThat(captor.getValue().getCurrencyCode()).isEqualTo("USD");
        assertThat(captor.getValue().getUnitId()).isEqualTo(newUnitId);
    }

    // ========================================================================
    // A PRICED row's currency and unit must be active on write, not merely greyed out client-side.
    // An UNPRICED row's must not be checked at all — a currency and a unit qualify a price, so a
    // stale reference beside no price harms nothing, and checking it would lock the row forever
    // (neither component is clearable through UpdateRawmaterialSiteRequest).
    // ========================================================================

    @Test
    @DisplayName("create throws BusinessRuleException when a priced row names an inactive currency")
    void create_throwsBusinessRuleException_when_pricedRowCurrencyIsInactive() {
        // Given - the client hides deactivated currencies in its dropdown; nothing stopped a
        // request that names one anyway from persisting it. The price is load-bearing: it is what
        // brings the currency under the rule at all.
        UUID unitId = UUID.randomUUID();
        CreateRawmaterialSiteRequest request = new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode,
                new BigDecimal("10.0000"), unitId, null, "EUR");

        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(testSite));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", "Euro", false)));

        // When & Then - the name pins it to the currency; the site and the unit throw the same key
        assertInactiveReferenceData(catchThrowable(() -> service.create(request, testRawmaterialId)), "Euro");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("create throws BusinessRuleException when a priced row names an inactive unit")
    void create_throwsBusinessRuleException_when_pricedRowUnitIsInactive() {
        // Given
        UUID unitId = UUID.randomUUID();
        CreateRawmaterialSiteRequest request = new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode,
                new BigDecimal("10.0000"), unitId, null, "EUR");

        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(testSite));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unit(unitId, false)));

        // When & Then - "Kilogram" proves the unit refused it, not the active currency or site
        assertInactiveReferenceData(catchThrowable(() -> service.create(request, testRawmaterialId)), "Kilogram");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("create saves the row when an unpriced row names an inactive currency")
    void create_savesRow_when_unpricedRowNamesInactiveCurrency() {
        // Given - the create-side consequence of gating the check on price, asserted rather than
        // left to be discovered. The gate is stated on the rule's subject, not on the write path,
        // so create and update agree: with no price there is no price currency to judge. The
        // reference still has to EXIST, and the moment anyone prices this row the check bites.
        CreateRawmaterialSiteRequest request =
                new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode, null, null, null, "ZWL");

        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(testSite));
        when(currencyRepository.findById("ZWL")).thenReturn(Optional.of(currency("ZWL", "Zimbabwean Dollar", false)));
        when(repository.save(any(RawmaterialSite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        RawmaterialSiteResponse result = service.create(request, testRawmaterialId);

        // Then
        assertThat(result.currencyCode()).isEqualTo("ZWL");
        assertThat(result.pricePerUnit()).isNull();
        verify(repository).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException when the currency code does not exist")
    void create_throwsNotFoundException_when_currencyCodeIsUnknown() {
        // Given - an unknown code would otherwise reach fk_rawmaterial_site_currency and surface
        // as an opaque integrity failure rather than a 404 naming the offending value.
        UUID unitId = UUID.randomUUID();
        CreateRawmaterialSiteRequest request = new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode,
                new BigDecimal("10.0000"), unitId, null, "XXX");

        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(testSite));
        when(currencyRepository.findById("XXX")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.create(request, testRawmaterialId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.currency.not.found.by.code");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update throws BusinessRuleException when a priced row names an inactive currency")
    void update_throwsBusinessRuleException_when_pricedRowCurrencyIsInactive() {
        // Given
        UUID unitId = UUID.randomUUID();
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(),
                new BigDecimal("10.0000"), Optional.of(unitId), Optional.empty(), Optional.of("EUR"));

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", "Euro", false)));

        // When & Then
        assertInactiveReferenceData(catchThrowable(() -> service.update(testRawmaterialId, testId, request)), "Euro");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update throws BusinessRuleException when a price is added to a row storing an inactive currency")
    void update_throwsBusinessRuleException_when_priceAddedToRowStoringInactiveCurrency() {
        // Given - the merged-row half. The request names no currency at all; the one already on
        // the row is what has to answer, because adding a price is what brings it under the rule.
        UUID unitId = UUID.randomUUID();
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).unitId(unitId).currencyCode("ZWL").build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(),
                new BigDecimal("10.0000"), Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(currencyRepository.findById("ZWL")).thenReturn(Optional.of(currency("ZWL", "Zimbabwean Dollar", false)));

        // When & Then
        assertInactiveReferenceData(catchThrowable(() -> service.update(testRawmaterialId, testId, request)),
                "Zimbabwean Dollar");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update throws BusinessRuleException when a price is added to a row storing an inactive unit")
    void update_throwsBusinessRuleException_when_priceAddedToRowStoringInactiveUnit() {
        // Given - the same for the unit, and the arm that stops a one-sided gate passing: a fix
        // that gated only the currency would leave this one still refused, which is right, but a
        // fix that gated only the currency AND dropped the unit check would let it through.
        UUID unitId = UUID.randomUUID();
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).unitId(unitId).currencyCode("EUR").build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(),
                new BigDecimal("10.0000"), Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unit(unitId, false)));

        // When & Then
        assertInactiveReferenceData(catchThrowable(() -> service.update(testRawmaterialId, testId, request)),
                "Kilogram");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update saves an unpriced row that stores a currency which has since been deactivated")
    void update_savesRow_when_unpricedRowStoresDeactivatedCurrency() {
        // Given - THE repair-path gate for the currency. Without it this row is un-updatable: the
        // currency is not clearable through UpdateRawmaterialSiteRequest, so an ungated check
        // would refuse every later save, down to a plain rename of the RM code, with nothing the
        // UI could do about it. An ungated check fails here.
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).currencyCode("ZWL").build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("RM-RENAMED"), null, Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(currencyRepository.findById("ZWL")).thenReturn(Optional.of(currency("ZWL", "Zimbabwean Dollar", false)));
        when(repository.save(any(RawmaterialSite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        service.update(testRawmaterialId, testId, request);

        // Then - the rename landed and the stale currency was left exactly where it was
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getRawmaterialCode()).isEqualTo("RM-RENAMED");
        assertThat(captor.getValue().getCurrencyCode()).isEqualTo("ZWL");
        assertThat(captor.getValue().getPricePerUnit()).isNull();
    }

    @Test
    @DisplayName("update saves an unpriced row that stores a unit which has since been deactivated")
    void update_savesRow_when_unpricedRowStoresDeactivatedUnit() {
        // Given - the same gate for the unit. The unit here is a WEIGHT unit, so the weight/volume
        // rule has nothing to say about it: the only thing that could refuse this save is the
        // active check, which makes the assertion unambiguous.
        UUID unitId = UUID.randomUUID();
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).unitId(unitId).build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("RM-RENAMED"), null, Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unit(unitId, false)));
        when(repository.save(any(RawmaterialSite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        service.update(testRawmaterialId, testId, request);

        // Then
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getRawmaterialCode()).isEqualTo("RM-RENAMED");
        assertThat(captor.getValue().getUnitId()).isEqualTo(unitId);
        assertThat(captor.getValue().getPricePerUnit()).isNull();
    }

    @Test
    @DisplayName("update repairs a priced row whose currency was deactivated by clearing the price")
    void update_savesRow_when_pricedRowWithDeactivatedCurrencyClearsItsPrice() {
        // Given - the repair the forcing function is supposed to leave open. The row IS priced and
        // its currency IS inactive, so before the merge this write would be refused; after the
        // merge the price is gone, so the rule no longer applies and the save must land.
        RawmaterialSite priced = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).pricePerUnit(new BigDecimal("25.0000"))
                .currencyCode("ZWL").build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of(testRawmaterialCode), null, Optional.empty(), Optional.empty(), Optional.of("ZWL"));

        when(repository.findById(testId)).thenReturn(Optional.of(priced));
        when(currencyRepository.findById("ZWL")).thenReturn(Optional.of(currency("ZWL", "Zimbabwean Dollar", false)));
        when(repository.save(any(RawmaterialSite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        service.update(testRawmaterialId, testId, request);

        // Then
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPricePerUnit()).isNull();
        assertThat(captor.getValue().getCurrencyCode()).isEqualTo("ZWL");
    }

    @Test
    @DisplayName("update repairs a priced row whose currency was deactivated by switching to a live currency")
    void update_savesRow_when_pricedRowSwitchesToActiveCurrency() {
        // Given - the other repair path, and the one the row editor's dropdown drives: keep the
        // price, pick a currency that is still offered.
        UUID unitId = UUID.randomUUID();
        RawmaterialSite priced = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).pricePerUnit(new BigDecimal("25.0000"))
                .unitId(unitId).currencyCode("ZWL").build();
        UpdateRawmaterialSiteRequest request =
                new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of(testRawmaterialCode),
                        new BigDecimal("25.0000"), Optional.of(unitId), Optional.empty(), Optional.of("EUR"));

        when(repository.findById(testId)).thenReturn(Optional.of(priced));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unit(unitId, true)));
        when(repository.save(any(RawmaterialSite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        service.update(testRawmaterialId, testId, request);

        // Then
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getCurrencyCode()).isEqualTo("EUR");
        assertThat(captor.getValue().getPricePerUnit()).isEqualByComparingTo(new BigDecimal("25.0000"));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when the unit ID does not exist")
    void update_throwsNotFoundException_when_unitIdIsUnknown() {
        // Given
        UUID unknownUnitId = UUID.randomUUID();
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(),
                new BigDecimal("10.0000"), Optional.of(unknownUnitId), Optional.empty(), Optional.of("EUR"));

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unknownUnitId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testRawmaterialId, testId, request))
                .isInstanceOf(ResourceNotFoundException.class).hasMessageContaining("exception.unit.not.found.by.id");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update loads no reference data when the merged row carries none")
    void update_skipsReferenceDataLookups_when_mergedRowCarriesNoReferences() {
        // Given - the lookups are driven by the MERGED row, not by which components the request
        // carried: this row stores no currency, unit or supplier, and the request adds none, so
        // there is nothing to resolve. (A row that DOES store one is re-validated on every save
        // even when the request omits it — see the deactivated-currency tests.)
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("RM-RENAMED"), null, Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(repository.save(any(RawmaterialSite.class))).thenReturn(existing);

        // When
        service.update(testRawmaterialId, testId, request);

        // Then
        verify(currencyRepository, never()).findById(any(String.class));
        verify(unitRepository, never()).findById(any(UUID.class));
        verify(companyRepository, never()).findById(any(UUID.class));
        verify(repository).save(any(RawmaterialSite.class));
    }

    // ========================================================================
    // update must validate the target Site, exactly as create does
    // ========================================================================

    @Test
    @DisplayName("update throws ResourceNotFoundException when the target site does not exist")
    void update_throwsNotFoundException_when_targetSiteIsUnknown() {
        // Given - re-pointing at an unknown site used to reach the FK and surface as a 500.
        UUID unknownSiteId = UUID.randomUUID();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.of(unknownSiteId),
                Optional.empty(), null, Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(siteRepository.findById(unknownSiteId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testRawmaterialId, testId, request))
                .isInstanceOf(ResourceNotFoundException.class).hasMessageContaining("exception.site.not.found.by.id");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update throws BusinessRuleException when the target site is inactive")
    void update_throwsBusinessRuleException_when_targetSiteIsInactive() {
        // Given - create refuses an inactive site; update must not be a way around that guard. The
        // site check is deliberately NOT gated on the price the way the currency's and the unit's
        // are: it runs only where the caller NAMES a site, never as a re-validation of the one
        // already stored, so it dead-ends nothing. This request carries no price, and the refusal
        // must stand anyway - that is the whole difference, and an over-broad "gate everything on
        // price" fix fails right here.
        UUID inactiveSiteId = UUID.randomUUID();
        Site inactiveSite =
                Site.builder().id(inactiveSiteId).code("SITE-OFF").name("Retired Site").active(false).build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.of(inactiveSiteId),
                Optional.empty(), null, Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(siteRepository.findById(inactiveSiteId)).thenReturn(Optional.of(inactiveSite));

        // When & Then
        assertInactiveReferenceData(catchThrowable(() -> service.update(testRawmaterialId, testId, request)),
                "Retired Site");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update saves an unpriced row whose stored site has since been deactivated")
    void update_savesRow_when_unpricedRowStoresDeactivatedSite() {
        // Given - why the site needs no gate: a plain update never re-reads the stored site at
        // all, so deactivating a site strands nobody. loadActiveSite runs only when siteId is
        // being set. Pinned so a later "re-validate the stored site too" change has to confront
        // the dead-end it would create rather than introduce it silently.
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("RM-RENAMED"), null, Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(repository.save(any(RawmaterialSite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        service.update(testRawmaterialId, testId, request);

        // Then - the site reference row was never even loaded
        verify(siteRepository, never()).findById(any(UUID.class));
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getRawmaterialCode()).isEqualTo("RM-RENAMED");
    }

    // ========================================================================
    // The nested {rawmaterialId} owns the association, and a mismatch is a 404
    // ========================================================================

    @Test
    @DisplayName("update throws ResourceNotFoundException when the association belongs to another raw material")
    void update_throwsNotFoundException_when_associationBelongsToAnotherRawMaterial() {
        // Given - the association exists, but not under the raw material named in the path.
        // Before the ownership check, any raw material ID in the URL mutated the same row.
        UUID otherRawmaterialId = UUID.randomUUID();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("RM-HIJACKED"), null, Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When & Then
        assertThatThrownBy(() -> service.update(otherRawmaterialId, testId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.rawmaterial.site.not.found.by.id");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when the association belongs to another raw material")
    void delete_throwsNotFoundException_when_associationBelongsToAnotherRawMaterial() {
        // Given
        UUID otherRawmaterialId = UUID.randomUUID();
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When & Then
        assertThatThrownBy(() -> service.delete(otherRawmaterialId, testId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.rawmaterial.site.not.found.by.id");

        verify(repository, never()).delete(any(RawmaterialSite.class));
    }

    // ========================================================================
    // MP-656 PO follow-up — a Standard Price may only use a unit of weight or volume
    // ========================================================================

    @Test
    @DisplayName("create throws BusinessRuleException when a priced unit is neither weight nor volume")
    void create_throwsBusinessRuleException_when_pricedUnitIsNotWeightOrVolume() {
        // Given - the rule lived only in the React dropdown's filter, so any other client could
        // price a raw material per metre.
        UUID unitId = UUID.randomUUID();
        CreateRawmaterialSiteRequest request = new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode,
                new BigDecimal("10.0000"), unitId, null, "EUR");

        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(testSite));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unitOfType(unitId, true, "M", "Metre", "LENGTH")));

        // When & Then - pinned on the unit-type key specifically: the triplet rule is satisfied
        // here (price, currency and unit are all present), so a matcher loose enough to accept
        // "...price.requires.currency.and.unit" would be passing for the wrong reason.
        assertThatThrownBy(() -> service.create(request, testRawmaterialId)).isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exception.rawmaterial.site.price.unit.type.not.allowed");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("create saves the row when a priced unit is a unit of volume")
    void create_savesRow_when_pricedUnitIsVolume() {
        // Given - VOLUME is the second allowed type. Without this the whole suite would still pass
        // on a constant that only listed WEIGHT.
        UUID unitId = UUID.randomUUID();
        CreateRawmaterialSiteRequest request = new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode,
                new BigDecimal("10.0000"), unitId, null, "EUR");

        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(testSite));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unitOfType(unitId, true, "L", "Litre", "VOLUME")));
        when(repository.save(any(RawmaterialSite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        RawmaterialSiteResponse result = service.create(request, testRawmaterialId);

        // Then
        assertThat(result.unitCode()).isEqualTo("L");
        verify(repository).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update throws BusinessRuleException when a price is added to a row whose unit is neither weight nor volume")
    void update_throwsBusinessRuleException_when_pricedUnitIsNotWeightOrVolume() {
        // Given - the merged row is what the rule reads, so a request that sends only a price
        // still has to answer for the unit already stored on the row.
        UUID unitId = UUID.randomUUID();
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).unitId(unitId).currencyCode("EUR").build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(),
                new BigDecimal("10.0000"), Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unitOfType(unitId, true, "M", "Metre", "LENGTH")));

        // When & Then
        assertThatThrownBy(() -> service.update(testRawmaterialId, testId, request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exception.rawmaterial.site.price.unit.type.not.allowed");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update repairs a legacy priced row with a disallowed unit by clearing the price")
    void update_savesRow_when_legacyDisallowedUnitRowClearsItsPrice() {
        // Given - THE repair path. A row that predates the rule already carries a price expressed
        // in metres. If the unit-type check read the merged row unconditionally, this row could
        // never be saved again — not even to rename its code. Clearing the price must work.
        UUID unitId = UUID.randomUUID();
        RawmaterialSite legacy = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).pricePerUnit(new BigDecimal("10.0000"))
                .unitId(unitId).currencyCode("EUR").build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("RM-REPAIRED"), null, Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(legacy));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unitOfType(unitId, true, "M", "Metre", "LENGTH")));
        when(repository.save(any(RawmaterialSite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        service.update(testRawmaterialId, testId, request);

        // Then - the save landed, the price is gone, and the disallowed unit is left in place
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPricePerUnit()).isNull();
        assertThat(captor.getValue().getRawmaterialCode()).isEqualTo("RM-REPAIRED");
        assertThat(captor.getValue().getUnitId()).isEqualTo(unitId);
    }

    @Test
    @DisplayName("update repairs a legacy priced row with a disallowed unit by switching to a weight unit")
    void update_savesRow_when_legacyDisallowedUnitRowSwitchesToWeightUnit() {
        // Given - the second repair path, and the one the row editor's dropdown actually drives:
        // keep the price, pick a unit of weight.
        UUID legacyUnitId = UUID.randomUUID();
        UUID weightUnitId = UUID.randomUUID();
        RawmaterialSite legacy = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).pricePerUnit(new BigDecimal("10.0000"))
                .unitId(legacyUnitId).currencyCode("EUR").build();
        UpdateRawmaterialSiteRequest request =
                new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.of(testRawmaterialCode),
                        new BigDecimal("10.0000"), Optional.of(weightUnitId), Optional.empty(), Optional.of("EUR"));

        when(repository.findById(testId)).thenReturn(Optional.of(legacy));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(weightUnitId)).thenReturn(Optional.of(unit(weightUnitId, true)));
        when(repository.save(any(RawmaterialSite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        service.update(testRawmaterialId, testId, request);

        // Then
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getUnitId()).isEqualTo(weightUnitId);
        assertThat(captor.getValue().getPricePerUnit()).isEqualByComparingTo(new BigDecimal("10.0000"));
    }

    @Test
    @DisplayName("update accepts a row that keeps a disallowed unit while it carries no price")
    void update_savesRow_when_unpricedRowKeepsDisallowedUnit() {
        // Given - the gate itself. The rule is about the PRICE unit, so a row with no price has no
        // price unit to judge and must stay freely editable. An ungated check would fail here.
        UUID unitId = UUID.randomUUID();
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).unitId(unitId).build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(),
                Optional.of("RM-RENAMED"), null, Optional.empty(), Optional.empty(), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(unitRepository.findById(unitId)).thenReturn(Optional.of(unitOfType(unitId, true, "M", "Metre", "LENGTH")));
        when(repository.save(any(RawmaterialSite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        service.update(testRawmaterialId, testId, request);

        // Then
        ArgumentCaptor<RawmaterialSite> captor = ArgumentCaptor.forClass(RawmaterialSite.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getRawmaterialCode()).isEqualTo("RM-RENAMED");
        assertThat(captor.getValue().getUnitId()).isEqualTo(unitId);
    }

    // ========================================================================
    // supplierCompanyId is a foreign key too
    // ========================================================================

    @Test
    @DisplayName("create throws ResourceNotFoundException when the supplier company does not exist")
    void create_throwsNotFoundException_when_supplierCompanyIsUnknown() {
        // Given - an unknown ID reached fk_rawmaterial_site_supplier_company and surfaced as a 500.
        UUID unknownCompanyId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        CreateRawmaterialSiteRequest request =
                new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode, null, null, unknownCompanyId, null);

        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(testSite));
        when(companyRepository.findById(unknownCompanyId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.create(request, testRawmaterialId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.company.not.found.by.id");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when the supplier company does not exist")
    void update_throwsNotFoundException_when_supplierCompanyIsUnknown() {
        // Given
        UUID unknownCompanyId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(),
                null, Optional.empty(), Optional.of(unknownCompanyId), Optional.empty());

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(companyRepository.findById(unknownCompanyId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testRawmaterialId, testId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.company.not.found.by.id");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    // ========================================================================
    // A blank currency code is not a currency
    // ========================================================================

    @Test
    @DisplayName("create throws ResourceNotFoundException when a blank currency code accompanies no price")
    void create_throwsNotFoundException_when_blankCurrencyCodeWithNoPrice() {
        // Given - the pricing rule only fires when a price is present, so a blank code sent
        // WITHOUT one used to be skipped entirely and written into currency_code varchar(3),
        // where fk_rawmaterial_site_currency turned it into an opaque 500.
        CreateRawmaterialSiteRequest request =
                new CreateRawmaterialSiteRequest(testSiteId, testRawmaterialCode, null, null, null, "");

        when(siteRepository.findById(testSiteId)).thenReturn(Optional.of(testSite));
        when(currencyRepository.findById("")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.create(request, testRawmaterialId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.currency.not.found.by.code");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when a blank currency code accompanies no price")
    void update_throwsNotFoundException_when_blankCurrencyCodeWithNoPrice() {
        // Given - the same hole on the update path.
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).build();
        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(),
                null, Optional.empty(), Optional.empty(), Optional.of(""));

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(currencyRepository.findById("")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testRawmaterialId, testId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.currency.not.found.by.code");

        verify(repository, never()).save(any(RawmaterialSite.class));
    }

    // ========================================================================
    // The 200 body after an update carries the names of what was just written
    // ========================================================================

    @Test
    @DisplayName("update returns the newly resolved currency, unit and supplier names")
    void update_returnsFreshResolvedNames_when_referencesChange() {
        // Given - currency, unit and supplierCompany are insertable=false/updatable=false mirrors,
        // so Hibernate never refreshes them after the id columns change. Before the service
        // re-pointed them, this response carried the PREVIOUS currency's name and no unit at all.
        UUID oldUnitId = UUID.randomUUID();
        UUID newUnitId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();
        RawmaterialSite existing = RawmaterialSite.builder().id(testId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).rawmaterialCode(testRawmaterialCode).unitId(oldUnitId).currencyCode("USD")
                .currency(Currency.builder().code("USD").name("US Dollar").active(true).build())
                .unit(unitOfType(oldUnitId, true, "G", "Gram", "WEIGHT")).build();

        UpdateRawmaterialSiteRequest request = new UpdateRawmaterialSiteRequest(Optional.empty(), Optional.empty(),
                new BigDecimal("3.0000"), Optional.of(newUnitId), Optional.of(companyId), Optional.of("EUR"));

        when(repository.findById(testId)).thenReturn(Optional.of(existing));
        when(currencyRepository.findById("EUR")).thenReturn(Optional.of(currency("EUR", true)));
        when(unitRepository.findById(newUnitId)).thenReturn(Optional.of(unit(newUnitId, true)));
        when(companyRepository.findById(companyId))
                .thenReturn(Optional.of(Company.builder().id(companyId).name("Acme Chemicals").build()));
        when(repository.save(any(RawmaterialSite.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        RawmaterialSiteResponse result = service.update(testRawmaterialId, testId, request);

        // Then
        assertThat(result.currencyCode()).isEqualTo("EUR");
        assertThat(result.currencyName()).isEqualTo("Euro");
        assertThat(result.unitId()).isEqualTo(newUnitId);
        assertThat(result.unitCode()).isEqualTo("KG");
        assertThat(result.unitName()).isEqualTo("Kilogram");
        assertThat(result.supplierCompanyId()).isEqualTo(companyId);
        assertThat(result.supplierCompanyName()).isEqualTo("Acme Chemicals");
    }
}
