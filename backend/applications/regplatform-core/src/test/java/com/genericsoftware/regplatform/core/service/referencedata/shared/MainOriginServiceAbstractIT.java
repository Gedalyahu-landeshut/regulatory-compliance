package com.genericsoftware.regplatform.core.service.referencedata.shared;

import com.genericsoftware.regplatform.core.dto.referencedata.shared.CreateMainOriginRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.MainOriginResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.UpdateMainOriginRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.MainOriginRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Abstract base class for MainOrigin service integration tests with comprehensive audit trail testing.
 *
 * @since 4.1.1
 */
@DisplayName("MainOrigin Service Integration Tests")
@Transactional
public abstract class MainOriginServiceAbstractIT {

    @Autowired
    protected MainOriginService service;

    @Autowired
    protected MainOriginRepository repository;

    @AfterEach
    void tearDown() {
        repository.deleteAll();
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Create MainOrigin with audit fields")
    void create_setsAuditFields_when_authenticated() {
        // Given
        CreateMainOriginRequest request = new CreateMainOriginRequest("Natural");

        // When
        MainOriginResponse response = service.create(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Natural");
        assertThat(response.createdBy()).isEqualTo("sysadmin");
        assertThat(response.modifiedBy()).isEqualTo("sysadmin");
        assertThat(response.createdDate()).isNotNull();
        assertThat(response.modifiedDate()).isNotNull();
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Create throws DuplicateResourceException for duplicate name")
    void create_throwsDuplicate_when_nameExists() {
        // Given
        CreateMainOriginRequest request = new CreateMainOriginRequest("Synthetic");
        service.create(request);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("GetById retrieves main origin by id")
    void getById_returnsMainOrigin_when_exists() {
        // Given
        CreateMainOriginRequest request = new CreateMainOriginRequest("Organic");
        MainOriginResponse created = service.create(request);

        // When
        MainOriginResponse retrieved = service.getById(created.id());

        // Then
        assertThat(retrieved).isNotNull();
        assertThat(retrieved.id()).isEqualTo(created.id());
        assertThat(retrieved.name()).isEqualTo("Organic");
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("GetAll returns paginated main origins")
    void getAll_returnsPaginatedResults_when_mainOriginsExist() {
        // Given
        service.create(new CreateMainOriginRequest("Natural"));
        service.create(new CreateMainOriginRequest("Synthetic"));
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Page<MainOriginResponse> results = service.getAll(pageable);

        // Then
        assertThat(results).isNotNull();
        assertThat(results.getTotalElements()).isEqualTo(2);
        assertThat(results.getContent()).hasSize(2);
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Update modifies main origin")
    void update_modifiesMainOrigin_when_valid() {
        // Given
        CreateMainOriginRequest createRequest = new CreateMainOriginRequest("Original");
        MainOriginResponse created = service.create(createRequest);
        UpdateMainOriginRequest updateRequest = new UpdateMainOriginRequest(Optional.of("Modified"), Optional.empty());

        // When
        MainOriginResponse updated = service.update(created.id(), updateRequest);

        // Then
        assertThat(updated.name()).isEqualTo("Modified");
        assertThat(updated.createdBy()).isEqualTo("sysadmin");
        assertThat(updated.modifiedBy()).isEqualTo("sysadmin");
    }

    @Test
    @WithMockUser(username = "sysadmin")
    @DisplayName("Delete removes main origin")
    void delete_removesMainOrigin_when_exists() {
        // Given
        MainOriginResponse created = service.create(new CreateMainOriginRequest("ToDelete"));

        // When
        service.delete(created.id());

        // Then
        assertThat(repository.existsById(created.id())).isFalse();
    }
}
