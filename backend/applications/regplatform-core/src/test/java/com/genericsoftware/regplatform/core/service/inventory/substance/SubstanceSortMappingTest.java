package com.genericsoftware.regplatform.core.service.inventory.substance;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("SubstanceSortMapping")
class SubstanceSortMappingTest {

    @Test
    @DisplayName("toEntityPath should map euName to euName.name")
    void toEntityPath_mapsEuName() {
        assertThat(SubstanceSortMapping.toEntityPath("euName")).isEqualTo("euName.name");
    }

    @Test
    @DisplayName("toEntityPath should map usName to usName.name")
    void toEntityPath_mapsUsName() {
        assertThat(SubstanceSortMapping.toEntityPath("usName")).isEqualTo("usName.name");
    }

    @Test
    @DisplayName("toEntityPath should return original for unmapped fields")
    void toEntityPath_returnsOriginalForUnmapped() {
        assertThat(SubstanceSortMapping.toEntityPath("id")).isEqualTo("id");
        assertThat(SubstanceSortMapping.toEntityPath("createdDate")).isEqualTo("createdDate");
        assertThat(SubstanceSortMapping.toEntityPath("allergens26")).isEqualTo("allergens26");
    }
}
