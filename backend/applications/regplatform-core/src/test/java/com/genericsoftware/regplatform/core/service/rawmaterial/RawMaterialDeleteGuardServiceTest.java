package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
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
import com.genericsoftware.regplatform.core.repository.warning.RawMaterialFTORepository;
import com.genericsoftware.regplatform.core.repository.warning.RawMaterialNoteRepository;
import com.genericsoftware.regplatform.core.repository.warning.RawMaterialWarningRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the guards and the ordered child-removal of {@link RawMaterialService#delete(UUID)}.
 *
 * <p>
 * Two things are asserted here:
 * <ul>
 * <li>MP-690: a raw material held by a formula line is refused with a 409 naming the formulas, before any of the
 * cascade runs;</li>
 * <li>MP-701: the Multisourcing membership is removed — through the group service, which also deactivates a group that
 * drops to zero members — <strong>before</strong> the raw material row is deleted.
 * {@code fk_multisourcing_group_member_rawmaterial} is {@code ON DELETE RESTRICT}, so the order is not cosmetic: the
 * delete would abort otherwise.</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialService delete guard Unit Tests")
class RawMaterialDeleteGuardServiceTest {

    private static final UUID RAW_MATERIAL_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Mock
    private RawMaterialRepository repository;

    @Mock
    private FormulaPhaseLineRepository formulaPhaseLineRepository;

    @Mock
    private RawMaterialPropertyRepository propertyRepository;

    @Mock
    private MultisourcingGroupService multisourcingGroupService;

    @Mock
    private RawMaterialDescriptionRepository descriptionRepository;

    @Mock
    private RawMaterialOriginRepository originRepository;

    @Mock
    private RawMaterialCountryOriginRepository countryOriginRepository;

    @Mock
    private RawMaterialOriginTypeRepository originTypeRepository;

    @Mock
    private RawMaterialSustainabilityComponentRepository sustainabilityComponentRepository;

    @Mock
    private RawMaterialNaturalIndexRepository naturalIndexRepository;

    @Mock
    private RawMaterialSpmStatusRepository spmStatusRepository;

    @Mock
    private RawMaterialDocumentRepository documentRepository;

    @Mock
    private RawMaterialTestingStatusRepository testingStatusRepository;

    @Mock
    private RawMaterialFavoriteRepository favoriteRepository;

    @Mock
    private RawMaterialViewHistoryRepository viewHistoryRepository;

    @Mock
    private RawMaterialWarningRepository warningRepository;

    @Mock
    private RawMaterialNoteRepository noteRepository;

    @Mock
    private RawMaterialFTORepository ftoRepository;

    @Mock
    private AlternativeSupplierRepository alternativeSupplierRepository;

    @Mock
    private RawMaterialCompositionRepository compositionRepository;

    @Mock
    private RawMaterialCodeHistoryRepository codeHistoryRepository;

    @Mock
    private RawMaterialRegulatoryNotesRepository regulatoryNotesRepository;

    @Mock
    private UsageAndStorageConditionsRepository usageAndStorageConditionsRepository;

    @Mock
    private RawmaterialSiteRepository siteRepository;

    @Mock
    private RawmaterialSupplierRepository supplierRepository;

    @Mock
    private RawmaterialInternalStatusRepository internalStatusRepository;

    @InjectMocks
    private RawMaterialService service;

    @Test
    @DisplayName("delete refuses with the formula codes and deletes nothing when formula lines hold the material")
    void delete_throwsResourceInUseNamingFormulas_when_usedByFormulas() {
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(true);
        when(formulaPhaseLineRepository.findFormulaCodesByRawMaterialId(id)).thenReturn(List.of("PRJ1-1.01"));

        assertThatThrownBy(() -> service.delete(id)).isInstanceOfSatisfying(ResourceInUseException.class, ex -> {
            assertThat(ex.getMessageKey()).isEqualTo("exception.raw.material.in.use.by.formulas");
            assertThat(ex.getParameters()).containsExactly(1, "PRJ1-1.01");
        });
        verifyNoInteractions(propertyRepository);
        verifyNoInteractions(multisourcingGroupService);
        verify(repository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("delete removes the Multisourcing membership through the group service before deleting the material")
    void delete_removesMultisourcingMembershipFirst_when_theMaterialIsDeleted() {
        // Given - nothing refuses the delete
        when(repository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(formulaPhaseLineRepository.findFormulaCodesByRawMaterialId(RAW_MATERIAL_ID)).thenReturn(List.of());
        when(documentRepository.findByRawMaterialId(eq(RAW_MATERIAL_ID), any(Pageable.class)))
                .thenReturn(Page.empty());
        when(codeHistoryRepository.findByRawmaterialIdOrderByCreatedDateDesc(eq(RAW_MATERIAL_ID),
                any(Pageable.class))).thenReturn(Page.empty());

        // When
        service.delete(RAW_MATERIAL_ID);

        // Then - the member row (and the AC8 deactivation that goes with it) runs ahead of every delete, so the
        // ON DELETE RESTRICT foreign key is satisfied by ordering and a user never meets a constraint error.
        InOrder ordered = inOrder(multisourcingGroupService, propertyRepository, repository);
        ordered.verify(multisourcingGroupService).removeMembership(RAW_MATERIAL_ID);
        ordered.verify(propertyRepository).deleteByRawMaterialId(RAW_MATERIAL_ID);
        ordered.verify(repository).deleteById(RAW_MATERIAL_ID);
    }
}
