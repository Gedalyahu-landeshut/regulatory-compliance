package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroup;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroupComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroupMember;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.dto.rawmaterial.CreateMultisourcingGroupRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.JoinMultisourcingGroupRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.MultisourcingGroupResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.MultisourcingGroupSummaryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.UpdateMultisourcingGroupIdentityRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.exception.ValidationException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.AllergenCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.CompositionSubstancePercentageRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.IngredientCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupMemberCountRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupMemberRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialManufacturerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link MultisourcingGroupService} (MP-701).
 *
 * <p>
 * The three-way identity walk — an identical group, one differing by a single percentage, and one carrying one extra
 * allergen — is the feature itself, so it is exercised here against the single-target re-check that {@code joinGroup}
 * performs. The same walk against the candidate query runs in {@code MultisourcingGroupRepositoryIT}, where a real
 * database evaluates the set equality.
 *
 * @see MultisourcingGroupService
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MultisourcingGroupService Unit Tests")
class MultisourcingGroupServiceTest {

    private static final UUID RAW_MATERIAL_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID COMPOSITION_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID GROUP_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID OTHER_GROUP_ID = UUID.fromString("44444444-4444-4444-4444-444444444444");
    private static final UUID SUBSTANCE_A = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID SUBSTANCE_B = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    private static final UUID SUBSTANCE_C = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");
    private static final UUID UNKNOWN_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    private static final String DUPLICATE_CODE_KEY = "exception.duplicate.multisourcing.group.code";
    private static final int CANDIDATE_LIMIT = 50;

    @Mock
    private MultisourcingGroupRepository groupRepository;

    @Mock
    private MultisourcingGroupMemberRepository memberRepository;

    @Mock
    private MultisourcingGroupCompositionRepository identityRepository;

    @Mock
    private RawMaterialRepository rawMaterialRepository;

    @Mock
    private RawMaterialCompositionRepository compositionRepository;

    @Mock
    private IngredientCompositionRepository ingredientCompositionRepository;

    @Mock
    private AllergenCompositionRepository allergenCompositionRepository;

    @Mock
    private RawmaterialManufacturerRepository manufacturerRepository;

    @InjectMocks
    private MultisourcingGroupService service;

    // ========================================================================
    // AC2 - the three composition preconditions
    // ========================================================================

