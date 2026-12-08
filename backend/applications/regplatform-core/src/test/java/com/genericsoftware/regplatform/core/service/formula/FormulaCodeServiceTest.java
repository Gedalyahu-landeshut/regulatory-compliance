package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCodeAvailabilityResponse;
import com.genericsoftware.regplatform.core.dto.formula.FormulaCodeSuggestionResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FormulaCodeService Unit Tests")
class FormulaCodeServiceTest {

    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");
    private static final String VARIANT_CODE = "PRJ5234MA-1";
    private static final String PREFIX = VARIANT_CODE + ".";

    @Mock
    private FormulaRepository formulaRepository;

    @Mock
    private VariantRepository variantRepository;

    @InjectMocks
    private FormulaCodeService service;

    private UUID variantId;
    private Variant variant;

    @BeforeEach
    void setUp() {
        variantId = UUID.randomUUID();
        variant = Variant.builder().id(variantId).code(VARIANT_CODE).name("Rose").build();
    }

    private void givenExistingCodes(String... codes) {
        when(variantRepository.findById(variantId)).thenReturn(Optional.of(variant));
        when(formulaRepository.findCodesByCodeStartingWithIgnoreCase(PREFIX)).thenReturn(List.of(codes));
    }

    @Nested
    @DisplayName("suggestCode")
    class SuggestCode {

        @Test
        @DisplayName("suggestCode returns the first sequence number when the variant has no formula yet")
        void suggestCode_returnsFirstNumber_when_variantHasNoFormula() {
            givenExistingCodes();

            FormulaCodeSuggestionResponse response = service.suggestCode(variantId);

            assertThat(response.code()).isEqualTo("PRJ5234MA-1.01");
        }

        @Test
        @DisplayName("suggestCode returns the next number after a contiguous run")
        void suggestCode_returnsNextNumber_when_sequenceIsContiguous() {
            givenExistingCodes(PREFIX + "01", PREFIX + "02", PREFIX + "03");

            FormulaCodeSuggestionResponse response = service.suggestCode(variantId);

            assertThat(response.code()).isEqualTo("PRJ5234MA-1.04");
        }

        @Test
        @DisplayName("suggestCode fills the gap rather than continuing past it")
        void suggestCode_fillsGap_when_sequenceHasHole() {
            givenExistingCodes(PREFIX + "01", PREFIX + "03");

            FormulaCodeSuggestionResponse response = service.suggestCode(variantId);

            assertThat(response.code()).isEqualTo("PRJ5234MA-1.02");
        }

        @Test
        @DisplayName("suggestCode zero-pads a single-digit sequence number to two digits")
        void suggestCode_zeroPadsToTwoDigits_when_numberIsSingleDigit() {
            givenExistingCodes(PREFIX + "01");

            FormulaCodeSuggestionResponse response = service.suggestCode(variantId);

            assertThat(response.code()).isEqualTo("PRJ5234MA-1.02");
        }

        @Test
        @DisplayName("suggestCode grows past two digits rather than wrapping once the sequence reaches 99")
        void suggestCode_rendersThreeDigits_when_sequenceExceedsNinetyNine() {
            String[] codes = new String[99];
            for (int number = 1; number <= 99; number++) {
                codes[number - 1] = PREFIX + String.format("%02d", number);
            }
            givenExistingCodes(codes);

            FormulaCodeSuggestionResponse response = service.suggestCode(variantId);

            assertThat(response.code()).isEqualTo("PRJ5234MA-1.100");
        }

        @Test
        @DisplayName("suggestCode ignores a suffix that is not purely digits, so it claims no sequence number")
        void suggestCode_ignoresNonNumericSuffix_when_codeWasHandEdited() {
            givenExistingCodes(PREFIX + "01-bis", PREFIX + "02b", PREFIX + "03.1");

            FormulaCodeSuggestionResponse response = service.suggestCode(variantId);

            assertThat(response.code()).isEqualTo("PRJ5234MA-1.01");
        }

        @Test
        @DisplayName("suggestCode treats an unpadded number as taken, so it never suggests its padded twin")
        void suggestCode_treatsUnpaddedNumberAsTaken_when_codeOmitsThePadding() {
            givenExistingCodes(PREFIX + "1");

            FormulaCodeSuggestionResponse response = service.suggestCode(variantId);

            assertThat(response.code()).isEqualTo("PRJ5234MA-1.02");
        }

        @Test
        @DisplayName("suggestCode reports a missing variant rather than suggesting a code with a null prefix")
        void suggestCode_throwsNotFound_when_variantMissing() {
            when(variantRepository.findById(MISSING_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.suggestCode(MISSING_ID)).isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage("exception.variant.not.found.by.id");
        }
    }

    @Nested
    @DisplayName("isCodeAvailable")
    class IsCodeAvailable {

        @Test
        @DisplayName("isCodeAvailable reports an unused code as available")
        void isCodeAvailable_reportsAvailable_when_codeUnused() {
            when(formulaRepository.existsByCodeIgnoreCase("PRJ5234MA-1.04")).thenReturn(false);

            FormulaCodeAvailabilityResponse response = service.isCodeAvailable("PRJ5234MA-1.04");

            assertThat(response.available()).isTrue();
            assertThat(response.code()).isEqualTo("PRJ5234MA-1.04");
        }

        @Test
        @DisplayName("isCodeAvailable reports a taken code as unavailable")
        void isCodeAvailable_reportsUnavailable_when_codeTaken() {
            when(formulaRepository.existsByCodeIgnoreCase("PRJ5234MA-1.04")).thenReturn(true);

            FormulaCodeAvailabilityResponse response = service.isCodeAvailable("PRJ5234MA-1.04");

            assertThat(response.available()).isFalse();
        }

        @Test
        @DisplayName("isCodeAvailable reports a case-variant of a taken code as unavailable, matching create")
        void isCodeAvailable_reportsUnavailable_when_codeDiffersOnlyByCase() {
            when(formulaRepository.existsByCodeIgnoreCase("prj5234ma-1.04")).thenReturn(true);

            FormulaCodeAvailabilityResponse response = service.isCodeAvailable("prj5234ma-1.04");

            assertThat(response.available()).isFalse();
        }

        @Test
        @DisplayName("isCodeAvailable echoes the submitted code verbatim rather than a normalised form")
        void isCodeAvailable_echoesSubmittedCase_when_codeIsLowercase() {
            when(formulaRepository.existsByCodeIgnoreCase("prj5234ma-1.04")).thenReturn(false);

            FormulaCodeAvailabilityResponse response = service.isCodeAvailable("prj5234ma-1.04");

            assertThat(response.code()).isEqualTo("prj5234ma-1.04");
        }
    }
}
