package com.genericsoftware.regplatform.core.service.referencedata;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UnitTypeResponse;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitTypeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Coverage for the exact-code filter on unit types.
 *
 * <p>
 * The pricing screens price per weight or volume only, and ask the server for exactly those codes instead of fetching
 * every type and filtering in the browser. These tests pin that the filter reaches the repository, that it wins over
 * the fuzzy {@code search} term, and that it is case-insensitive.
 *
 * @since 5.1
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Unit types — exact code filter")
class UnitTypeCodeFilterTest {

    @Mock
    private UnitTypeRepository unitTypeRepository;

    @InjectMocks
    private RawMaterialReferenceDataService service;

    private static final Pageable PAGE = PageRequest.of(0, 100);

    private static UnitType unitType(String code, String name) {
        return UnitType.builder().id(UUID.randomUUID()).code(code).name(name).build();
    }

    private void stubCodeIn(UnitType... results) {
        when(unitTypeRepository.findByCodeIn(any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(results)));
    }

    @Test
    @DisplayName("codes present → repository is queried with those codes, lower-cased")
    void codesPresent_queriesRepositoryWithLowerCasedCodes() {
        stubCodeIn(unitType("WEIGHT", "Weight"), unitType("VOLUME", "Volume"));

        Page<UnitTypeResponse> result =
                service.findAllUnitTypesFiltered(Optional.empty(), Optional.of(List.of("WEIGHT", "VOLUME")), PAGE);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Collection<String>> captor = ArgumentCaptor.forClass(Collection.class);
        verify(unitTypeRepository).findByCodeIn(captor.capture(), any(Pageable.class));

        assertThat(captor.getValue()).containsExactly("weight", "volume");
        assertThat(result.getContent()).extracting(UnitTypeResponse::code).containsExactly("WEIGHT", "VOLUME");
        verify(unitTypeRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("codes are matched case-insensitively")
    void codes_areCaseInsensitive() {
        stubCodeIn(unitType("WEIGHT", "Weight"));

        service.findAllUnitTypesFiltered(Optional.empty(), Optional.of(List.of("WeIgHt")), PAGE);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Collection<String>> captor = ArgumentCaptor.forClass(Collection.class);
        verify(unitTypeRepository).findByCodeIn(captor.capture(), any(Pageable.class));
        assertThat(captor.getValue()).containsExactly("weight");
    }

    @Test
    @DisplayName("codes win over search → the fuzzy query is never run")
    void codesWinOverSearch() {
        stubCodeIn(unitType("WEIGHT", "Weight"));

        service.findAllUnitTypesFiltered(Optional.of("vol"), Optional.of(List.of("WEIGHT")), PAGE);

        verify(unitTypeRepository).findByCodeIn(any(), any(Pageable.class));
        verify(unitTypeRepository, never()).searchByCodeOrName(any(), any(Pageable.class));
    }

    @Test
    @DisplayName("codes present but empty → empty page, never the full list")
    void emptyCodes_returnsEmptyPageRatherThanEverything() {
        Page<UnitTypeResponse> result =
                service.findAllUnitTypesFiltered(Optional.empty(), Optional.of(List.of()), PAGE);

        assertThat(result.getContent()).isEmpty();
        verify(unitTypeRepository, never()).findAll(any(Pageable.class));
        verify(unitTypeRepository, never()).findByCodeIn(any(), any(Pageable.class));
    }

    @Test
    @DisplayName("blank codes are discarded, leaving nothing → empty page")
    void blankCodes_areDiscarded() {
        Page<UnitTypeResponse> result =
                service.findAllUnitTypesFiltered(Optional.empty(), Optional.of(List.of("  ", "")), PAGE);

        assertThat(result.getContent()).isEmpty();
        verify(unitTypeRepository, never()).findByCodeIn(any(), any(Pageable.class));
    }

    @Test
    @DisplayName("no codes → falls back to the existing search / find-all behaviour")
    void noCodes_fallsBackToPreviousBehaviour() {
        when(unitTypeRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        service.findAllUnitTypesFiltered(Optional.empty(), Optional.empty(), PAGE);

        verify(unitTypeRepository).findAll(any(Pageable.class));
        verify(unitTypeRepository, never()).findByCodeIn(any(), any(Pageable.class));
    }
}
