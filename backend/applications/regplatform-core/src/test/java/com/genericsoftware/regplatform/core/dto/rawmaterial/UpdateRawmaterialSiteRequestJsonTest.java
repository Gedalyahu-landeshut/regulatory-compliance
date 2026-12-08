package com.genericsoftware.regplatform.core.dto.rawmaterial;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Deserialisation tests pinning the wire contract of {@link UpdateRawmaterialSiteRequest}.
 *
 * <p>
 * Every other test of this record builds it in Java, which cannot distinguish the two JSON shapes that matter: a key
 * the client omitted and a key it sent as an explicit {@code null}. Jackson collapses both to {@link Optional#empty()},
 * which is exactly why {@code pricePerUnit} is a plain nullable component and everything else is an {@code Optional} —
 * see the record's javadoc. These tests start from JSON text so that collapse, and the behaviour built on top of it, is
 * asserted rather than assumed.
 *
 * <p>
 * The mapper is built with {@link Jdk8Module} alone because that is the module Spring Boot's
 * {@code JacksonAutoConfiguration} picks up for {@link Optional} support; the application declares no
 * {@code ObjectMapper} bean of its own, so this is the configuration a real request is parsed with.
 *
 * @see UpdateRawmaterialSiteRequest
 * @see com.genericsoftware.regplatform.core.mapper.rawmaterial.RawmaterialSiteMapper#updateEntity
 * @since 1.0
 */
@DisplayName("UpdateRawmaterialSiteRequest JSON contract")
class UpdateRawmaterialSiteRequestJsonTest {

    private final ObjectMapper objectMapper = JsonMapper.builder().addModule(new Jdk8Module()).build();

    @Test
    @DisplayName("an omitted key yields an empty Optional for every partial-update component and a null price")
    void deserialize_yieldsAbsentComponents_when_keysAreOmitted() throws Exception {
        // Given - the minimal body a client can send: one key, five omitted.
        String json = "{\"rawmaterialCode\":\"RM001\"}";

        // When
        UpdateRawmaterialSiteRequest request = objectMapper.readValue(json, UpdateRawmaterialSiteRequest.class);

        // Then - absent means empty, not null: the service calls isPresent() on these without a guard.
        assertThat(request.rawmaterialCode()).contains("RM001");
        assertThat(request.siteId()).isEmpty();
        assertThat(request.unitId()).isEmpty();
        assertThat(request.supplierCompanyId()).isEmpty();
        assertThat(request.currencyCode()).isEmpty();

        // Then - pricePerUnit is the carve-out: absent arrives as null, which the mapper writes
        // through as a clear. That is MP-656's repair path for a legacy priced row.
        assertThat(request.pricePerUnit()).isNull();
    }

    @Test
    @DisplayName("an explicit JSON null is indistinguishable from an omitted key")
    void deserialize_yieldsSameResult_when_keysAreExplicitlyNull() throws Exception {
        // Given - the shape the frontend actually sends for an empty field: null, not omission.
        String json = """
                {"siteId":null,"rawmaterialCode":null,"pricePerUnit":null,\
                "unitId":null,"supplierCompanyId":null,"currencyCode":null}""";

        // When
        UpdateRawmaterialSiteRequest request = objectMapper.readValue(json, UpdateRawmaterialSiteRequest.class);

        // Then - identical to the omitted-key case above. No Jackson setting separates the two,
        // so "clear this unit" cannot be expressed and is documented as unsupported.
        assertThat(request.siteId()).isEmpty();
        assertThat(request.rawmaterialCode()).isEmpty();
        assertThat(request.unitId()).isEmpty();
        assertThat(request.supplierCompanyId()).isEmpty();
        assertThat(request.currencyCode()).isEmpty();
        assertThat(request.pricePerUnit()).isNull();
    }

    @Test
    @DisplayName("a fully populated body binds every component")
    void deserialize_bindsEveryComponent_when_bodyIsComplete() throws Exception {
        // Given - the body the Sites & Suppliers row editor sends on every save.
        UUID siteId = UUID.randomUUID();
        UUID unitId = UUID.randomUUID();
        UUID supplierCompanyId = UUID.randomUUID();
        String json = """
                {"siteId":"%s","rawmaterialCode":"RM002","pricePerUnit":12.7500,\
                "unitId":"%s","supplierCompanyId":"%s","currencyCode":"EUR"}""".formatted(siteId, unitId,
                supplierCompanyId);

        // When
        UpdateRawmaterialSiteRequest request = objectMapper.readValue(json, UpdateRawmaterialSiteRequest.class);

        // Then
        assertThat(request.siteId()).contains(siteId);
        assertThat(request.rawmaterialCode()).contains("RM002");
        assertThat(request.unitId()).contains(unitId);
        assertThat(request.supplierCompanyId()).contains(supplierCompanyId);
        assertThat(request.currencyCode()).contains("EUR");
        assertThat(request.pricePerUnit()).isEqualByComparingTo(new BigDecimal("12.7500"));
    }

    @Test
    @DisplayName("the price keeps the scale the client sent, which is what @Digits counts")
    void deserialize_preservesScale_when_priceIsPaddedWithTrailingZeros() throws Exception {
        // Given - 1.50000 is numerically 1.5 but has a scale of 5. @Digits(fraction = 4) reads
        // BigDecimal.scale() verbatim, so the padding is what earns the 400 (see
        // RawmaterialSitePriceBoundsTest). That only holds if Jackson does not normalise it here.
        String json = "{\"pricePerUnit\":1.50000}";

        // When
        UpdateRawmaterialSiteRequest request = objectMapper.readValue(json, UpdateRawmaterialSiteRequest.class);

        // Then
        assertThat(request.pricePerUnit().scale()).isEqualTo(5);
    }
}