    @Test
    @DisplayName("createGroup refuses and writes nothing when the raw material has no ACTIVE composition")
    void createGroup_throwsBusinessRule_when_noActiveComposition() {
        // Given
        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(compositionRepository.findByRawMaterialIdAndStatus(RAW_MATERIAL_ID, CompositionStatus.ACTIVE))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.createGroup(createRequest("MSG-1001")))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> assertThat(ex.getMessageKey())
                        .isEqualTo("exception.multisourcing.group.active.composition.required"));
        verify(groupRepository, never()).saveAndFlush(any(MultisourcingGroup.class));
        verify(identityRepository, never()).saveAll(anyList());
    }

    @Test
    @DisplayName("createGroup refuses when the ACTIVE composition holds no substance at all")
    void createGroup_throwsBusinessRule_when_activeCompositionIsEmpty() {
        // Given
        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(compositionRepository.findByRawMaterialIdAndStatus(RAW_MATERIAL_ID, CompositionStatus.ACTIVE))
                .thenReturn(Optional.of(activeComposition()));
        when(ingredientCompositionRepository.findSubstancePercentagesByCompositionId(COMPOSITION_ID))
                .thenReturn(List.of());
        when(allergenCompositionRepository.findSubstancePercentagesByCompositionId(COMPOSITION_ID))
                .thenReturn(List.of());

        // When & Then
        assertThatThrownBy(() -> service.createGroup(createRequest("MSG-1001")))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> assertThat(ex.getMessageKey())
                        .isEqualTo("exception.multisourcing.group.composition.empty"));
        verify(groupRepository, never()).saveAndFlush(any(MultisourcingGroup.class));
    }

    @Test
    @DisplayName("createGroup refuses naming the substance when an entry records no percentage")
    void createGroup_throwsBusinessRuleNamingTheSubstance_when_aPercentageIsBlank() {
        // Given - the allergen entry carries no percentage, which a SUM would silently ignore
        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(compositionRepository.findByRawMaterialIdAndStatus(RAW_MATERIAL_ID, CompositionStatus.ACTIVE))
                .thenReturn(Optional.of(activeComposition()));
        when(ingredientCompositionRepository.findSubstancePercentagesByCompositionId(COMPOSITION_ID))
                .thenReturn(List.of(new CompositionSubstancePercentageRow(SUBSTANCE_A, new BigDecimal("99.500000"))));
        when(allergenCompositionRepository.findSubstancePercentagesByCompositionId(COMPOSITION_ID))
                .thenReturn(List.of(new CompositionSubstancePercentageRow(SUBSTANCE_B, null)));

        // When & Then
        assertThatThrownBy(() -> service.createGroup(createRequest("MSG-1001")))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.multisourcing.group.percentage.required");
                    assertThat(ex.getParameters()).containsExactly(RAW_MATERIAL_ID, SUBSTANCE_B);
                });
        verify(groupRepository, never()).saveAndFlush(any(MultisourcingGroup.class));
    }

    // ========================================================================
    // AC5 - the manufacturer precondition
    // ========================================================================

    @Test
    @DisplayName("createGroup refuses when no manufacturer assignment row exists for the raw material")
    void createGroup_throwsBusinessRule_when_noManufacturerRecorded() {
        // Given
        givenGroupableComposition();
        when(manufacturerRepository.existsByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.createGroup(createRequest("MSG-1001"))).isInstanceOfSatisfying(
                BusinessRuleException.class,
                ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.multisourcing.group.manufacturer.required"));
        verify(groupRepository, never()).saveAndFlush(any(MultisourcingGroup.class));
    }

    // ========================================================================
    // AC6 - the Group Code duplicate, one message key across both write surfaces
    // ========================================================================

    @Test
    @DisplayName("createGroup refuses a Group Code already taken in another letter case")
    void createGroup_throwsDuplicate_when_theCodeIsTakenInAnotherLetterCase() {
        // Given
        givenGroupableComposition();
        when(manufacturerRepository.existsByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(true);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.empty());
        when(groupRepository.existsByCodeIgnoreCase("MSG-1001")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.createGroup(createRequest("  MSG-1001  ")))
                .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo(DUPLICATE_CODE_KEY);
                    assertThat(ex.getParameters()).containsExactly("MSG-1001");
                });
        verify(groupRepository, never()).saveAndFlush(any(MultisourcingGroup.class));
    }

    @Test
    @DisplayName("updateIdentity refuses a Group Code held by an INACTIVE group in another case, with the same "
            + "message key the create path uses")
    void updateIdentity_throwsDuplicateWithTheCreateMessageKey_when_anInactiveGroupHoldsTheCode() {
        // Given - the holder is inactive and differs only in letter case; both facts must not excuse the clash
        when(groupRepository.findById(GROUP_ID)).thenReturn(Optional.of(group(GROUP_ID, "MSG-1001", true)));
        when(groupRepository.existsByCodeIgnoreCaseAndIdNot("msg-2002", GROUP_ID)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.updateIdentity(GROUP_ID,
                new UpdateMultisourcingGroupIdentityRequest("msg-2002", null, null)))
                        .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                            assertThat(ex.getMessageKey()).isEqualTo(DUPLICATE_CODE_KEY);
                            assertThat(ex.getParameters()).containsExactly("msg-2002");
                        });
        verify(groupRepository, never()).saveAndFlush(any(MultisourcingGroup.class));
    }

    @Test
    @DisplayName("updateIdentity excludes the edited group from the duplicate probe, so re-saving its own code passes")
    void updateIdentity_excludesTheEditedRow_when_theCodeIsUnchanged() {
        // Given
        MultisourcingGroup entity = group(GROUP_ID, "MSG-1001", true);
        when(groupRepository.findById(GROUP_ID)).thenReturn(Optional.of(entity));
        when(groupRepository.existsByCodeIgnoreCaseAndIdNot("MSG-1001", GROUP_ID)).thenReturn(false);
        when(groupRepository.saveAndFlush(entity)).thenReturn(entity);
        when(memberRepository.countByGroupId(GROUP_ID)).thenReturn(2L);

        // When
        MultisourcingGroupResponse response = service.updateIdentity(GROUP_ID,
                new UpdateMultisourcingGroupIdentityRequest("MSG-1001", "Glycerin", "Checked"));

        // Then
        assertThat(response.code()).isEqualTo("MSG-1001");
        assertThat(response.memberCount()).isEqualTo(2L);
        verify(groupRepository).existsByCodeIgnoreCaseAndIdNot("MSG-1001", GROUP_ID);
        verify(groupRepository, never()).existsByCodeIgnoreCase("MSG-1001");
    }

    // ========================================================================
    // AC-E3 - clearing the Group Name and the Comment stores NULL
    // ========================================================================

    @Test
    @DisplayName("updateIdentity stores NULL for a cleared Group Name and a cleared Comment")
    void updateIdentity_storesNull_when_nameAndCommentAreCleared() {
        // Given - a group that currently carries both
        MultisourcingGroup entity = group(GROUP_ID, "MSG-1001", true);
        entity.setName("Glycerin 99.5%");
        entity.setComment("Three manufacturers");
        when(groupRepository.findById(GROUP_ID)).thenReturn(Optional.of(entity));
        when(groupRepository.existsByCodeIgnoreCaseAndIdNot("MSG-1001", GROUP_ID)).thenReturn(false);
        when(groupRepository.saveAndFlush(entity)).thenReturn(entity);
        when(memberRepository.countByGroupId(GROUP_ID)).thenReturn(1L);

        // When - an explicit null clears the name, a blank string clears the comment
        MultisourcingGroupResponse response =
                service.updateIdentity(GROUP_ID, new UpdateMultisourcingGroupIdentityRequest("MSG-1001", null, "   "));

        // Then
        assertThat(entity.getName()).isNull();
        assertThat(entity.getComment()).isNull();
        assertThat(response.name()).isNull();
        assertThat(response.comment()).isNull();
    }

    // ========================================================================
    // AC4 - identity derivation, and the three-way set-equality walk on join
    // ========================================================================

    @Test
    @DisplayName("createGroup persists the group, its member and one identity row per substance with the "
            + "ingredient and allergen percentages summed")
    void createGroup_persistsSummedIdentityRows_when_theCompositionIsGroupable() {
        // Given - substance B appears in both lists: 0.300000 as an ingredient and 0.200000 as an allergen
        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(compositionRepository.findByRawMaterialIdAndStatus(RAW_MATERIAL_ID, CompositionStatus.ACTIVE))
                .thenReturn(Optional.of(activeComposition()));
        when(ingredientCompositionRepository.findSubstancePercentagesByCompositionId(COMPOSITION_ID)).thenReturn(
                List.of(new CompositionSubstancePercentageRow(SUBSTANCE_A, new BigDecimal("99.500000")),
                        new CompositionSubstancePercentageRow(SUBSTANCE_B, new BigDecimal("0.300000"))));
        when(allergenCompositionRepository.findSubstancePercentagesByCompositionId(COMPOSITION_ID))
                .thenReturn(List.of(new CompositionSubstancePercentageRow(SUBSTANCE_B, new BigDecimal("0.200000"))));
        when(manufacturerRepository.existsByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(true);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.empty());
        when(groupRepository.existsByCodeIgnoreCase("MSG-1001")).thenReturn(false);
        when(groupRepository.saveAndFlush(any(MultisourcingGroup.class)))
                .thenReturn(group(GROUP_ID, "MSG-1001", true));

        // When
        MultisourcingGroupResponse response = service.createGroup(createRequest("MSG-1001"));

        // Then
        assertThat(response.memberCount()).isEqualTo(1L);

        ArgumentCaptor<MultisourcingGroupMember> member = ArgumentCaptor.forClass(MultisourcingGroupMember.class);
        verify(memberRepository).saveAndFlush(member.capture());
        assertThat(member.getValue().getGroupId()).isEqualTo(GROUP_ID);
        assertThat(member.getValue().getRawmaterialId()).isEqualTo(RAW_MATERIAL_ID);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<MultisourcingGroupComposition>> identity = ArgumentCaptor.forClass(List.class);
        verify(identityRepository).saveAll(identity.capture());
        assertThat(identity.getValue()).hasSize(2);
        assertThat(percentageOf(identity.getValue(), SUBSTANCE_A)).isEqualByComparingTo("99.5");
        assertThat(percentageOf(identity.getValue(), SUBSTANCE_B)).isEqualByComparingTo("0.5");
    }

    @Test
    @DisplayName("createGroup translates a DataIntegrityViolationException into the same duplicate-code refusal")
    void createGroup_translatesDataIntegrityViolation_when_theDatabaseRejectsTheCode() {
        // Given - the pre-check passes and the unique index refuses the save, which is the check-then-act race
        givenGroupableComposition();
        when(manufacturerRepository.existsByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(true);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.empty());
        when(groupRepository.existsByCodeIgnoreCase("MSG-1001")).thenReturn(false);
        when(groupRepository.saveAndFlush(any(MultisourcingGroup.class)))
                .thenThrow(new DataIntegrityViolationException("uq_multisourcing_group_code_lower"));

        // When & Then
        assertThatThrownBy(() -> service.createGroup(createRequest("MSG-1001"))).isInstanceOfSatisfying(
                DuplicateResourceException.class, ex -> assertThat(ex.getMessageKey()).isEqualTo(DUPLICATE_CODE_KEY));
        verify(identityRepository, never()).saveAll(anyList());
    }

    @Test
    @DisplayName("createGroup translates a member-row DataIntegrityViolationException into the ALREADY_IN_GROUP "
            + "refusal rather than letting it surface as a 500")
    void createGroup_translatesMemberDataIntegrityViolation_when_theMaterialRacedIntoAGroup() {
        // Given - the already-in-a-group pre-check passes and uq_multisourcing_group_member_rawmaterial refuses the
        // insert, which is the check-then-act race two tabs or a retried request produce
        givenGroupableComposition();
        when(manufacturerRepository.existsByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(true);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.empty());
        when(groupRepository.existsByCodeIgnoreCase("MSG-1001")).thenReturn(false);
        when(groupRepository.saveAndFlush(any(MultisourcingGroup.class))).thenReturn(group(GROUP_ID, "MSG-1001", true));
        when(memberRepository.saveAndFlush(any(MultisourcingGroupMember.class)))
                .thenThrow(new DataIntegrityViolationException("uq_multisourcing_group_member_rawmaterial"));

        // When & Then - the key the client maps to ALREADY_IN_GROUP, not an unmapped unexpected error
        assertThatThrownBy(() -> service.createGroup(createRequest("MSG-1001")))
                .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                    assertThat(ex.getMessageKey())
                            .isEqualTo("exception.multisourcing.group.rawmaterial.already.member");
                    assertThat(ex.getParameters()).containsExactly("MSG-1001");
                    assertThat(ex.getCause()).isInstanceOf(DataIntegrityViolationException.class);
                });
        verify(identityRepository, never()).saveAll(anyList());
    }

    @Test
    @DisplayName("joinGroup translates a member-row DataIntegrityViolationException into the ALREADY_IN_GROUP refusal")
    void joinGroup_translatesMemberDataIntegrityViolation_when_theMaterialRacedIntoAGroup() {
        // Given
        MultisourcingGroup target = group(GROUP_ID, "MSG-1001", true);
        givenJoinPreconditions(target);
        when(identityRepository.findByGroupId(GROUP_ID))
                .thenReturn(List.of(identityRow(SUBSTANCE_A, "99.5"), identityRow(SUBSTANCE_B, "0.5")));
        when(memberRepository.saveAndFlush(any(MultisourcingGroupMember.class)))
                .thenThrow(new DataIntegrityViolationException("uq_multisourcing_group_member_rawmaterial"));

        // When & Then
        assertThatThrownBy(() -> service.joinGroup(RAW_MATERIAL_ID, new JoinMultisourcingGroupRequest(GROUP_ID)))
                .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                    assertThat(ex.getMessageKey())
                            .isEqualTo("exception.multisourcing.group.rawmaterial.already.member");
                    assertThat(ex.getParameters()).containsExactly("MSG-1001");
                    assertThat(ex.getCause()).isInstanceOf(DataIntegrityViolationException.class);
                });
    }

    @Test
    @DisplayName("joinGroup adds the member when the group's identity is exactly the material's composition")
    void joinGroup_addsTheMember_when_theIdentityIsIdentical() {
        // Given - the stored identity is the same set, in the other order and at a different scale
        MultisourcingGroup target = group(GROUP_ID, "MSG-1001", true);
        givenJoinPreconditions(target);
        when(identityRepository.findByGroupId(GROUP_ID))
                .thenReturn(List.of(identityRow(SUBSTANCE_B, "0.5"), identityRow(SUBSTANCE_A, "99.5")));
        when(memberRepository.countByGroupId(GROUP_ID)).thenReturn(3L);

        // When
        MultisourcingGroupResponse response =
                service.joinGroup(RAW_MATERIAL_ID, new JoinMultisourcingGroupRequest(GROUP_ID));

        // Then
        assertThat(response.code()).isEqualTo("MSG-1001");
        assertThat(response.memberCount()).isEqualTo(3L);
        verify(memberRepository).saveAndFlush(any(MultisourcingGroupMember.class));
        // The target is read under the row lock, never unlocked: an unlocked read would let this join interleave
        // with the last member's leave and leave the group inactive with a live member.
        verify(groupRepository).findByIdForUpdate(GROUP_ID);
        verify(groupRepository, never()).findById(GROUP_ID);
    }

    @Test
    @DisplayName("joinGroup refuses a group whose identity differs by a single percentage")
    void joinGroup_throwsBusinessRule_when_onePercentageDiffers() {
        // Given
        MultisourcingGroup target = group(GROUP_ID, "MSG-PCT", true);
        givenJoinPreconditions(target);
        when(identityRepository.findByGroupId(GROUP_ID))
                .thenReturn(List.of(identityRow(SUBSTANCE_A, "100.000000"), identityRow(SUBSTANCE_B, "0.500000")));

        // When & Then
        assertThatThrownBy(() -> service.joinGroup(RAW_MATERIAL_ID, new JoinMultisourcingGroupRequest(GROUP_ID)))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> assertThat(ex.getMessageKey())
                        .isEqualTo("exception.multisourcing.group.incompatible.composition"));
        verify(memberRepository, never()).saveAndFlush(any(MultisourcingGroupMember.class));
    }

    @Test
    @DisplayName("joinGroup refuses a group whose identity carries one extra allergen")
    void joinGroup_throwsBusinessRule_when_theGroupCarriesOneExtraAllergen() {
        // Given
        MultisourcingGroup target = group(GROUP_ID, "MSG-ALG", true);
        givenJoinPreconditions(target);
        when(identityRepository.findByGroupId(GROUP_ID)).thenReturn(List.of(identityRow(SUBSTANCE_A, "99.500000"),
                identityRow(SUBSTANCE_B, "0.500000"), identityRow(SUBSTANCE_C, "0.100000")));

        // When & Then
        assertThatThrownBy(() -> service.joinGroup(RAW_MATERIAL_ID, new JoinMultisourcingGroupRequest(GROUP_ID)))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> assertThat(ex.getMessageKey())
                        .isEqualTo("exception.multisourcing.group.incompatible.composition"));
        verify(memberRepository, never()).saveAndFlush(any(MultisourcingGroupMember.class));
    }

    @Test
    @DisplayName("joinGroup refuses a group whose identity is a strict SUBSET of the material's composition")
    void joinGroup_throwsBusinessRule_when_theGroupIdentityIsAStrictSubset() {
        // Given - the stored identity holds only one of the probe's two pairs. This is the other direction of the
        // size comparison: the stored-superset case fails on the group having a row the probe does not, this one on
        // the probe having a pair the group does not.
        MultisourcingGroup target = group(GROUP_ID, "MSG-SUBSET", true);
        givenJoinPreconditions(target);
        when(identityRepository.findByGroupId(GROUP_ID)).thenReturn(List.of(identityRow(SUBSTANCE_A, "99.500000")));

        // When & Then
        assertThatThrownBy(() -> service.joinGroup(RAW_MATERIAL_ID, new JoinMultisourcingGroupRequest(GROUP_ID)))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> assertThat(ex.getMessageKey())
                        .isEqualTo("exception.multisourcing.group.incompatible.composition"));
        verify(memberRepository, never()).saveAndFlush(any(MultisourcingGroupMember.class));
    }

    // ========================================================================
    // The Group Code normalisation - wider than String.strip()
    // ========================================================================

    @Test
    @DisplayName("createGroup refuses a Group Code made only of a no-break space, which @NotBlank accepts")
    void createGroup_throwsValidation_when_theCodeHoldsNothingButANoBreakSpace() {
        // Given - U+00A0 is NOT whitespace by Character.isWhitespace, so both @NotBlank and String.strip() leave it
        // standing. Only the wider isWhitespace||isSpaceChar trim this project applies empties it.
        givenGroupableComposition();
        when(manufacturerRepository.existsByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(true);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.createGroup(createRequest("\u00A0"))).isInstanceOfSatisfying(
                ValidationException.class,
                ex -> assertThat(ex.getMessageKey()).isEqualTo("validation.multisourcing.group.code.required"));
        verify(groupRepository, never()).existsByCodeIgnoreCase(any(String.class));
        verify(groupRepository, never()).saveAndFlush(any(MultisourcingGroup.class));
        verify(memberRepository, never()).saveAndFlush(any(MultisourcingGroupMember.class));
        verify(identityRepository, never()).saveAll(anyList());
    }

    @Test
    @DisplayName("createGroup stores a Group Code wrapped in Unicode space separators trimmed to the bare code")
    void createGroup_storesTheTrimmedCode_when_itIsWrappedInUnicodeSpaces() {
        // Given - U+00A0 leading and U+202F trailing: the client's JS trim() removes both, String.strip() removes
        // neither, so leaving them in would land this row beside an existing MSG-1001 under the same visible code
        givenGroupableComposition();
        when(manufacturerRepository.existsByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(true);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.empty());
        when(groupRepository.existsByCodeIgnoreCase("MSG-1001")).thenReturn(false);
        when(groupRepository.saveAndFlush(any(MultisourcingGroup.class))).thenReturn(group(GROUP_ID, "MSG-1001", true));

        // When
        service.createGroup(createRequest("\u00A0MSG-1001\u202F"));

        // Then
        ArgumentCaptor<MultisourcingGroup> saved = ArgumentCaptor.forClass(MultisourcingGroup.class);
        verify(groupRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getCode()).isEqualTo("MSG-1001");
        verify(groupRepository).existsByCodeIgnoreCase("MSG-1001");
    }

    // ========================================================================
    // Join - the remaining refusals
    // ========================================================================

    @Test
    @DisplayName("joinGroup refuses an INACTIVE group, so a retired group is never resurrected under its code")
    void joinGroup_throwsBusinessRule_when_theTargetGroupIsInactive() {
        // Given
        MultisourcingGroup retired = group(GROUP_ID, "MSG-RETIRED", false);
        givenJoinPreconditions(retired);

        // When & Then
        assertThatThrownBy(() -> service.joinGroup(RAW_MATERIAL_ID, new JoinMultisourcingGroupRequest(GROUP_ID)))
                .isInstanceOfSatisfying(BusinessRuleException.class, ex -> {
                    assertThat(ex.getMessageKey()).isEqualTo("exception.multisourcing.group.inactive");
                    assertThat(ex.getParameters()).containsExactly("MSG-RETIRED");
                });
        verify(identityRepository, never()).findByGroupId(GROUP_ID);
        verify(memberRepository, never()).saveAndFlush(any(MultisourcingGroupMember.class));
    }

    @Test
    @DisplayName("joinGroup answers 404 when the group id names no group")
    void joinGroup_throwsResourceNotFound_when_theGroupDoesNotExist() {
        // Given
        givenGroupableComposition();
        when(manufacturerRepository.existsByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(true);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.empty());
        when(groupRepository.findByIdForUpdate(UNKNOWN_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.joinGroup(RAW_MATERIAL_ID, new JoinMultisourcingGroupRequest(UNKNOWN_ID)))
                .isInstanceOfSatisfying(ResourceNotFoundException.class, ex -> assertThat(ex.getMessageKey())
                        .isEqualTo("exception.multisourcing.group.not.found.by.id"));
    }

    @Test
    @DisplayName("joinGroup refuses a raw material that already belongs to a group, naming that group")
    void joinGroup_throwsDuplicate_when_theMaterialAlreadyBelongsToAGroup() {
        // Given
        givenGroupableComposition();
        when(manufacturerRepository.existsByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(true);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID))
                .thenReturn(Optional.of(membership(group(OTHER_GROUP_ID, "MSG-HELD", true))));

        // When & Then
        assertThatThrownBy(() -> service.joinGroup(RAW_MATERIAL_ID, new JoinMultisourcingGroupRequest(GROUP_ID)))
                .isInstanceOfSatisfying(DuplicateResourceException.class, ex -> {
                    assertThat(ex.getMessageKey())
                            .isEqualTo("exception.multisourcing.group.rawmaterial.already.member");
                    assertThat(ex.getParameters()).containsExactly("MSG-HELD");
                });
        verify(memberRepository, never()).saveAndFlush(any(MultisourcingGroupMember.class));
    }

    // ========================================================================
    // AC8 - leaving
    // ========================================================================

    @Test
    @DisplayName("leaveGroup deactivates the group and keeps the row when the last member leaves")
    void leaveGroup_deactivatesTheGroupAndKeepsTheRow_when_theLastMemberLeaves() {
        // Given
        MultisourcingGroup emptied = group(GROUP_ID, "MSG-1001", true);
        MultisourcingGroupMember membership = membership(emptied);
        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.of(membership));
        when(memberRepository.countByGroupId(GROUP_ID)).thenReturn(0L);
        when(groupRepository.findByIdForUpdate(GROUP_ID)).thenReturn(Optional.of(emptied));

        // When
        service.leaveGroup(RAW_MATERIAL_ID);

        // Then
        verify(memberRepository).delete(membership);
        assertThat(emptied.getActive()).isFalse();
        verify(groupRepository).save(emptied);
        verify(groupRepository, never()).delete(any(MultisourcingGroup.class));
        verify(groupRepository, never()).deleteById(any(UUID.class));

        // The group row is taken under the write lock before the delete, so the delete, the COUNT and the active
        // decision cannot interleave with another leave or a join. An unlocked read here is the data-loss path.
        verify(groupRepository).findByIdForUpdate(GROUP_ID);
        verify(groupRepository, never()).findById(GROUP_ID);

        // The composition that defines the group outlives its last member: nothing on this path touches the
        // identity rows, which is the whole reason they are the group's own rows and not a read of a member's.
        verify(identityRepository, never()).deleteAll();
        verify(identityRepository, never()).deleteAll(anyList());
        verify(identityRepository, never()).delete(any(MultisourcingGroupComposition.class));
        verify(identityRepository, never()).deleteById(any(UUID.class));
    }

    @Test
    @DisplayName("leaveGroup leaves the group active when members remain")
    void leaveGroup_keepsTheGroupActive_when_membersRemain() {
        // Given
        MultisourcingGroup surviving = group(GROUP_ID, "MSG-1001", true);
        MultisourcingGroupMember membership = membership(surviving);
        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.of(membership));
        when(groupRepository.findByIdForUpdate(GROUP_ID)).thenReturn(Optional.of(surviving));
        when(memberRepository.countByGroupId(GROUP_ID)).thenReturn(1L);

        // When
        service.leaveGroup(RAW_MATERIAL_ID);

        // Then - the lock is taken whatever the count turns out to be; the deactivation is not
        verify(memberRepository).delete(membership);
        verify(groupRepository).findByIdForUpdate(GROUP_ID);
        assertThat(surviving.getActive()).isTrue();
        verify(groupRepository, never()).save(any(MultisourcingGroup.class));
    }

    @Test
    @DisplayName("leaveGroup is idempotent: a raw material in no group is a no-op, not a refusal")
    void leaveGroup_isANoOp_when_theMaterialBelongsToNoGroup() {
        // Given
        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatCode(() -> service.leaveGroup(RAW_MATERIAL_ID)).doesNotThrowAnyException();
        verify(memberRepository, never()).delete(any(MultisourcingGroupMember.class));
        verify(groupRepository, never()).save(any(MultisourcingGroup.class));
    }

    @Test
    @DisplayName("leaveGroup answers 404 when the raw material itself does not exist")
    void leaveGroup_throwsResourceNotFound_when_theRawMaterialDoesNotExist() {
        // Given
        when(rawMaterialRepository.existsById(UNKNOWN_ID)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.leaveGroup(UNKNOWN_ID))
                .isInstanceOfSatisfying(ResourceNotFoundException.class, ex -> assertThat(ex.getMessageKey())
                        .isEqualTo("exception.raw.material.not.found.by.id"));
        verify(memberRepository, never()).findByRawmaterialId(UNKNOWN_ID);
    }

    // ========================================================================
    // The membership read, and the never-null audit contract
    // ========================================================================

    @Test
    @DisplayName("getGroupForRawMaterial answers 404 when the material belongs to no group")
    void getGroupForRawMaterial_throwsResourceNotFound_when_theMaterialBelongsToNoGroup() {
        // Given
        when(memberRepository.findByRawmaterialId(UNKNOWN_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getGroupForRawMaterial(UNKNOWN_ID))
                .isInstanceOfSatisfying(ResourceNotFoundException.class, ex -> assertThat(ex.getMessageKey())
                        .isEqualTo("exception.multisourcing.group.not.found.for.rawmaterial"));
    }

    @Test
    @DisplayName("getGroupForRawMaterial never emits a null createdDate or createdBy, even when both columns are null")
    void getGroupForRawMaterial_substitutesTheAuditFields_when_theColumnsAreNull() {
        // Given - a row written with no authenticated auditor, so the listener left both audit fields NULL
        MultisourcingGroup systemWritten = group(GROUP_ID, "MSG-1001", true);
        systemWritten.setCreatedDate(null);
        systemWritten.setCreatedBy(null);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.of(membership(systemWritten)));
        when(memberRepository.countByGroupId(GROUP_ID)).thenReturn(2L);

        // When
        MultisourcingGroupResponse response = service.getGroupForRawMaterial(RAW_MATERIAL_ID);

        // Then
        assertThat(response.createdDate()).isNotNull();
        assertThat(response.createdBy()).isNotNull();
        assertThat(response.memberCount()).isEqualTo(2L);
    }

    // ========================================================================
    // The candidate list
    // ========================================================================

    @Test
    @DisplayName("listCompatibleGroups answers an empty list, never an error, when the composition is not groupable")
    void listCompatibleGroups_returnsEmptyList_when_theCompositionIsNotGroupable() {
        // Given
        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(compositionRepository.findByRawMaterialIdAndStatus(RAW_MATERIAL_ID, CompositionStatus.ACTIVE))
                .thenReturn(Optional.empty());

        // When
        List<MultisourcingGroupSummaryResponse> candidates = service.listCompatibleGroups(RAW_MATERIAL_ID, "MSG");

        // Then
        assertThat(candidates).isEmpty();
        verify(groupRepository, never()).findBy(any(Specification.class), any(Function.class));
    }

    @Test
    @DisplayName("listCompatibleGroups caps the rows at 50 and reads the member counts in one batched query")
    @SuppressWarnings("unchecked")
    void listCompatibleGroups_capsTheRowsAndBatchesTheMemberCounts_when_theCompositionIsGroupable() {
        // Given
        givenGroupableComposition();
        MultisourcingGroup candidate = group(GROUP_ID, "MSG-1001", true);

        JpaSpecificationExecutor.SpecificationFluentQuery<MultisourcingGroup> fluent =
                mock(JpaSpecificationExecutor.SpecificationFluentQuery.class);
        when(fluent.sortBy(any(Sort.class))).thenReturn(fluent);
        when(fluent.limit(anyInt())).thenReturn(fluent);
        when(fluent.all()).thenReturn(List.of(candidate));
        when(groupRepository.findBy(any(Specification.class), any(Function.class))).thenAnswer(invocation -> {
            Function<JpaSpecificationExecutor.SpecificationFluentQuery<MultisourcingGroup>, Object> queryFunction =
                    invocation.getArgument(1);
            return queryFunction.apply(fluent);
        });
        when(memberRepository.countMembersByGroupIdIn(List.of(GROUP_ID)))
                .thenReturn(List.of(new MultisourcingGroupMemberCountRow(GROUP_ID, 4L)));

        // When
        List<MultisourcingGroupSummaryResponse> candidates = service.listCompatibleGroups(RAW_MATERIAL_ID, null);

        // Then
        assertThat(candidates).singleElement().satisfies(row -> {
            assertThat(row.code()).isEqualTo("MSG-1001");
            assertThat(row.memberCount()).isEqualTo(4L);
        });
        verify(fluent).limit(CANDIDATE_LIMIT);
        verify(memberRepository).countMembersByGroupIdIn(List.of(GROUP_ID));
    }

    // ========================================================================
    // Fixtures
    // ========================================================================

    /**
     * The composition the identity derivation reads: substance A at 99.5 as an ingredient, substance B at 0.5 as an
     * allergen. The same two pairs the join tests probe with.
     */
    private void givenGroupableComposition() {
        when(rawMaterialRepository.existsById(RAW_MATERIAL_ID)).thenReturn(true);
        when(compositionRepository.findByRawMaterialIdAndStatus(RAW_MATERIAL_ID, CompositionStatus.ACTIVE))
                .thenReturn(Optional.of(activeComposition()));
        when(ingredientCompositionRepository.findSubstancePercentagesByCompositionId(COMPOSITION_ID))
                .thenReturn(List.of(new CompositionSubstancePercentageRow(SUBSTANCE_A, new BigDecimal("99.500000"))));
        when(allergenCompositionRepository.findSubstancePercentagesByCompositionId(COMPOSITION_ID))
                .thenReturn(List.of(new CompositionSubstancePercentageRow(SUBSTANCE_B, new BigDecimal("0.500000"))));
    }

    private void givenJoinPreconditions(MultisourcingGroup target) {
        givenGroupableComposition();
        when(manufacturerRepository.existsByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(true);
        when(memberRepository.findByRawmaterialId(RAW_MATERIAL_ID)).thenReturn(Optional.empty());
        when(groupRepository.findByIdForUpdate(target.getId())).thenReturn(Optional.of(target));
    }

    private static CreateMultisourcingGroupRequest createRequest(String code) {
        return new CreateMultisourcingGroupRequest(RAW_MATERIAL_ID, code, "Glycerin 99.5%", null);
    }

    private static RawMaterialComposition activeComposition() {
        return RawMaterialComposition.builder().id(COMPOSITION_ID).rawMaterialId(RAW_MATERIAL_ID)
                .status(CompositionStatus.ACTIVE).build();
    }

    private static MultisourcingGroup group(UUID id, String code, boolean active) {
        MultisourcingGroup entity = MultisourcingGroup.builder().id(id).code(code).active(active).build();
        entity.setCreatedDate(ZonedDateTime.now());
        entity.setCreatedBy("sysadmin");
        return entity;
    }

    private static MultisourcingGroupMember membership(MultisourcingGroup group) {
        return MultisourcingGroupMember.builder().id(UUID.randomUUID()).groupId(group.getId())
                .rawmaterialId(RAW_MATERIAL_ID).multisourcingGroup(group).build();
    }

    private static MultisourcingGroupComposition identityRow(UUID substanceId, String percentage) {
        return MultisourcingGroupComposition.builder().id(UUID.randomUUID()).groupId(GROUP_ID).substanceId(substanceId)
                .percentage(new BigDecimal(percentage)).build();
    }

    private static BigDecimal percentageOf(List<MultisourcingGroupComposition> rows, UUID substanceId) {
        return rows.stream().filter(row -> substanceId.equals(row.getSubstanceId()))
                .map(MultisourcingGroupComposition::getPercentage).findFirst().orElseThrow();
    }
}
