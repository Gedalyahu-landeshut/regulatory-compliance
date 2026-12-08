package com.genericsoftware.regplatform.core.service.teammember;

import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.dto.teammember.CreateTeamMemberRequest;
import com.genericsoftware.regplatform.core.dto.teammember.TeamMemberResponse;
import com.genericsoftware.regplatform.core.dto.teammember.UpdateTeamMemberRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.teammember.TeamMemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for TeamMemberService.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TeamMemberService Unit Tests")
class TeamMemberServiceTest {

    @Mock
    private TeamMemberRepository repository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private TeamMemberService service;

    private UUID testId;
    private TeamMember testEntity;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testEntity = TeamMember.builder().id(testId).username("jane.doe").displayName("Jane Doe").initials("JD")
                .active(true).build();
    }

    // ==================== create Tests ====================

    @Test
    @DisplayName("create saves a new team member when username and email are both free")
    void create_savesNewTeamMember_when_usernameAndEmailFree() {
        CreateTeamMemberRequest request =
                new CreateTeamMemberRequest("j.martin", "Julie Martin", "JM", "julie@example.com");
        when(repository.existsByUsernameIgnoreCase("j.martin")).thenReturn(false);
        when(repository.findByEmailIgnoreCase("julie@example.com")).thenReturn(Optional.empty());
        when(repository.save(any(TeamMember.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TeamMemberResponse result = service.create(request);

        assertThat(result.username()).isEqualTo("j.martin");
        assertThat(result.displayName()).isEqualTo("Julie Martin");
        assertThat(result.initials()).isEqualTo("JM");
        assertThat(result.email()).isEqualTo("julie@example.com");
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when username already exists")
    void create_throwsDuplicateResourceException_when_usernameAlreadyExists() {
        CreateTeamMemberRequest request = new CreateTeamMemberRequest("jane.doe", "Jane Doe", "JD", null);
        when(repository.existsByUsernameIgnoreCase("jane.doe")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when email already exists")
    void create_throwsDuplicateResourceException_when_emailAlreadyExists() {
        CreateTeamMemberRequest request =
                new CreateTeamMemberRequest("j.martin", "Julie Martin", "JM", "jane.doe@example.com");
        when(repository.existsByUsernameIgnoreCase("j.martin")).thenReturn(false);
        when(repository.findByEmailIgnoreCase("jane.doe@example.com")).thenReturn(Optional.of(testEntity));

        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    // ==================== delete Tests ====================

    @Test
    @DisplayName("delete removes the team member when not assigned to any project")
    void delete_removesTeamMember_when_notAssignedToAnyProject() {
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(projectRepository.countByTeamMember_Id(testId)).thenReturn(0L);

        service.delete(testId);

        verify(repository).deleteById(testId);
    }

    @Test
    @DisplayName("delete throws ResourceInUseException when assigned to at least one project")
    void delete_throwsResourceInUseException_when_assignedToProject() {
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(projectRepository.countByTeamMember_Id(testId)).thenReturn(2L);

        assertThatThrownBy(() -> service.delete(testId)).isInstanceOf(ResourceInUseException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when team member not found")
    void delete_throwsNotFoundException_when_teamMemberNotFound() {
        when(repository.findById(testId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(testId)).isInstanceOf(ResourceNotFoundException.class);
    }

    // ==================== findById Tests ====================

    @Test
    @DisplayName("findById returns TeamMemberResponse when team member exists")
    void findById_returnsResponse_when_teamMemberExists() {
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        TeamMemberResponse result = service.findById(testId);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(testId);
        assertThat(result.username()).isEqualTo("jane.doe");
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException when team member not found")
    void findById_throwsNotFoundException_when_teamMemberNotFound() {
        when(repository.findById(testId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(testId)).isInstanceOf(ResourceNotFoundException.class);
    }

    // ==================== list Tests ====================

    @Test
    @DisplayName("list returns all team members when active filter is null")
    void list_returnsAll_when_activeFilterIsNull() {
        when(repository.findAll()).thenReturn(List.of(testEntity));

        List<TeamMemberResponse> result = service.list(null);

        assertThat(result).hasSize(1);
        verify(repository).findAll();
        verify(repository, never()).findByActive(any());
    }

    @Test
    @DisplayName("list filters by active status when provided")
    void list_filtersByActive_when_activeProvided() {
        when(repository.findByActive(true)).thenReturn(List.of(testEntity));

        List<TeamMemberResponse> result = service.list(true);

        assertThat(result).hasSize(1);
        verify(repository).findByActive(true);
        verify(repository, never()).findAll();
    }

    // ==================== findOrCreateByUsername Tests ====================

    @Test
    @DisplayName("findOrCreateByUsername returns existing team member when username matches")
    void findOrCreateByUsername_returnsExisting_when_usernameMatches() {
        when(repository.findByUsernameIgnoreCase("jane.doe")).thenReturn(Optional.of(testEntity));

        TeamMember result = service.findOrCreateByUsername("jane.doe");

        assertThat(result).isEqualTo(testEntity);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("findOrCreateByUsername creates a new team member with derived display name and initials")
    void findOrCreateByUsername_createsNew_when_usernameNotFound() {
        when(repository.findByUsernameIgnoreCase("john.smith")).thenReturn(Optional.empty());
        when(repository.save(any(TeamMember.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TeamMember result = service.findOrCreateByUsername("john.smith");

        ArgumentCaptor<TeamMember> captor = ArgumentCaptor.forClass(TeamMember.class);
        verify(repository).save(captor.capture());
        TeamMember saved = captor.getValue();

        assertThat(saved.getUsername()).isEqualTo("john.smith");
        assertThat(saved.getDisplayName()).isEqualTo("John Smith");
        assertThat(saved.getInitials()).isEqualTo("JS");
        assertThat(result.getDisplayName()).isEqualTo("John Smith");
    }

    @Test
    @DisplayName("findOrCreateByUsername falls back to raw username when it cannot be split into parts")
    void findOrCreateByUsername_fallsBackToUsername_when_noSeparators() {
        when(repository.findByUsernameIgnoreCase("svc")).thenReturn(Optional.empty());
        when(repository.save(any(TeamMember.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TeamMember result = service.findOrCreateByUsername("svc");

        assertThat(result.getDisplayName()).isEqualTo("Svc");
        assertThat(result.getInitials()).isEqualTo("S");
    }

    // ==================== findOrCreateByUsernameAndEmail Tests ====================

    @Test
    @DisplayName("findOrCreateByUsernameAndEmail returns existing team member when email matches")
    void findOrCreateByUsernameAndEmail_returnsExisting_when_emailMatches() {
        TeamMember withEmail = TeamMember.builder().id(testId).username("jane.doe").email("jane.doe@example.com")
                .displayName("Jane Doe").initials("JD").active(true).build();
        when(repository.findByEmailIgnoreCase("jane.doe@example.com")).thenReturn(Optional.of(withEmail));

        TeamMember result = service.findOrCreateByUsernameAndEmail("jane.doe", "jane.doe@example.com");

        assertThat(result).isEqualTo(withEmail);
        verify(repository, never()).findByUsernameIgnoreCase(any());
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("findOrCreateByUsernameAndEmail backfills email onto a legacy row found by username")
    void findOrCreateByUsernameAndEmail_backfillsEmail_when_foundByUsernameWithNoEmail() {
        when(repository.findByEmailIgnoreCase("jane.doe@example.com")).thenReturn(Optional.empty());
        when(repository.findByUsernameIgnoreCase("jane.doe")).thenReturn(Optional.of(testEntity));
        when(repository.save(any(TeamMember.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TeamMember result = service.findOrCreateByUsernameAndEmail("jane.doe", "jane.doe@example.com");

        assertThat(result.getEmail()).isEqualTo("jane.doe@example.com");
        verify(repository).save(testEntity);
    }

    @Test
    @DisplayName("findOrCreateByUsernameAndEmail does not resave when the existing row already has an email")
    void findOrCreateByUsernameAndEmail_doesNotResave_when_existingRowAlreadyHasEmail() {
        TeamMember withEmail = TeamMember.builder().id(testId).username("jane.doe").email("jane.doe@example.com")
                .displayName("Jane Doe").initials("JD").active(true).build();
        when(repository.findByEmailIgnoreCase("other@example.com")).thenReturn(Optional.empty());
        when(repository.findByUsernameIgnoreCase("jane.doe")).thenReturn(Optional.of(withEmail));

        TeamMember result = service.findOrCreateByUsernameAndEmail("jane.doe", "other@example.com");

        assertThat(result.getEmail()).isEqualTo("jane.doe@example.com");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("findOrCreateByUsernameAndEmail creates a new team member with the given email when nothing matches")
    void findOrCreateByUsernameAndEmail_createsNew_when_nothingMatches() {
        when(repository.findByEmailIgnoreCase("john.smith@example.com")).thenReturn(Optional.empty());
        when(repository.findByUsernameIgnoreCase("john.smith")).thenReturn(Optional.empty());
        when(repository.save(any(TeamMember.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TeamMember result = service.findOrCreateByUsernameAndEmail("john.smith", "john.smith@example.com");

        assertThat(result.getUsername()).isEqualTo("john.smith");
        assertThat(result.getEmail()).isEqualTo("john.smith@example.com");
    }

    @Test
    @DisplayName("findOrCreateByUsernameAndEmail skips the email lookup when email is null")
    void findOrCreateByUsernameAndEmail_skipsEmailLookup_when_emailIsNull() {
        when(repository.findByUsernameIgnoreCase("jane.doe")).thenReturn(Optional.of(testEntity));

        TeamMember result = service.findOrCreateByUsernameAndEmail("jane.doe", null);

        assertThat(result).isEqualTo(testEntity);
        verify(repository, never()).findByEmailIgnoreCase(any());
    }

    // ==================== update Tests ====================

    @Test
    @DisplayName("update applies display name, email, and active changes")
    void update_appliesChanges_when_teamMemberExists() {
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByEmailIgnoreCaseAndIdNot("jane@example.com", testId)).thenReturn(false);
        when(repository.save(any(TeamMember.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateTeamMemberRequest request =
                new UpdateTeamMemberRequest(Optional.empty(), Optional.of("Jane D."), Optional.empty(),
                        Optional.of("jane@example.com"), Optional.of(false));
        TeamMemberResponse result = service.update(testId, request);

        assertThat(result.displayName()).isEqualTo("Jane D.");
        assertThat(result.email()).isEqualTo("jane@example.com");
        assertThat(result.active()).isFalse();
    }

    @Test
    @DisplayName("update throws DuplicateResourceException when email is already used by another team member")
    void update_throwsDuplicateResourceException_when_emailAlreadyUsed() {
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByEmailIgnoreCaseAndIdNot("taken@example.com", testId)).thenReturn(true);

        UpdateTeamMemberRequest request = new UpdateTeamMemberRequest(Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of("taken@example.com"), Optional.empty());

        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update throws DuplicateResourceException when username is already used by another team member")
    void update_throwsDuplicateResourceException_when_usernameAlreadyUsed() {
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByUsernameIgnoreCaseAndIdNot("john.smith", testId)).thenReturn(true);

        UpdateTeamMemberRequest request = new UpdateTeamMemberRequest(Optional.of("john.smith"), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());

        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when team member not found")
    void update_throwsNotFoundException_when_teamMemberNotFound() {
        when(repository.findById(testId)).thenReturn(Optional.empty());

        UpdateTeamMemberRequest request = new UpdateTeamMemberRequest(Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());

        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(ResourceNotFoundException.class);
    }

    // ==================== resolveByIds Tests ====================

    @Test
    @DisplayName("resolveByIds returns all entities when every id is found")
    void resolveByIds_returnsAll_when_everyIdFound() {
        when(repository.findByIdIn(List.of(testId))).thenReturn(List.of(testEntity));

        List<TeamMember> result = service.resolveByIds(List.of(testId));

        assertThat(result).containsExactly(testEntity);
    }

    @Test
    @DisplayName("resolveByIds throws ResourceNotFoundException when an id is missing")
    void resolveByIds_throwsNotFoundException_when_idMissing() {
        UUID missingId = UUID.randomUUID();
        when(repository.findByIdIn(eq(List.of(testId, missingId)))).thenReturn(List.of(testEntity));

        assertThatThrownBy(() -> service.resolveByIds(List.of(testId, missingId)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
