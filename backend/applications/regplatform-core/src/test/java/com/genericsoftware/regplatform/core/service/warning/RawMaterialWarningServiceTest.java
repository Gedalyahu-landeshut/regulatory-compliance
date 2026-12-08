package com.genericsoftware.regplatform.core.service.warning;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.warning.AlertLabel;
import com.genericsoftware.regplatform.core.domain.warning.Pictogram;
import com.genericsoftware.regplatform.core.domain.warning.RawMaterialWarning;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.warning.AlertLabelRepository;
import com.genericsoftware.regplatform.core.repository.warning.RawMaterialWarningRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link RawMaterialWarningService}'s two Screening reads (MP-727): the active alert labels and the
 * batched active-label warnings.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialWarningService Unit Tests")
class RawMaterialWarningServiceTest {

    @Mock
    private RawMaterialWarningRepository repository;

    @Mock
    private AlertLabelRepository alertLabelRepository;

    @Mock
    private RawMaterialRepository rawMaterialRepository;

    @InjectMocks
    private RawMaterialWarningService service;

    private static AlertLabel label(String name, Boolean active) {
        AlertLabel label = AlertLabel.builder().id(UUID.randomUUID()).name(name).build();
        label.setActive(active);
        return label;
    }

    private static RawMaterialWarning warning(RawMaterial material, AlertLabel label) {
        return RawMaterialWarning.builder().id(UUID.randomUUID()).rawMaterial(material).alertLabel(label)
                .pictogram(Pictogram.GREEN).build();
    }

    @Nested
    @DisplayName("findActiveAlertLabels")
    class FindActiveAlertLabels {

        @Test
        @DisplayName("AC5: keeps active labels and labels whose flag is null, drops inactive ones, sorted by name ignoring case")
        void findActiveAlertLabels_returnsActiveSortedByName_when_labelsAreMixed() {
            // Given
            AlertLabel palmOil = label("Palm oil", true);
            AlertLabel gmo = label("GMO", null);
            AlertLabel retired = label("Animal testing", false);
            AlertLabel allergens = label("allergens", true);
            when(alertLabelRepository.findAll()).thenReturn(List.of(palmOil, gmo, retired, allergens));

            // When
            List<AlertLabel> labels = service.findActiveAlertLabels();

            // Then
            assertThat(labels).containsExactly(allergens, gmo, palmOil);
        }
    }

    @Nested
    @DisplayName("findActiveWarnings")
    class FindActiveWarnings {

        @Test
        @DisplayName("reads every raw material's warnings in ONE call and drops those of inactive labels")
        void findActiveWarnings_returnsActiveLabelWarningsInOneCall_when_severalRawMaterials() {
            // Given
            RawMaterial water = RawMaterial.builder().id(UUID.randomUUID()).commercialName("Aqua").build();
            RawMaterial oil = RawMaterial.builder().id(UUID.randomUUID()).commercialName("Olive oil").build();
            RawMaterialWarning active = warning(water, label("Palm oil", true));
            RawMaterialWarning nullActive = warning(oil, label("GMO", null));
            RawMaterialWarning inactive = warning(oil, label("Animal testing", false));
            List<UUID> ids = List.of(water.getId(), oil.getId());
            when(repository.findWithAlertLabelByRawMaterialIdIn(ids)).thenReturn(List.of(active, nullActive, inactive));

            // When
            List<RawMaterialWarning> warnings = service.findActiveWarnings(ids);

            // Then
            assertThat(warnings).containsExactly(active, nullActive);
            verify(repository, times(1)).findWithAlertLabelByRawMaterialIdIn(ids);
        }

        @Test
        @DisplayName("queries nothing when there is no raw material")
        void findActiveWarnings_queriesNothing_when_noRawMaterials() {
            // When
            List<RawMaterialWarning> warnings = service.findActiveWarnings(List.of());

            // Then
            assertThat(warnings).isEmpty();
            verifyNoInteractions(repository);
        }
    }
}
